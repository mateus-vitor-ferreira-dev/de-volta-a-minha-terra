package br.com.devoltaaminhaterra.reserva

import br.com.devoltaaminhaterra.TesteDeApi
import jakarta.servlet.http.Cookie
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.post

/**
 * Base dos testes de reserva e cancelamento: pessoas com WhatsApp e Pix no perfil, viagens de Lavras
 * para Guapé anunciadas pela API e reservas feitas como o app faz. O relógio começa em
 * 2026-10-01T12:00:00Z, 9h no horário de Brasília.
 */
abstract class TesteDeReserva : TesteDeApi() {
    @Autowired
    protected lateinit var reservaRepository: ReservaRepository

    @Autowired
    protected lateinit var jdbcTemplate: JdbcTemplate

    private var motoristaPadrao: Cookie? = null

    /** Anuncia pela API; sem `motorista`, quem anuncia é a Ana. */
    protected fun anunciarViagem(
        motorista: Cookie? = null,
        data: String = "2026-10-16",
        origem: Long = LAVRAS,
        destino: Long = GUAPE,
        vagasTotal: Int = 3,
        temDivisaoDeCustos: Boolean = true,
        precoCentavos: Int? = 2500,
    ): Long {
        val sessao = motorista ?: motoristaPadrao ?: entrarComo("ana@email.com").also { motoristaPadrao = it }
        return idDe(
            mockMvc
                .post("/api/viagens") {
                    comCsrf()
                    cookie(sessao)
                    contentType = MediaType.APPLICATION_JSON
                    content =
                        """
                        {"origemCidadeId":$origem,"destinoCidadeId":$destino,"data":"$data","hora":"17:00",
                         "vagasTotal":$vagasTotal,"temDivisaoDeCustos":$temDivisaoDeCustos,"precoCentavos":$precoCentavos,
                         "pontoDeEncontro":"Portaria da UFLA"}
                        """.trimIndent()
                }.andExpect { status { isCreated() } },
        )
    }

    protected fun entrarComo(
        email: String,
        whatsapp: String? = "35900000000",
        nome: String = "Ana Souza",
    ): Cookie {
        val sessao = cadastrar(nome = nome, email = email).cookieDeSessao()
        jdbcTemplate.update(
            "update usuarios set chave_pix = 'chave-pix-ficticia', whatsapp = ? where email = ?",
            whatsapp,
            email,
        )
        return sessao
    }

    protected fun reservar(
        sessao: Cookie,
        viagemId: Long,
        vagas: Int? = null,
        corpo: String = """{"vagas":$vagas}""",
    ): ResultActionsDsl =
        mockMvc.post("/api/viagens/$viagemId/reservas") {
            comCsrf()
            cookie(sessao)
            contentType = MediaType.APPLICATION_JSON
            content = corpo
        }

    protected fun idDe(resposta: ResultActionsDsl): Long =
        Regex("\"id\":(\\d+)")
            .find(resposta.andReturn().response.contentAsString)!!
            .groupValues[1]
            .toLong()

    protected companion object {
        const val LAVRAS = 3138203L
        const val GUAPE = 3128105L
        const val PERDOES = 3149903L
    }
}
