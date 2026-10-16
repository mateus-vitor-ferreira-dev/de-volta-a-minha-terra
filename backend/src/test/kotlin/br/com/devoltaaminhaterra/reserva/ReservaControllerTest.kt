package br.com.devoltaaminhaterra.reserva

import br.com.devoltaaminhaterra.TesteDeApi
import jakarta.servlet.http.Cookie
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.test.assertEquals

/** O relógio dos testes começa em 2026-10-01T12:00:00Z, 9h no horário de Brasília. */
class ReservaControllerTest : TesteDeApi() {
    @Autowired
    private lateinit var reservaRepository: ReservaRepository

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Test
    fun `passageiro reserva N vagas, a reserva sai confirmada e as vagas livres caem N`() {
        val viagemId = anunciarViagem(vagasTotal = 3, precoCentavos = 2500)
        val bruno = entrarComo("bruno@email.com")

        reservar(bruno, viagemId, vagas = 2).andExpect {
            status { isCreated() }
            jsonPath("$.id") { isNumber() }
            jsonPath("$.vagas") { value(2) }
            jsonPath("$.status") { value("CONFIRMADA") }
            jsonPath("$.valorTotalCentavos") { value(5000) }
            jsonPath("$.viagem.id") { value(viagemId.toInt()) }
            jsonPath("$.viagem.vagasLivres") { value(1) }
        }

        mockMvc.get("/api/viagens/$viagemId").andExpect {
            jsonPath("$.vagasTotal") { value(3) }
            jsonPath("$.vagasLivres") { value(1) }
        }
        mockMvc.get("/api/viagens?origem=$LAVRAS&destino=$GUAPE&data=2026-10-16").andExpect {
            jsonPath("$.noDia[0].vagasLivres") { value(1) }
        }
        val reserva = reservaRepository.findAll().single()
        assertEquals(StatusReserva.CONFIRMADA, reserva.status)
        assertEquals(relogio.instant(), reserva.criadoEm)
    }

    @Test
    fun `viagem que lota sai da busca`() {
        val viagemId = anunciarViagem(vagasTotal = 2)
        reservar(entrarComo("bruno@email.com"), viagemId, vagas = 2).andExpect { status { isCreated() } }

        mockMvc.get("/api/viagens/$viagemId").andExpect { jsonPath("$.vagasLivres") { value(0) } }
        mockMvc.get("/api/viagens?origem=$LAVRAS&destino=$GUAPE&data=2026-10-16").andExpect {
            jsonPath("$.noDia.length()") { value(0) }
        }
    }

    @Test
    fun `mais vagas do que as livres devolve 409 SEM_VAGAS e nao reserva`() {
        val viagemId = anunciarViagem(vagasTotal = 3)
        reservar(entrarComo("bruno@email.com"), viagemId, vagas = 2)

        reservar(entrarComo("carla@email.com"), viagemId, vagas = 2).andExpect {
            status { isConflict() }
            jsonPath("$.codigo") { value("SEM_VAGAS") }
            jsonPath("$.mensagem") { value("Não há vagas suficientes: só resta 1") }
        }
        assertEquals(1, reservaRepository.count())
    }

    @Test
    fun `duas pessoas na ultima vaga ao mesmo tempo, so uma fica com ela`() {
        val viagemId = anunciarViagem(vagasTotal = 1)
        val passageiros = (1..5).map { entrarComo("passageiro$it@email.com") }

        val status = reservarAoMesmoTempo(passageiros, viagemId)

        assertEquals(1, status.count { it == 201 }, "status: $status")
        assertEquals(4, status.count { it == 409 }, "status: $status")
        assertEquals(1, reservaRepository.count())
        mockMvc.get("/api/viagens/$viagemId").andExpect { jsonPath("$.vagasLivres") { value(0) } }
    }

    @Test
    fun `muitas pessoas disputando poucas vagas nunca passam do total`() {
        val viagemId = anunciarViagem(vagasTotal = 3)
        val passageiros = (1..8).map { entrarComo("passageiro$it@email.com") }

        val status = reservarAoMesmoTempo(passageiros, viagemId)

        assertEquals(3, status.count { it == 201 }, "status: $status")
        assertEquals(5, status.count { it == 409 }, "status: $status")
        val ocupadas = jdbcTemplate.queryForObject("select sum(vagas) from reservas", Int::class.java)
        assertEquals(3, ocupadas)
    }

    @Test
    fun `quem perdeu a ultima vaga recebe a mensagem de que a viagem lotou`() {
        val viagemId = anunciarViagem(vagasTotal = 1)
        reservar(entrarComo("bruno@email.com"), viagemId, vagas = 1)

        reservar(entrarComo("carla@email.com"), viagemId, vagas = 1).andExpect {
            status { isConflict() }
            jsonPath("$.codigo") { value("SEM_VAGAS") }
            jsonPath("$.mensagem") { value("Não há vagas suficientes: a viagem lotou") }
        }
    }

    @Test
    fun `segunda reserva do mesmo passageiro na mesma viagem devolve 409`() {
        val viagemId = anunciarViagem(vagasTotal = 4)
        val bruno = entrarComo("bruno@email.com")
        reservar(bruno, viagemId, vagas = 1)

        reservar(bruno, viagemId, vagas = 1).andExpect {
            status { isConflict() }
            jsonPath("$.codigo") { value("RESERVA_EXISTENTE") }
        }
        assertEquals(1, reservaRepository.count())
    }

    @Test
    fun `motorista nao reserva a propria viagem`() {
        val ana = entrarComo("ana@email.com")
        val viagemId = anunciarViagem(motorista = ana)

        reservar(ana, viagemId, vagas = 1).andExpect {
            status { isConflict() }
            jsonPath("$.codigo") { value("VIAGEM_PROPRIA") }
        }
        assertEquals(0, reservaRepository.count())
    }

    @Test
    fun `viagem cancelada, que ja partiu ou de conta removida nao aceita reserva`() {
        val bruno = entrarComo("bruno@email.com")

        val cancelada = anunciarViagem(data = "2026-10-16")
        jdbcTemplate.update("update viagens set status = 'CANCELADA' where id = ?", cancelada)
        reservar(bruno, cancelada, vagas = 1).andExpect {
            status { isConflict() }
            jsonPath("$.codigo") { value("VIAGEM_INDISPONIVEL") }
        }

        val amanha = anunciarViagem(motorista = entrarComo("carla@email.com"), data = "2026-10-02")
        relogio.avancar(Duration.ofDays(2))
        reservar(bruno, amanha, vagas = 1).andExpect {
            status { isConflict() }
            jsonPath("$.codigo") { value("VIAGEM_INDISPONIVEL") }
        }

        val deContaRemovida = anunciarViagem(motorista = entrarComo("davi@email.com"), data = "2026-10-20")
        jdbcTemplate.update("update usuarios set removido_em = now() where email = 'davi@email.com'")
        reservar(bruno, deContaRemovida, vagas = 1).andExpect {
            status { isConflict() }
            jsonPath("$.codigo") { value("VIAGEM_INDISPONIVEL") }
        }
        assertEquals(0, reservaRepository.count())
    }

    @Test
    fun `passageiro sem WhatsApp no perfil devolve 422 e nao reserva`() {
        val viagemId = anunciarViagem()
        val semWhatsapp = entrarComo("bruno@email.com", whatsapp = null)
        val emBranco = entrarComo("carla@email.com", whatsapp = "  ")

        reservar(semWhatsapp, viagemId, vagas = 1).andExpect {
            status { isUnprocessableContent() }
            jsonPath("$.codigo") { value("WHATSAPP_OBRIGATORIO") }
        }
        reservar(emBranco, viagemId, vagas = 1).andExpect {
            jsonPath("$.codigo") { value("WHATSAPP_OBRIGATORIO") }
        }
        assertEquals(0, reservaRepository.count())
    }

    @Test
    fun `carona gratuita tem valor total zero`() {
        val viagemId = anunciarViagem(temDivisaoDeCustos = false, precoCentavos = null)

        reservar(entrarComo("bruno@email.com"), viagemId, vagas = 2).andExpect {
            status { isCreated() }
            jsonPath("$.valorTotalCentavos") { value(0) }
        }
    }

    @Test
    fun `vagas fora de 1 a 6 ou faltando devolvem 400`() {
        val viagemId = anunciarViagem()
        val bruno = entrarComo("bruno@email.com")

        reservar(bruno, viagemId, vagas = 0).andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.vagas") { value("Reserve de 1 a 6 vagas") }
        }
        reservar(bruno, viagemId, vagas = 7).andExpect {
            jsonPath("$.campos.vagas") { value("Reserve de 1 a 6 vagas") }
        }
        reservar(bruno, viagemId, corpo = "{}").andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.vagas") { value("Informe quantas vagas") }
        }
        assertEquals(0, reservaRepository.count())
    }

    @Test
    fun `viagem inexistente devolve 404`() {
        reservar(entrarComo("bruno@email.com"), viagemId = 999, vagas = 1).andExpect {
            status { isNotFound() }
            jsonPath("$.codigo") { value("NAO_ENCONTRADO") }
        }
    }

    @Test
    fun `reservar sem sessao devolve 401 e sem CSRF devolve 403`() {
        val viagemId = anunciarViagem()

        mockMvc
            .post("/api/viagens/$viagemId/reservas") {
                comCsrf()
                contentType = MediaType.APPLICATION_JSON
                content = """{"vagas":1}"""
            }.andExpect {
                status { isUnauthorized() }
                jsonPath("$.codigo") { value("NAO_AUTENTICADO") }
            }
        mockMvc
            .post("/api/viagens/$viagemId/reservas") {
                cookie(entrarComo("bruno@email.com"))
                contentType = MediaType.APPLICATION_JSON
                content = """{"vagas":1}"""
            }.andExpect {
                status { isForbidden() }
                jsonPath("$.codigo") { value("CSRF_INVALIDO") }
            }
        assertEquals(0, reservaRepository.count())
    }

    @Test
    fun `passageiro e motorista abrem a reserva, outra pessoa nao`() {
        val ana = entrarComo("ana@email.com")
        val viagemId = anunciarViagem(motorista = ana, precoCentavos = 3000)
        val bruno = entrarComo("bruno@email.com")
        val reservaId = idDe(reservar(bruno, viagemId, vagas = 2))

        mockMvc.get("/api/reservas/$reservaId") { cookie(bruno) }.andExpect {
            status { isOk() }
            jsonPath("$.vagas") { value(2) }
            jsonPath("$.valorTotalCentavos") { value(6000) }
            jsonPath("$.viagem.origem.nome") { value("Lavras") }
            jsonPath("$.viagem.motorista.nome") { value("Ana Souza") }
        }
        mockMvc.get("/api/reservas/$reservaId") { cookie(ana) }.andExpect { status { isOk() } }
        mockMvc.get("/api/reservas/$reservaId") { cookie(entrarComo("carla@email.com")) }.andExpect {
            status { isNotFound() }
            jsonPath("$.codigo") { value("NAO_ENCONTRADO") }
        }
        mockMvc.get("/api/reservas/999") { cookie(bruno) }.andExpect { status { isNotFound() } }
        mockMvc.get("/api/reservas/$reservaId").andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `minha reserva na viagem aparece para quem reservou e da 204 para quem nao`() {
        val viagemId = anunciarViagem(vagasTotal = 3)
        val bruno = entrarComo("bruno@email.com")
        val reservaId = idDe(reservar(bruno, viagemId, vagas = 2))

        mockMvc.get("/api/viagens/$viagemId/reservas/minha") { cookie(bruno) }.andExpect {
            status { isOk() }
            jsonPath("$.id") { value(reservaId.toInt()) }
            jsonPath("$.vagas") { value(2) }
        }
        mockMvc.get("/api/viagens/$viagemId/reservas/minha") { cookie(entrarComo("carla@email.com")) }.andExpect {
            status { isNoContent() }
        }
        mockMvc.get("/api/viagens/$viagemId/reservas/minha").andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `passageiro ve valor total, chave Pix e WhatsApp do motorista e o motorista ve o do passageiro`() {
        val ana = entrarComo("ana@email.com", whatsapp = "35999990000")
        val viagemId = anunciarViagem(motorista = ana, precoCentavos = 2500)
        val bruno = entrarComo("bruno@email.com", whatsapp = "35988887777", nome = "Bruno Lima")
        jdbcTemplate.update(
            "update usuarios set foto_url = 'https://exemplo.com/bruno.jpg' where email = 'bruno@email.com'",
        )
        val reservaId = idDe(reservar(bruno, viagemId, vagas = 2))

        for (quem in listOf(bruno, ana)) {
            mockMvc.get("/api/reservas/$reservaId") { cookie(quem) }.andExpect {
                status { isOk() }
                jsonPath("$.valorTotalCentavos") { value(5000) }
                jsonPath("$.contatoDoMotorista.whatsapp") { value("35999990000") }
                jsonPath("$.contatoDoMotorista.chavePix") { value("chave-pix-ficticia") }
                jsonPath("$.passageiro.nome") { value("Bruno Lima") }
                jsonPath("$.passageiro.fotoUrl") { value("https://exemplo.com/bruno.jpg") }
                jsonPath("$.passageiro.whatsapp") { value("35988887777") }
            }
        }
    }

    @Test
    fun `a resposta da reserva ja traz os contatos`() {
        val viagemId = anunciarViagem()

        reservar(entrarComo("bruno@email.com"), viagemId, vagas = 1).andExpect {
            status { isCreated() }
            jsonPath("$.contatoDoMotorista.whatsapp") { value("35900000000") }
            jsonPath("$.contatoDoMotorista.chavePix") { value("chave-pix-ficticia") }
        }
    }

    @Test
    fun `carona gratuita nao mostra a chave Pix`() {
        val viagemId = anunciarViagem(temDivisaoDeCustos = false, precoCentavos = null)

        reservar(entrarComo("bruno@email.com"), viagemId, vagas = 1).andExpect {
            status { isCreated() }
            jsonPath("$.valorTotalCentavos") { value(0) }
            jsonPath("$.contatoDoMotorista.whatsapp") { value("35900000000") }
            jsonPath("$.contatoDoMotorista.chavePix") { value(null) }
        }
    }

    @Test
    fun `reserva que deixou de estar confirmada perde os contatos`() {
        val viagemId = anunciarViagem()
        val bruno = entrarComo("bruno@email.com")
        val reservaId = idDe(reservar(bruno, viagemId, vagas = 1))
        jdbcTemplate.update("update reservas set status = 'CANCELADA' where id = ?", reservaId)

        mockMvc.get("/api/reservas/$reservaId") { cookie(bruno) }.andExpect {
            status { isOk() }
            jsonPath("$.status") { value("CANCELADA") }
            jsonPath("$.contatoDoMotorista") { value(null) }
            jsonPath("$.passageiro.whatsapp") { value(null) }
        }
    }

    @Test
    fun `motorista ve os passageiros confirmados com WhatsApp, e so ele`() {
        val ana = entrarComo("ana@email.com")
        val viagemId = anunciarViagem(motorista = ana, vagasTotal = 4)
        val bruno = entrarComo("bruno@email.com", whatsapp = "35988887777")
        val carla = entrarComo("carla@email.com", whatsapp = "35977776666")
        reservar(bruno, viagemId, vagas = 1)
        relogio.avancar(Duration.ofMinutes(5))
        reservar(carla, viagemId, vagas = 2)
        val davi = entrarComo("davi@email.com")
        val reservaDoDavi = idDe(reservar(davi, viagemId, vagas = 1))
        jdbcTemplate.update("update reservas set status = 'CANCELADA' where id = ?", reservaDoDavi)

        mockMvc.get("/api/viagens/$viagemId/passageiros") { cookie(ana) }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(2) }
            jsonPath("$[0].vagas") { value(1) }
            jsonPath("$[0].passageiro.whatsapp") { value("35988887777") }
            jsonPath("$[0].passageiro.fotoUrl") { value(null) }
            jsonPath("$[1].vagas") { value(2) }
            jsonPath("$[1].passageiro.whatsapp") { value("35977776666") }
        }
        mockMvc.get("/api/viagens/$viagemId/passageiros") { cookie(bruno) }.andExpect {
            status { isNotFound() }
        }
        mockMvc.get("/api/viagens/999/passageiros") { cookie(ana) }.andExpect { status { isNotFound() } }
        mockMvc.get("/api/viagens/$viagemId/passageiros").andExpect { status { isUnauthorized() } }
    }

    /** Dispara as reservas de todos ao mesmo tempo e devolve o status HTTP de cada uma. */
    private fun reservarAoMesmoTempo(
        passageiros: List<Cookie>,
        viagemId: Long,
    ): List<Int> {
        val largada = CountDownLatch(1)
        val executor = Executors.newFixedThreadPool(passageiros.size)
        try {
            val pedidos =
                passageiros.map { sessao ->
                    executor.submit<Int> {
                        largada.await()
                        reservar(sessao, viagemId, vagas = 1).andReturn().response.status
                    }
                }
            largada.countDown()
            return pedidos.map { it.get(30, TimeUnit.SECONDS) }
        } finally {
            executor.shutdownNow()
        }
    }

    private var motoristaPadrao: Cookie? = null

    /** Anuncia pela API, como o app faz; sem `motorista`, quem anuncia é a Ana. */
    private fun anunciarViagem(
        motorista: Cookie? = null,
        data: String = "2026-10-16",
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
                        {"origemCidadeId":$LAVRAS,"destinoCidadeId":$GUAPE,"data":"$data","hora":"17:00",
                         "vagasTotal":$vagasTotal,"temDivisaoDeCustos":$temDivisaoDeCustos,"precoCentavos":$precoCentavos}
                        """.trimIndent()
                }.andExpect { status { isCreated() } },
        )
    }

    private fun entrarComo(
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

    private fun reservar(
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

    private fun idDe(resposta: ResultActionsDsl): Long =
        Regex("\"id\":(\\d+)")
            .find(resposta.andReturn().response.contentAsString)!!
            .groupValues[1]
            .toLong()

    private companion object {
        const val LAVRAS = 3138203L
        const val GUAPE = 3128105L
    }
}
