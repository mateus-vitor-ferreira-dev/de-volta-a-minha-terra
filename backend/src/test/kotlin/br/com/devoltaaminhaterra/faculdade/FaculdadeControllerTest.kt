package br.com.devoltaaminhaterra.faculdade

import br.com.devoltaaminhaterra.TesteDeApi
import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.get

/** Roda contra as faculdades reais: a migration V007 carrega o e-MEC no banco de teste. */
class FaculdadeControllerTest : TesteDeApi() {
    private val lavras = "3138203"

    @Test
    fun `lista as faculdades de Lavras, a com mais cursos primeiro`() {
        mockMvc.get("/api/faculdades") { param("cidadeId", lavras) }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(4) }
            jsonPath("$[0].id") { value(592) }
            jsonPath("$[0].nome") { value("Universidade Federal de Lavras") }
            jsonPath("$[0].sigla") { value("UFLA") }
            jsonPath("$[1].sigla") { value("UNILAVRAS") }
        }
    }

    @Test
    fun `filtra por sigla ou por nome, sem diferenciar acento`() {
        mockMvc
            .get("/api/faculdades") {
                param("cidadeId", lavras)
                param("busca", "ufla")
            }.andExpect {
                jsonPath("$.length()") { value(1) }
                jsonPath("$[0].sigla") { value("UFLA") }
            }
        mockMvc
            .get("/api/faculdades") {
                param("cidadeId", lavras)
                param("busca", "centro universitario")
            }.andExpect {
                jsonPath("$[0].nome") { value("Centro Universitário de Lavras") }
            }
    }

    @Test
    fun `cidade sem faculdade devolve lista vazia`() {
        mockMvc.get("/api/faculdades") { param("cidadeId", "3149903") }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(0) }
        }
    }

    @Test
    fun `sem a cidade devolve 400`() {
        mockMvc.get("/api/faculdades").andExpect {
            status { isBadRequest() }
            jsonPath("$.codigo") { value("DADOS_INVALIDOS") }
        }
    }
}
