package br.com.devoltaaminhaterra.compartilhado.email

import jakarta.mail.AuthenticationFailedException
import jakarta.mail.MessagingException
import jakarta.mail.internet.InternetAddress
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.ObjectProvider
import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.MailSendException
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.MimeMessageHelper
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionTemplate
import java.time.Clock
import java.time.Duration
import java.time.Instant

/**
 * Esvazia a fila de e-mails. Roda a cada minuto, envia até 20 por vez e, se o provedor falhar, tenta
 * de novo mais tarde: a falha nunca chega a quem gerou o evento.
 *
 * Sem SMTP configurado ou sem remetente, não envia nada e deixa a fila como está. E-mail que passou
 * de um dia na fila é descartado em vez de enviado, para ninguém receber de uma vez os avisos
 * acumulados no dia em que o envio for ligado.
 */
@Component
class AgendadorDeEmails(
    private val emailPendenteRepository: EmailPendenteRepository,
    private val javaMailSender: ObjectProvider<JavaMailSender>,
    private val transactionTemplate: TransactionTemplate,
    private val relogio: Clock,
    @Value("\${app.email.envio-habilitado:true}") private val envioHabilitado: Boolean,
    @Value("\${app.email.remetente:}") private val remetente: String,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(
        fixedDelayString = "\${app.email.intervalo-ms:60000}",
        initialDelayString = "\${app.email.intervalo-ms:60000}",
    )
    fun enviarPendentes() {
        if (!envioHabilitado || remetente.isBlank()) return
        val provedor = javaMailSender.getIfAvailable() ?: return
        val agora = Instant.now(relogio)

        emailPendenteRepository
            .findTop20ByStatusAndProximaTentativaEmLessThanEqualOrderById(StatusEmail.PENDENTE, agora)
            .forEach { pendente ->
                transactionTemplate.executeWithoutResult {
                    enviar(pendente.id!!, provedor, agora)
                }
            }
    }

    /** Uma vez por hora: tira da tabela o que não vai mais ser enviado e já passou do prazo. */
    @Scheduled(fixedDelay = 3_600_000, initialDelay = 60_000)
    fun apagarEncerrados() {
        val limite = Instant.now(relogio).minus(PRAZO_DOS_ENCERRADOS)
        transactionTemplate.executeWithoutResult {
            emailPendenteRepository.apagarEncerradosAntesDe(limite)
        }
    }

    private fun enviar(
        id: Long,
        provedor: JavaMailSender,
        agora: Instant,
    ) {
        val email = emailPendenteRepository.buscarParaEnvio(id) ?: return
        if (email.status != StatusEmail.PENDENTE) return

        if (email.criadoEm.isBefore(agora.minus(VALIDADE_NA_FILA))) {
            email.status = StatusEmail.DESCARTADO
            email.atualizadoEm = agora
            return
        }

        try {
            val mensagem = provedor.createMimeMessage()
            val helper = MimeMessageHelper(mensagem, true, "UTF-8")
            helper.setFrom(enderecoDoRemetente(remetente))
            helper.setTo(email.destinatario)
            helper.setSubject(email.assunto)
            helper.setText(email.corpoTexto, email.corpoHtml)
            provedor.send(mensagem)

            // Enviado, o corpo com Pix e WhatsApp não precisa mais ficar guardado
            emailPendenteRepository.delete(email)
        } catch (excecao: Exception) {
            email.tentativas = (email.tentativas + 1).toShort()
            // Só o tipo do erro: a mensagem do servidor SMTP costuma repetir o endereço do destinatário
            email.ultimoErro = excecao.javaClass.name.take(TAMANHO_MAXIMO_DO_ERRO)
            email.atualizadoEm = agora
            if (email.tentativas >= MAXIMO_DE_TENTATIVAS) {
                email.status = StatusEmail.FALHOU
            } else {
                email.proximaTentativaEm = agora.plus(ATRASO_ENTRE_TENTATIVAS.multipliedBy(email.tentativas.toLong()))
            }
            log.warn(
                "Falha ao enviar o e-mail {} (tentativa {}): {}",
                id,
                email.tentativas,
                descreverFalha(excecao),
            )
        }
    }

    /**
     * `EMAIL_REMETENTE` vale como "avisos@x.com" ou como "Nome <avisos@x.com>". Sem nome, usa o do app.
     * Mandar o texto inteiro como endereço faz o servidor SMTP recusar o remetente.
     */
    private fun enderecoDoRemetente(texto: String): InternetAddress {
        val endereco = InternetAddress.parse(texto.trim(), true).single()
        if (endereco.personal.isNullOrBlank()) endereco.setPersonal(NOME_DO_REMETENTE, "UTF-8")
        return endereco
    }

    /**
     * O que o servidor respondeu, sem o texto da resposta, que costuma repetir o endereço do
     * destinatário: o tipo da causa mais funda e, se houver, o código SMTP (535 é login recusado).
     */
    private fun descreverFalha(excecao: Exception): String {
        // O MailSendException do Spring guarda a falha de cada mensagem à parte, e não como causa
        val primeira: Throwable = (excecao as? MailSendException)?.messageExceptions?.firstOrNull() ?: excecao
        val causas =
            (
                listOf<Throwable>(excecao) +
                    generateSequence<Throwable>(primeira) { it.cause ?: (it as? MessagingException)?.nextException }
            ).distinct()
                .take(PROFUNDIDADE_DAS_CAUSAS)
        // A resposta SMTP começa pelo código, como "535-5.7.8 Username and Password not accepted"
        val codigo =
            causas.firstNotNullOfOrNull { CODIGO_SMTP.find(it.message.orEmpty())?.value }
                ?: causas.firstNotNullOfOrNull { (it as? AuthenticationFailedException)?.let { "535" } }
        val tipos = causas.joinToString(" <- ") { it.javaClass.simpleName }
        return if (codigo != null) "$tipos (SMTP $codigo)" else tipos
    }

    private companion object {
        const val PROFUNDIDADE_DAS_CAUSAS = 6
        val CODIGO_SMTP = Regex("^[2-5]\\d{2}(?=[ -])")
        const val MAXIMO_DE_TENTATIVAS: Short = 5
        const val TAMANHO_MAXIMO_DO_ERRO = 500
        const val NOME_DO_REMETENTE = "De volta à minha terra"
        val ATRASO_ENTRE_TENTATIVAS: Duration = Duration.ofMinutes(1)
        val VALIDADE_NA_FILA: Duration = Duration.ofHours(24)
        val PRAZO_DOS_ENCERRADOS: Duration = Duration.ofDays(7)
    }
}
