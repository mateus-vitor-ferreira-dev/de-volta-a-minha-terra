package br.com.devoltaaminhaterra.reserva

import jakarta.servlet.http.Cookie
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.post
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NotificacaoPorEmailTest : TesteDeReserva() {
    @Test
    fun `reserva confirmada enfileira e-mail para o motorista e para o passageiro`() {
        val viagemId = anunciarViagem(vagasTotal = 3, precoCentavos = 2500)
        val bruno = entrarComo("bruno@email.com", nome = "Bruno Lima")

        reservar(bruno, viagemId, vagas = 2).andExpect { status { isCreated() } }

        val emails = emailsPendentes()
        assertEquals(2, emails.size)

        val paraMotorista = emails[0]
        assertEquals("ana@email.com", paraMotorista["destinatario"])
        assertTrue(paraMotorista.texto("assunto").contains("Bruno Lima"))
        assertTrue(paraMotorista.texto("corpo_html").contains("Bruno Lima"))
        assertTrue(paraMotorista.texto("corpo_html").contains("2 vagas"))
        assertTrue(paraMotorista.texto("corpo_html").contains("/viagens/$viagemId"))
        assertTrue(paraMotorista.texto("corpo_texto").contains("2 vagas"))

        val paraPassageiro = emails[1]
        assertEquals("bruno@email.com", paraPassageiro["destinatario"])
        assertTrue(paraPassageiro.texto("corpo_html").contains("50,00"))
        assertTrue(paraPassageiro.texto("corpo_html").contains("chave-pix-ficticia"))
        assertTrue(paraPassageiro.texto("corpo_html").contains("wa.me/5535900000000"))
        assertTrue(paraPassageiro.texto("corpo_html").contains("/viagens/$viagemId"))
        assertTrue(paraPassageiro.texto("corpo_html").contains("Portaria da UFLA"))
        assertTrue(paraPassageiro.texto("corpo_texto").contains("Chave Pix: chave-pix-ficticia"))
        assertTrue(paraPassageiro.texto("corpo_texto").contains("Ponto de encontro: Portaria da UFLA"))
    }

    @Test
    fun `carona gratuita diz isso no e-mail em vez de R$ 0,00`() {
        val viagemId = anunciarViagem(vagasTotal = 2, temDivisaoDeCustos = false, precoCentavos = null)
        val bruno = entrarComo("bruno@email.com", nome = "Bruno Lima")

        reservar(bruno, viagemId, vagas = 1).andExpect { status { isCreated() } }

        val paraPassageiro = emailsPendentes().last().texto("corpo_html")
        assertTrue(paraPassageiro.contains("Carona gratuita"))
        assertFalse(paraPassageiro.contains("0,00"))
    }

    @Test
    fun `excluir a conta apaga os e-mails da pessoa que ainda estavam na fila`() {
        val viagemId = anunciarViagem(vagasTotal = 2)
        val bruno = entrarComo("bruno@email.com", nome = "Bruno Lima")
        reservar(bruno, viagemId, vagas = 1).andExpect { status { isCreated() } }

        mockMvc
            .delete("/api/usuarios/eu") {
                comCsrf()
                cookie(bruno)
                contentType = MediaType.APPLICATION_JSON
                content = """{"senha":"senha-segura"}"""
            }.andExpect { status { isNoContent() } }

        val destinatarios = emailsPendentes().map { it["destinatario"] }
        assertFalse("bruno@email.com" in destinatarios)
        assertTrue("ana@email.com" in destinatarios)
    }

    @Test
    fun `nome com HTML sai escapado no corpo do e-mail`() {
        val viagemId = anunciarViagem(vagasTotal = 2)
        val bruno = entrarComo("bruno@email.com", nome = "Bruno <script>alert(1)</script>")

        reservar(bruno, viagemId, vagas = 1).andExpect { status { isCreated() } }

        val corpo = emailsPendentes().first().texto("corpo_html")
        assertTrue(corpo.contains("&lt;script&gt;"))
        assertFalse(corpo.contains("<script>"))
    }

    @Test
    fun `passageiro cancela a reserva e o motorista recebe o aviso`() {
        val viagemId = anunciarViagem(vagasTotal = 3)
        val bruno = entrarComo("bruno@email.com", nome = "Bruno Lima")
        val reservaId = idDe(reservar(bruno, viagemId, vagas = 2))

        cancelarReserva(bruno, reservaId).andExpect { status { isOk() } }

        val aviso = emailsPendentes().last()
        assertEquals("ana@email.com", aviso["destinatario"])
        assertTrue(aviso.texto("assunto").contains("Bruno Lima"))
        assertTrue(aviso.texto("corpo_html").contains("cancelou a reserva de 2 vagas"))
    }

    @Test
    fun `motorista remove o passageiro e ele recebe o aviso`() {
        val ana = entrarComo("ana@email.com")
        val viagemId = anunciarViagem(motorista = ana, vagasTotal = 2)
        val bruno = entrarComo("bruno@email.com", nome = "Bruno Lima")
        val reservaId = idDe(reservar(bruno, viagemId, vagas = 1))

        removerPassageiro(ana, viagemId, reservaId).andExpect { status { isNoContent() } }

        val aviso = emailsPendentes().last()
        assertEquals("bruno@email.com", aviso["destinatario"])
        assertTrue(aviso.texto("corpo_html").contains("Ana Souza removeu você"))
    }

    @Test
    fun `motorista cancela a viagem e cada passageiro confirmado recebe o aviso`() {
        val ana = entrarComo("ana@email.com")
        val viagemId = anunciarViagem(motorista = ana, vagasTotal = 4)
        val bruno = entrarComo("bruno@email.com", nome = "Bruno Lima")
        val carla = entrarComo("carla@email.com", nome = "Carla Dias")
        val davi = entrarComo("davi@email.com", nome = "Davi Rocha")
        reservar(bruno, viagemId, vagas = 1)
        val reservaDaCarla = idDe(reservar(carla, viagemId, vagas = 1))
        reservar(davi, viagemId, vagas = 1)
        cancelarReserva(carla, reservaDaCarla)

        cancelarViagem(ana, viagemId).andExpect { status { isOk() } }

        val avisos =
            emailsPendentes()
                .filter { it.texto("assunto").startsWith("Viagem cancelada") }
                .map { it["destinatario"] }
        assertEquals(setOf("bruno@email.com", "davi@email.com"), avisos.toSet())
    }

    private fun emailsPendentes(): List<Map<String, Any?>> =
        jdbcTemplate.queryForList(
            "select destinatario, assunto, corpo_html, corpo_texto from emails_pendentes order by id",
        )

    private fun Map<String, Any?>.texto(coluna: String): String = getValue(coluna) as String

    private fun cancelarReserva(
        sessao: Cookie,
        reservaId: Long,
    ): ResultActionsDsl =
        mockMvc.post("/api/reservas/$reservaId/cancelamento") {
            comCsrf()
            cookie(sessao)
        }

    private fun removerPassageiro(
        sessao: Cookie,
        viagemId: Long,
        reservaId: Long,
    ): ResultActionsDsl =
        mockMvc.delete("/api/viagens/$viagemId/reservas/$reservaId") {
            comCsrf()
            cookie(sessao)
        }

    private fun cancelarViagem(
        sessao: Cookie,
        viagemId: Long,
    ): ResultActionsDsl =
        mockMvc.post("/api/viagens/$viagemId/cancelamento") {
            comCsrf()
            cookie(sessao)
        }
}
