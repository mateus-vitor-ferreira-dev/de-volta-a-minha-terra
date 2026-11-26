package br.com.devoltaaminhaterra.rota

import br.com.devoltaaminhaterra.reserva.TesteDeReserva
import jakarta.servlet.http.Cookie
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import java.time.Duration

/** O relógio dos testes começa em 2026-10-01T12:00:00Z, 9h no horário de Brasília. */
class MinhaRotaControllerTest : TesteDeReserva() {
    @Test
    fun `lista as proximas viagens com vaga nos dois sentidos da rota`() {
        val ana = entrarComo("ana@email.com")
        val paraCasa = anunciarViagem(motorista = ana, data = "2026-10-09", origem = LAVRAS, destino = GUAPE)
        val maisTarde = anunciarViagem(motorista = ana, data = "2026-10-16", origem = LAVRAS, destino = GUAPE)
        val deVolta = anunciarViagem(motorista = ana, data = "2026-10-11", origem = GUAPE, destino = LAVRAS)
        // Fora da rota, lotada e depois dos 30 dias: não entram
        anunciarViagem(motorista = ana, data = "2026-10-09", origem = LAVRAS, destino = PERDOES)
        val lotada = anunciarViagem(motorista = ana, data = "2026-10-10", vagasTotal = 1)
        reservar(entrarComo("carla@email.com"), lotada, vagas = 1)
        anunciarViagem(motorista = ana, data = "2026-11-20")
        val bruno = entrarComo("bruno@email.com")
        definirRota(bruno, natal = GUAPE, estudo = LAVRAS)

        mockMvc.get("/api/minha-rota/viagens") { cookie(bruno) }.andExpect {
            status { isOk() }
            jsonPath("$.cidadeNatal.nome") { value("Guapé") }
            jsonPath("$.cidadeEstudo.nome") { value("Lavras") }
            jsonPath("$.paraCasa.length()") { value(2) }
            jsonPath("$.paraCasa[0].id") { value(paraCasa.toInt()) }
            jsonPath("$.paraCasa[1].id") { value(maisTarde.toInt()) }
            jsonPath("$.paraCasa[0].pontoDeEncontro") { value("Portaria da UFLA") }
            jsonPath("$.deVolta.length()") { value(1) }
            jsonPath("$.deVolta[0].id") { value(deVolta.toInt()) }
            jsonPath("$.deVolta[0].origem.nome") { value("Guapé") }
            jsonPath("$.deVolta[0].pontoDeEncontro") { value("Portaria da UFLA") }
        }
    }

    @Test
    fun `as viagens da propria pessoa e as que ja partiram ficam de fora`() {
        val bruno = entrarComo("bruno@email.com")
        definirRota(bruno, natal = GUAPE, estudo = LAVRAS)
        anunciarViagem(motorista = bruno, data = "2026-10-09")
        val ana = entrarComo("ana@email.com")
        anunciarViagem(motorista = ana, data = "2026-10-02")
        relogio.avancar(Duration.ofDays(2))

        mockMvc.get("/api/minha-rota/viagens") { cookie(bruno) }.andExpect {
            jsonPath("$.paraCasa.length()") { value(0) }
            jsonPath("$.deVolta.length()") { value(0) }
        }
    }

    @Test
    fun `sem as duas cidades no perfil, a rota vem incompleta e sem viagens`() {
        val bruno = entrarComo("bruno@email.com")
        anunciarViagem(data = "2026-10-09")
        definirRota(bruno, natal = GUAPE, estudo = null)

        mockMvc.get("/api/minha-rota/viagens") { cookie(bruno) }.andExpect {
            status { isOk() }
            jsonPath("$.cidadeNatal.nome") { value("Guapé") }
            jsonPath("$.cidadeEstudo") { value(null) }
            jsonPath("$.paraCasa.length()") { value(0) }
        }
        mockMvc.get("/api/minha-rota/viagens").andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `cidade de estudo inexistente devolve 400`() {
        val bruno = entrarComo("bruno@email.com")

        definirRota(bruno, natal = GUAPE, estudo = 9_999_999).andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.cidadeEstudoId") { value("Cidade não encontrada. Escolha uma cidade da lista") }
        }
        mockMvc.get("/api/usuarios/eu") { cookie(bruno) }.andExpect { jsonPath("$.cidadeEstudo") { value(null) } }
    }

    @Test
    fun `mesma cidade natal e de estudo nao tem rota`() {
        val bruno = entrarComo("bruno@email.com")
        definirRota(bruno, natal = LAVRAS, estudo = LAVRAS).andExpect { status { isOk() } }

        mockMvc.get("/api/minha-rota/viagens") { cookie(bruno) }.andExpect {
            status { isOk() }
            jsonPath("$.paraCasa.length()") { value(0) }
            jsonPath("$.deVolta.length()") { value(0) }
        }
    }

    private fun definirRota(
        sessao: Cookie,
        natal: Long?,
        estudo: Long?,
    ): ResultActionsDsl =
        mockMvc.patch("/api/usuarios/eu") {
            comCsrf()
            cookie(sessao)
            contentType = MediaType.APPLICATION_JSON
            content = """{"cidadeNatalId": $natal, "cidadeEstudoId": $estudo}"""
        }
}
