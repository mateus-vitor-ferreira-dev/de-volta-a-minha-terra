package br.com.devoltaaminhaterra.compartilhado.email

import org.slf4j.LoggerFactory
import org.springframework.beans.factory.ObjectProvider
import org.springframework.beans.factory.annotation.Value
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.MimeMessageHelper
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.support.TransactionTemplate
import java.time.Clock
import java.time.Duration
import java.time.Instant

@Component
class AgendadorDeEmails(
    private val emailPendenteRepository: EmailPendenteRepository,
    private val javaMailSender: ObjectProvider<JavaMailSender>,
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
        val remetente = javaMailSender.getIfAvailable() ?: return
        val agora = Instant.now(relogio)

        emailPendenteRepository
            .findTop20ByStatusAndProximaTentativaEmLessThanEqualOrderById(StatusEmail.PENDENTE, agora)
            .forEach { pendente ->
                transactionTemplate.executeWithoutResult {
                    enviar(pendente.id!!, remetente, agora)
                }
            }
    }

    private fun enviar(
        id: Long,
        remetente: JavaMailSender,
        agora: Instant,
    ) {
        val email = emailPendenteRepository.buscarParaEnvio(id) ?: return
        if (email.status != StatusEmail.PENDENTE) return

        try {
            val mensagem = remetente.createMimeMessage()
            val helper = MimeMessageHelper(mensagem, false, "UTF-8")
            helper.setTo(email.destinatario)
            helper.setSubject(email.assunto)
            helper.setText(email.corpoHtml, true)
            remetente.send(mensagem)

            email.status = StatusEmail.ENVIADO
            email.enviadoEm = agora
            email.ultimoErro = null
        } catch (excecao: Exception) {
            email.tentativas = (email.tentativas + 1).toShort()
            email.ultimoErro = excecao.message?.take(TAMANHO_MAXIMO_DO_ERRO)
            if (email.tentativas >= MAXIMO_DE_TENTATIVAS) {
                email.status = StatusEmail.FALHOU
            } else {
                email.proximaTentativaEm = agora.plus(ATRASO_ENTRE_TENTATIVAS.multipliedBy(email.tentativas.toLong()))
            }
            log.warn(
                "Falha ao enviar o e-mail {} (tentativa {}): {}",
                id,
                email.tentativas,
                excecao.javaClass.simpleName,
            )
        }
    }

    private companion object {
        const val MAXIMO_DE_TENTATIVAS: Short = 5
        const val TAMANHO_MAXIMO_DO_ERRO = 500
        val ATRASO_ENTRE_TENTATIVAS: Duration = Duration.ofMinutes(1)
    }
}
