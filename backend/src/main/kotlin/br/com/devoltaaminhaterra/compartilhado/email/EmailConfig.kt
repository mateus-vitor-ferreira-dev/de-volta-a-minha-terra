package br.com.devoltaaminhaterra.compartilhado.email

import org.springframework.beans.factory.ObjectProvider
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.JavaMailSenderImpl

/**
 * Escolhe como os e-mails da fila são entregues:
 * - `falso`: sempre usa [EnviadorDeEmailFalso] (padrão nos testes; nada sai para a internet).
 * - `smtp`: exige remetente e provedor SMTP (`SPRING_MAIL_HOST` ou `RESEND_API_KEY`).
 * - `auto` (padrão): usa SMTP real quando há remetente e provedor configurados; senão, usa o falso.
 */
@Configuration
class EmailConfig {
    @Bean
    fun enviadorDeEmail(
        javaMailSender: ObjectProvider<JavaMailSender>,
        @Value("\${app.email.modo:auto}") modo: String,
        @Value("\${app.email.remetente:}") remetente: String,
        @Value("\${app.email.resend-api-key:}") resendApiKey: String,
    ): EnviadorDeEmail {
        val modoNormalizado = modo.trim().lowercase()
        if (modoNormalizado == MODO_FALSO) return EnviadorDeEmailFalso()

        val provedor =
            javaMailSender.getIfAvailable()
                ?: resendApiKey.trim().takeIf { it.isNotEmpty() }?.let { criarSenderResend(it) }

        if (modoNormalizado == MODO_SMTP) {
            require(remetente.isNotBlank()) { "EMAIL_REMETENTE é obrigatório quando EMAIL_MODO=smtp" }
            requireNotNull(provedor) {
                "Configure RESEND_API_KEY ou SPRING_MAIL_HOST quando EMAIL_MODO=smtp"
            }
            return EnviadorDeEmailSmtp(provedor, remetente)
        }

        require(modoNormalizado == MODO_AUTO) {
            "EMAIL_MODO inválido: '$modo'. Use 'auto', 'smtp' ou 'falso'"
        }

        return if (remetente.isNotBlank() && provedor != null) {
            EnviadorDeEmailSmtp(provedor, remetente)
        } else {
            EnviadorDeEmailFalso()
        }
    }

    internal fun criarSenderResend(apiKey: String): JavaMailSenderImpl =
        JavaMailSenderImpl().apply {
            host = RESEND_SMTP_HOST
            port = RESEND_SMTP_PORT
            username = RESEND_SMTP_USERNAME
            password = apiKey
            defaultEncoding = "UTF-8"
            javaMailProperties["mail.smtp.auth"] = "true"
            javaMailProperties["mail.smtp.starttls.enable"] = "true"
            javaMailProperties["mail.smtp.starttls.required"] = "true"
            javaMailProperties["mail.smtp.connectiontimeout"] = SMTP_TIMEOUT_MS
            javaMailProperties["mail.smtp.timeout"] = SMTP_TIMEOUT_MS
            javaMailProperties["mail.smtp.writetimeout"] = SMTP_TIMEOUT_MS
        }

    private companion object {
        const val MODO_AUTO = "auto"
        const val MODO_SMTP = "smtp"
        const val MODO_FALSO = "falso"
        const val RESEND_SMTP_HOST = "smtp.resend.com"
        const val RESEND_SMTP_PORT = 587
        const val RESEND_SMTP_USERNAME = "resend"
        const val SMTP_TIMEOUT_MS = "10000"
    }
}
