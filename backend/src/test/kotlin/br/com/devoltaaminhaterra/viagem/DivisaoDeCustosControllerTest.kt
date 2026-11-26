package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.TesteDeApi
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch

class DivisaoDeCustosControllerTest : TesteDeApi() {
    @Test
    fun `devolve o valor sugerido por passageiro e a conta aberta`() {
        val sessao = cadastrar().cookieDeSessao()

        mockMvc
            .get("/api/divisao-de-custos") {
                cookie(sessao)
                param("distanciaKm", "300")
                param("consumo", "12.5")
                param("precoCombustivelCentavos", "629")
                param("pedagiosCentavos", "2000")
                param("vagas", "3")
            }.andExpect {
                status { isOk() }
                jsonPath("$.litros") { value(24.0) }
                jsonPath("$.combustivelCentavos") { value(15096) }
                jsonPath("$.totalCentavos") { value(17096) }
                jsonPath("$.pessoas") { value(4) }
                jsonPath("$.valorPorPessoaCentavos") { value(4274) }
            }
    }

    @Test
    fun `sem pedagio conta como zero e valor fora da faixa devolve 400 com o campo`() {
        val sessao = cadastrar().cookieDeSessao()

        mockMvc
            .get("/api/divisao-de-custos") {
                cookie(sessao)
                param("distanciaKm", "10")
                param("consumo", "10")
                param("precoCombustivelCentavos", "600")
                param("vagas", "3")
            }.andExpect { jsonPath("$.valorPorPessoaCentavos") { value(150) } }

        mockMvc
            .get("/api/divisao-de-custos") {
                cookie(sessao)
                param("distanciaKm", "0")
                param("consumo", "80")
                param("precoCombustivelCentavos", "50")
                param("vagas", "9")
            }.andExpect {
                status { isBadRequest() }
                jsonPath("$.codigo") { value("DADOS_INVALIDOS") }
                jsonPath("$.campos.distanciaKm") { exists() }
                jsonPath("$.campos.consumo") { value("O consumo vai de 1 a 50 km/l") }
                jsonPath("$.campos.precoCombustivelCentavos") { exists() }
                jsonPath("$.campos.vagas") { exists() }
            }
    }

    @Test
    fun `sem sessao devolve 401`() {
        mockMvc.get("/api/divisao-de-custos").andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `o consumo do carro fica no perfil para preencher a calculadora`() {
        val sessao = cadastrar().cookieDeSessao()

        mockMvc
            .patch("/api/usuarios/eu") {
                comCsrf()
                cookie(sessao)
                contentType = MediaType.APPLICATION_JSON
                content = """{"consumoKmPorLitro": 12.5}"""
            }.andExpect {
                status { isOk() }
                jsonPath("$.consumoKmPorLitro") { value(12.5) }
            }
        mockMvc.get("/api/usuarios/eu") { cookie(sessao) }.andExpect { jsonPath("$.consumoKmPorLitro") { value(12.5) } }

        mockMvc
            .patch("/api/usuarios/eu") {
                comCsrf()
                cookie(sessao)
                contentType = MediaType.APPLICATION_JSON
                content = """{"consumoKmPorLitro": 12.55}"""
            }.andExpect {
                status { isBadRequest() }
                jsonPath("$.campos.consumoKmPorLitro") { value("Use no máximo uma casa decimal, como 12,5") }
            }
        mockMvc
            .patch("/api/usuarios/eu") {
                comCsrf()
                cookie(sessao)
                contentType = MediaType.APPLICATION_JSON
                content = """{"consumoKmPorLitro": null}"""
            }.andExpect { jsonPath("$.consumoKmPorLitro") { value(null) } }
    }
}
