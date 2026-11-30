package br.com.devoltaaminhaterra.compartilhado.email

import jakarta.mail.AuthenticationFailedException
import jakarta.mail.MessagingException
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.MailSendException
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionTemplate
import java.time.Clock
import java.time.Duration
import java.time.Instant

/**
 * Esvazia a fila `emails_pendentes`. Roda a cada minuto, envia até 20 por vez e, se o provedor
 * falhar, tenta de novo com espera crescente (1, 5, 15 e 60 minutos) até desistir na 5ª tentativa:
 * a falha nunca derruba a requisição que gerou o evento.
 *
 * Em desenvolvimento e nos testes o [EnviadorDeEmail] é [EnviadorDeEmailFalso], que só registra o
 * envio no log (sem o endereço do destinatário) e não faz chamadas de rede.
 */
@Component
class AgendadorDeEmails(
    private val emailPendenteRepository: EmailPendenteRepository,
    private val enviadorDeEmail: EnviadorDeEmail,
    private val transactionTemplate: TransactionTemplate,
    private val relogio: Clock,
    @Value("\${app.email.envio-habilitado:true}") private val envioHabilitado: Boolean,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(
        fixedDelayString = "\${app.email.intervalo-ms:60000}",
        initialDelayString = "\${app.email.intervalo-ms:60000}",
    )
    fun enviarPendentes() {
        if (!envioHabilitado) return
        val agora = Instant.now(relogio)

        emailPendenteRepository
            .findTop20ByStatusAndProximaTentativaEmLessThanEqualOrderById(StatusEmail.PENDENTE, agora)
            .forEach { pendente ->
                val id = pendente.id ?: return@forEach
                transactionTemplate.executeWithoutResult {
                    enviar(id, agora)
                }
            }
    }

    /** Uma vez por hora: tira da tabela o que já foi encerrado (enviado, falhou ou descartado) há >7 dias. */
    @Scheduled(fixedDelay = 3_600_000, initialDelay = 60_000)
    fun apagarEncerrados() {
        val limite = Instant.now(relogio).minus(PRAZO_DOS_ENCERRADOS)
        transactionTemplate.executeWithoutResult {
            emailPendenteRepository.apagarEncerradosAntesDe(limite)
        }
    }

    private fun enviar(
        id: Long,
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
            enviadorDeEmail.enviar(email)
            // Marca enviado_em e limpa o corpo com Pix/WhatsApp/token (LGPD)
            email.marcarComoEnviado(agora)
        } catch (excecao: Exception) {
            email.tentativas = (email.tentativas + 1).toShort()
            // Só o tipo e código SMTP: a mensagem crua do servidor costuma repetir o endereço do destinatário
            email.ultimoErro = descreverFalha(excecao).take(TAMANHO_MAXIMO_DO_ERRO)
            email.atualizadoEm = agora
            if (email.tentativas >= MAXIMO_DE_TENTATIVAS) {
                email.status = StatusEmail.FALHOU
            } else {
                val atraso = ATRASOS_DE_TENTATIVA[email.tentativas - 1]
                email.proximaTentativaEm = agora.plus(atraso)
            }
            log.warn(
                "Falha ao enviar o e-mail {} (tentativa {}): {}",
                id,
                email.tentativas,
                email.ultimoErro,
            )
        }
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
        val ATRASOS_DE_TENTATIVA: List<Duration> =
            listOf(
                Duration.ofMinutes(1),
                Duration.ofMinutes(5),
                Duration.ofMinutes(15),
                Duration.ofMinutes(60),
            )
        val VALIDADE_NA_FILA: Duration = Duration.ofHours(24)
        val PRAZO_DOS_ENCERRADOS: Duration = Duration.ofDays(7)
    }
}
