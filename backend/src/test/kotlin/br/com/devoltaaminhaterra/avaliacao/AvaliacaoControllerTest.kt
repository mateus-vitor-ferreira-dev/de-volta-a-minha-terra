package br.com.devoltaaminhaterra.avaliacao

import br.com.devoltaaminhaterra.reserva.TesteDeReserva
import jakarta.servlet.http.Cookie
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.time.Duration

class AvaliacaoControllerTest : TesteDeReserva() {
    @Test
    fun `motorista e passageiro se avaliam apos a viagem, pendentes somem e media aparece na viagem`() {
        val ana = entrarComo("ana@email.com", nome = "Ana Souza")
        val bruno = entrarComo("bruno@email.com", nome = "Bruno Lima")
        val anaId = idUsuario("ana@email.com")
        val brunoId = idUsuario("bruno@email.com")

        val viagemId = anunciarViagem(motorista = ana, data = "2026-10-02")
        reservar(bruno, viagemId, vagas = 1).andExpect { status { isCreated() } }

        // Antes da viagem acontecer, não há pendências e o envio devolve 409
        mockMvc.get("/api/avaliacoes/pendentes") { cookie(bruno) }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(0) }
        }
        avaliar(bruno, viagemId, anaId, nota = 5, comentario = "Cedo demais").andExpect {
            status { isConflict() }
            jsonPath("$.codigo") { value("VIAGEM_AINDA_NAO_ACONTECEU") }
        }

        // Após a viagem acontecer, motorista e passageiro veem um ao outro nas pendências
        relogio.avancar(Duration.ofDays(3))

        mockMvc.get("/api/avaliacoes/pendentes") { cookie(bruno) }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(1) }
            jsonPath("$[0].avaliadoId") { value(anaId.toInt()) }
            jsonPath("$[0].papelAvaliado") { value("MOTORISTA") }
        }
        mockMvc.get("/api/avaliacoes/pendentes") { cookie(ana) }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(1) }
            jsonPath("$[0].avaliadoId") { value(brunoId.toInt()) }
            jsonPath("$[0].papelAvaliado") { value("PASSAGEIRO") }
        }

        avaliar(bruno, viagemId, anaId, nota = 5, comentario = "  Pontual e simpática!  ").andExpect {
            status { isCreated() }
            jsonPath("$.nota") { value(5) }
            jsonPath("$.comentario") { value("Pontual e simpática!") }
        }
        avaliar(ana, viagemId, brunoId, nota = 4, comentario = "Ótimo passageiro").andExpect {
            status { isCreated() }
            jsonPath("$.nota") { value(4) }
        }

        mockMvc.get("/api/avaliacoes/pendentes") { cookie(bruno) }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(0) }
        }
        mockMvc.get("/api/avaliacoes/pendentes") { cookie(ana) }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(0) }
        }

        mockMvc.get("/api/usuarios/eu/avaliacoes") { cookie(ana) }.andExpect {
            status { isOk() }
            jsonPath("$.media") { value(5.0) }
            jsonPath("$.total") { value(1) }
            jsonPath("$.avaliacoes[0].avaliadorNome") { value("Bruno Lima") }
            jsonPath("$.avaliacoes[0].comentario") { value("Pontual e simpática!") }
        }
        mockMvc.get("/api/viagens/$viagemId").andExpect {
            status { isOk() }
            jsonPath("$.motorista.mediaAvaliacoes") { value(5.0) }
            jsonPath("$.motorista.totalAvaliacoes") { value(1) }
        }
    }

    @Test
    fun `impede duplicidade, autoavaliacao, terceiro fora da viagem, nota invalida e viagem cancelada`() {
        val ana = entrarComo("ana@email.com", nome = "Ana Souza")
        val bruno = entrarComo("bruno@email.com", nome = "Bruno Lima")
        val carla = entrarComo("carla@email.com", nome = "Carla Dias")
        val anaId = idUsuario("ana@email.com")

        val viagemId = anunciarViagem(motorista = ana, data = "2026-10-02")
        reservar(bruno, viagemId, vagas = 1).andExpect { status { isCreated() } }
        val canceladaId = anunciarViagem(motorista = ana, data = "2026-10-03")
        reservar(bruno, canceladaId, vagas = 1).andExpect { status { isCreated() } }
        mockMvc
            .post("/api/viagens/$canceladaId/cancelamento") {
                comCsrf()
                cookie(ana)
            }.andExpect { status { isOk() } }

        relogio.avancar(Duration.ofDays(4))

        avaliar(ana, viagemId, anaId, nota = 5).andExpect {
            status { isBadRequest() }
            jsonPath("$.codigo") { value("AUTOAVALIACAO_NAO_PERMITIDA") }
        }
        avaliar(carla, viagemId, anaId, nota = 5).andExpect {
            status { isForbidden() }
            jsonPath("$.codigo") { value("AVALIACAO_NAO_PERMITIDA") }
        }
        avaliar(bruno, viagemId, anaId, nota = 6).andExpect {
            status { isBadRequest() }
            jsonPath("$.codigo") { value("DADOS_INVALIDOS") }
            jsonPath("$.campos.nota") { exists() }
        }
        avaliar(bruno, canceladaId, anaId, nota = 5).andExpect {
            status { isConflict() }
            jsonPath("$.codigo") { value("VIAGEM_CANCELADA") }
        }

        avaliar(bruno, viagemId, anaId, nota = 5).andExpect { status { isCreated() } }
        avaliar(bruno, viagemId, anaId, nota = 4).andExpect {
            status { isConflict() }
            jsonPath("$.codigo") { value("AVALIACAO_JA_REGISTRADA") }
        }
    }

    private fun idUsuario(email: String): Long =
        jdbcTemplate.queryForObject("select id from usuarios where email = ?", Long::class.java, email)!!

    private fun avaliar(
        sessao: Cookie,
        viagemId: Long,
        avaliadoId: Long,
        nota: Int,
        comentario: String? = null,
    ): ResultActionsDsl =
        mockMvc.post("/api/viagens/$viagemId/avaliacoes") {
            comCsrf()
            cookie(sessao)
            contentType = MediaType.APPLICATION_JSON
            content =
                """{"avaliadoId":$avaliadoId,"nota":$nota,"comentario":${comentario?.let { "\"$it\"" }}}"""
        }
}
