package br.com.devoltaaminhaterra.compartilhado.email

import jakarta.mail.internet.InternetAddress
import org.slf4j.LoggerFactory
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.MimeMessageHelper

/**
 * Canal de entrega de um e-mail já persistido na fila `emails_pendentes`.
 * Em desenvolvimento e nos testes usa [EnviadorDeEmailFalso], garantindo que nada saia para a internet.
 */
fun interface EnviadorDeEmail {
    fun enviar(email: EmailPendente)
}

/**
 * Enviador para desenvolvimento e testes: não faz nenhuma chamada de rede e só registra o ID
 * no log, nunca o endereço do destinatário (LGPD).
 */
class EnviadorDeEmailFalso : EnviadorDeEmail {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun enviar(email: EmailPendente) {
        log.info("E-mail {} enviado (modo simulado)", email.id)
    }
}

/**
 * Enviador real via SMTP (Resend ou outro provedor configurado em `SPRING_MAIL_*`), com STARTTLS.
 */
class EnviadorDeEmailSmtp(
    private val javaMailSender: JavaMailSender,
    private val remetente: String,
) : EnviadorDeEmail {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun enviar(email: EmailPendente) {
        val mensagem = javaMailSender.createMimeMessage()
        val helper = MimeMessageHelper(mensagem, true, "UTF-8")
        helper.setFrom(enderecoDoRemetente(remetente))
        helper.setTo(email.destinatario)
        helper.setSubject(email.assunto)
        helper.setText(email.corpoTexto, email.corpoHtml)
        javaMailSender.send(mensagem)
        log.info("E-mail {} enviado via SMTP", email.id)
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

    private companion object {
        const val NOME_DO_REMETENTE = "De volta à minha terra"
    }
}
