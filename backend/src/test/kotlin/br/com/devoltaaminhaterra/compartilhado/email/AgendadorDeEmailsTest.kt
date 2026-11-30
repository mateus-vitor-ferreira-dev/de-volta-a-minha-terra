package br.com.devoltaaminhaterra.compartilhado.email

import br.com.devoltaaminhaterra.TesteDeApi
import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.read.ListAppender
import jakarta.mail.internet.InternetAddress
import jakarta.mail.internet.MimeMessage
import org.junit.jupiter.api.Test
import org.slf4j.LoggerFactory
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
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AgendadorDeEmailsTest : TesteDeApi() {
    @Autowired
    private lateinit var emailPendenteRepository: EmailPendenteRepository

    @Autowired
    private lateinit var transactionTemplate: TransactionTemplate

    @Autowired
    private lateinit var enviadorInjetadoNosTestes: EnviadorDeEmail

    private val provedor = ProvedorFalso()

    @Test
    fun `nos testes o bean ativo e o enviador falso e nada sai para a internet`() {
        assertIs<EnviadorDeEmailFalso>(enviadorInjetadoNosTestes)
    }

    @Test
    fun `envia via SMTP com o remetente configurado, marca enviado_em e limpa o corpo sensivel`() {
        enfileirar("bruno@email.com")

        agendadorSmtp().enviarPendentes()

        assertEquals(1, provedor.enviados.size)
        val enviado = provedor.enviados.single()
        assertEquals(InternetAddress("avisos@devolta.app", "De volta à minha terra"), enviado.from.single())
        assertEquals("bruno@email.com", enviado.allRecipients.single().toString())

        val registro = emailPendenteRepository.findAll().single()
        assertEquals(StatusEmail.ENVIADO, registro.status)
        assertEquals(relogio.instant(), registro.enviadoEm)
        assertEquals("", registro.corpoHtml)
        assertEquals("", registro.corpoTexto)
    }

    @Test
    fun `remetente com nome, como Nome mais endereco, vale como endereco e nome`() {
        enfileirar("bruno@email.com")

        agendadorSmtp(remetente = "Carona da UFLA <avisos@devolta.app>").enviarPendentes()

        assertEquals(
            InternetAddress("avisos@devolta.app", "Carona da UFLA"),
            provedor.enviados
                .single()
                .from
                .single(),
        )
    }

    @Test
    fun `enviador falso marca enviado_em, registra no log sem o endereco e nao usa rede`() {
        enfileirar("segredo@email.com")

        val logs =
            capturarLogs(EnviadorDeEmailFalso::class.java, AgendadorDeEmails::class.java) {
                agendador(EnviadorDeEmailFalso()).enviarPendentes()
            }

        val registro = emailPendenteRepository.findAll().single()
        assertEquals(StatusEmail.ENVIADO, registro.status)
        assertNotNull(registro.enviadoEm)
        assertEquals("", registro.corpoHtml)
        assertEquals("", registro.corpoTexto)
        assertTrue(provedor.enviados.isEmpty())
        assertTrue(logs.any { it.contains("enviado") })
        assertTrue(logs.none { it.contains("segredo@email.com") })
    }

    @Test
    fun `falha do provedor usa espera crescente de 1, 5, 15 e 60 minutos e nao vaza email nos logs`() {
        provedor.falhar = true
        enfileirar("bruno@email.com")

        val logs =
            capturarLogs(AgendadorDeEmails::class.java, EnviadorDeEmailSmtp::class.java) {
                val esperasEsperadas = listOf(1L, 5L, 15L, 60L)
                for ((indice, minutos) in esperasEsperadas.withIndex()) {
                    val instanteDaTentativa = relogio.instant()
                    agendadorSmtp().enviarPendentes()

                    val email = emailPendenteRepository.findAll().single()
                    assertEquals(StatusEmail.PENDENTE, email.status)
                    assertEquals(indice + 1, email.tentativas.toInt())
                    assertNull(email.enviadoEm)
                    assertEquals(instanteDaTentativa.plus(Duration.ofMinutes(minutos)), email.proximaTentativaEm)
                    assertFalse(email.ultimoErro.orEmpty().contains("bruno@email.com"))

                    // Antes do prazo, o agendador não tenta novamente
                    relogio.avancar(Duration.ofSeconds(30))
                    agendadorSmtp().enviarPendentes()
                    assertEquals(
                        indice + 1,
                        emailPendenteRepository
                            .findAll()
                            .single()
                            .tentativas
                            .toInt(),
                    )

                    // Avança até o momento da próxima tentativa
                    relogio.avancar(Duration.ofMinutes(minutos))
                }

                // 5ª tentativa falha: desiste definitivamente
                agendadorSmtp().enviarPendentes()
                val final = emailPendenteRepository.findAll().single()
                assertEquals(StatusEmail.FALHOU, final.status)
                assertEquals(5, final.tentativas.toInt())
                assertNull(final.enviadoEm)

                // Execuções seguintes não tentam mais
                relogio.avancar(Duration.ofHours(2))
                agendadorSmtp().enviarPendentes()
                assertEquals(
                    5,
                    emailPendenteRepository
                        .findAll()
                        .single()
                        .tentativas
                        .toInt(),
                )
            }

        assertTrue(logs.isNotEmpty())
        assertTrue(logs.none { it.contains("bruno@email.com") })
    }

    @Test
    fun `e-mail com mais de um dia na fila e descartado em vez de enviado`() {
        enfileirar("bruno@email.com", criadoEm = relogio.instant().minus(Duration.ofHours(25)))

        agendadorSmtp().enviarPendentes()

        assertTrue(provedor.enviados.isEmpty())
        assertEquals(StatusEmail.DESCARTADO, emailPendenteRepository.findAll().single().status)
    }

    @Test
    fun `envio desabilitado deixa a fila intacta`() {
        enfileirar("bruno@email.com")

        agendador(EnviadorDeEmailFalso(), envioHabilitado = false).enviarPendentes()

        val email = emailPendenteRepository.findAll().single()
        assertEquals(StatusEmail.PENDENTE, email.status)
        assertEquals(0, email.tentativas.toInt())
        assertNull(email.enviadoEm)
    }

    @Test
    fun `enviados, falhados e descartados saem da tabela depois de 7 dias e os pendentes ficam`() {
        val antigo = relogio.instant().minus(Duration.ofDays(8))
        enfileirar("enviado@email.com", status = StatusEmail.ENVIADO, atualizadoEm = antigo)
        enfileirar("falhou@email.com", status = StatusEmail.FALHOU, atualizadoEm = antigo)
        enfileirar("recente@email.com", status = StatusEmail.ENVIADO)
        enfileirar("pendente@email.com", criadoEm = antigo, atualizadoEm = antigo)

        agendadorSmtp().apagarEncerrados()

        val restantes = emailPendenteRepository.findAll().map { it.destinatario }.toSet()
        assertEquals(setOf("recente@email.com", "pendente@email.com"), restantes)
        assertNull(emailPendenteRepository.findAll().find { it.destinatario == "enviado@email.com" })
        assertNull(emailPendenteRepository.findAll().find { it.destinatario == "falhou@email.com" })
    }

    @Test
    fun `configuracao escolhe enviador falso em dev e SMTP da Resend quando RESEND_API_KEY esta definida`() {
        val config = EmailConfig()
        val beansVazios = DefaultListableBeanFactory().getBeanProvider(JavaMailSender::class.java)

        assertIs<EnviadorDeEmailFalso>(
            config.enviadorDeEmail(beansVazios, modo = "auto", remetente = "", resendApiKey = ""),
        )
        assertIs<EnviadorDeEmailFalso>(
            config.enviadorDeEmail(
                beansVazios,
                modo = "falso",
                remetente = "avisos@devolta.app",
                resendApiKey = "re_teste",
            ),
        )
        assertIs<EnviadorDeEmailSmtp>(
            config.enviadorDeEmail(
                beansVazios,
                modo = "auto",
                remetente = "avisos@devolta.app",
                resendApiKey = "re_teste",
            ),
        )

        val senderResend = config.criarSenderResend("re_teste")
        assertEquals("smtp.resend.com", senderResend.host)
        assertEquals(587, senderResend.port)
        assertEquals("resend", senderResend.username)
        assertEquals("re_teste", senderResend.password)
        assertEquals("true", senderResend.javaMailProperties["mail.smtp.starttls.required"])
    }

    private fun agendadorSmtp(remetente: String = "avisos@devolta.app"): AgendadorDeEmails =
        agendador(EnviadorDeEmailSmtp(provedor, remetente))

    private fun agendador(
        enviador: EnviadorDeEmail,
        envioHabilitado: Boolean = true,
    ): AgendadorDeEmails =
        AgendadorDeEmails(
            emailPendenteRepository = emailPendenteRepository,
            enviadorDeEmail = enviador,
            transactionTemplate = transactionTemplate,
            relogio = relogio,
            envioHabilitado = envioHabilitado,
        )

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

    private fun capturarLogs(
        vararg classes: Class<*>,
        bloco: () -> Unit,
    ): List<String> {
        val mensagens = mutableListOf<String>()
        val appender =
            object : ListAppender<ILoggingEvent>() {
                override fun append(eventObject: ILoggingEvent) {
                    super.append(eventObject)
                    mensagens += eventObject.formattedMessage
                }
            }
        appender.start()
        val loggers = classes.map { LoggerFactory.getLogger(it) as Logger }
        loggers.forEach { it.addAppender(appender) }
        try {
            bloco()
        } finally {
            loggers.forEach { it.detachAppender(appender) }
            appender.stop()
        }
        return mensagens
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
