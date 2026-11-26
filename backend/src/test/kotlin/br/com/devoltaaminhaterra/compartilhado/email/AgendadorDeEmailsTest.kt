package br.com.devoltaaminhaterra.compartilhado.email

import br.com.devoltaaminhaterra.TesteDeApi
import jakarta.mail.internet.InternetAddress
import jakarta.mail.internet.MimeMessage
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.support.DefaultListableBeanFactory
import org.springframework.mail.MailSendException
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.mail.javamail.JavaMailSenderImpl
import org.springframework.transaction.support.TransactionTemplate
import java.time.Duration
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AgendadorDeEmailsTest : TesteDeApi() {
    @Autowired
    private lateinit var emailPendenteRepository: EmailPendenteRepository

    @Autowired
    private lateinit var transactionTemplate: TransactionTemplate

    private val provedor = ProvedorFalso()

    @Test
    fun `envia com o remetente configurado e tira o e-mail da fila`() {
        enfileirar("bruno@email.com")

        agendador().enviarPendentes()

        assertEquals(1, provedor.enviados.size)
        val enviado = provedor.enviados.single()
        assertEquals(InternetAddress("avisos@devolta.app", "De volta à minha terra"), enviado.from.single())
        assertEquals("bruno@email.com", enviado.allRecipients.single().toString())
        assertEquals(0, emailPendenteRepository.count())
    }

    @Test
    fun `remetente com nome, como Nome mais endereco, vale como endereco e nome`() {
        enfileirar("bruno@email.com")

        agendador(remetente = "Carona da UFLA <avisos@devolta.app>").enviarPendentes()

        assertEquals(
            InternetAddress("avisos@devolta.app", "Carona da UFLA"),
            provedor.enviados
                .single()
                .from
                .single(),
        )
    }

    @Test
    fun `falha do provedor deixa o e-mail na fila para tentar de novo, sem guardar a mensagem do servidor`() {
        provedor.falhar = true
        enfileirar("bruno@email.com")

        agendador().enviarPendentes()

        val email = emailPendenteRepository.findAll().single()
        assertEquals(StatusEmail.PENDENTE, email.status)
        assertEquals(1, email.tentativas.toInt())
        assertEquals(relogio.instant().plus(Duration.ofMinutes(1)), email.proximaTentativaEm)
        assertFalse(email.ultimoErro.orEmpty().contains("bruno@email.com"))
    }

    @Test
    fun `antes da hora da próxima tentativa, não tenta de novo`() {
        provedor.falhar = true
        enfileirar("bruno@email.com")
        agendador().enviarPendentes()

        relogio.avancar(Duration.ofSeconds(30))
        agendador().enviarPendentes()

        assertEquals(
            1,
            emailPendenteRepository
                .findAll()
                .single()
                .tentativas
                .toInt(),
        )
    }

    @Test
    fun `desiste depois de 5 tentativas`() {
        provedor.falhar = true
        enfileirar("bruno@email.com")

        repeat(5) {
            agendador().enviarPendentes()
            relogio.avancar(Duration.ofMinutes(10))
        }
        agendador().enviarPendentes()

        val email = emailPendenteRepository.findAll().single()
        assertEquals(StatusEmail.FALHOU, email.status)
        assertEquals(5, email.tentativas.toInt())
    }

    @Test
    fun `e-mail com mais de um dia na fila é descartado em vez de enviado`() {
        enfileirar("bruno@email.com", criadoEm = relogio.instant().minus(Duration.ofHours(25)))

        agendador().enviarPendentes()

        assertTrue(provedor.enviados.isEmpty())
        assertEquals(StatusEmail.DESCARTADO, emailPendenteRepository.findAll().single().status)
    }

    @Test
    fun `sem remetente ou sem SMTP, não envia e deixa a fila como está`() {
        enfileirar("bruno@email.com")

        agendador(remetente = "").enviarPendentes()
        agendador(comProvedor = false).enviarPendentes()

        assertTrue(provedor.enviados.isEmpty())
        val email = emailPendenteRepository.findAll().single()
        assertEquals(StatusEmail.PENDENTE, email.status)
        assertEquals(0, email.tentativas.toInt())
    }

    @Test
    fun `falhados e descartados saem da tabela depois de 7 dias e os pendentes ficam`() {
        val antigo = relogio.instant().minus(Duration.ofDays(8))
        enfileirar("falhou@email.com", status = StatusEmail.FALHOU, atualizadoEm = antigo)
        enfileirar("recente@email.com", status = StatusEmail.FALHOU)
        enfileirar("pendente@email.com", criadoEm = antigo, atualizadoEm = antigo)

        agendador().apagarEncerrados()

        val restantes = emailPendenteRepository.findAll().map { it.destinatario }.toSet()
        assertEquals(setOf("recente@email.com", "pendente@email.com"), restantes)
        assertNull(emailPendenteRepository.findAll().find { it.destinatario == "falhou@email.com" })
    }

    private fun agendador(
        remetente: String = "avisos@devolta.app",
        comProvedor: Boolean = true,
    ): AgendadorDeEmails {
        val beans = DefaultListableBeanFactory()
        if (comProvedor) beans.registerSingleton("provedor", provedor)
        return AgendadorDeEmails(
            emailPendenteRepository = emailPendenteRepository,
            javaMailSender = beans.getBeanProvider(JavaMailSender::class.java),
            transactionTemplate = transactionTemplate,
            relogio = relogio,
            envioHabilitado = true,
            remetente = remetente,
        )
    }

    private fun enfileirar(
        destinatario: String,
        status: StatusEmail = StatusEmail.PENDENTE,
        criadoEm: Instant = relogio.instant(),
        atualizadoEm: Instant = criadoEm,
    ) {
        emailPendenteRepository.save(
            EmailPendente(
                destinatario = destinatario,
                assunto = "Nova reserva",
                corpoHtml = "<p>Olá</p>",
                corpoTexto = "Olá",
                proximaTentativaEm = criadoEm,
                criadoEm = criadoEm,
                atualizadoEm = atualizadoEm,
            ).also { it.status = status },
        )
    }

    /** SMTP de mentira: guarda o que seria enviado ou falha como um servidor fora do ar. */
    private class ProvedorFalso : JavaMailSenderImpl() {
        val enviados = mutableListOf<MimeMessage>()
        var falhar = false

        override fun doSend(
            mimeMessages: Array<out MimeMessage>,
            originalMessages: Array<out Any>?,
        ) {
            if (falhar) throw MailSendException("550 caixa de bruno@email.com não existe")
            enviados += mimeMessages
        }
    }
}
