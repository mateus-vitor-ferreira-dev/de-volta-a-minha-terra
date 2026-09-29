package br.com.devoltaaminhaterra.cidade

import br.com.devoltaaminhaterra.TesteDeApi
import org.hamcrest.Matchers.startsWith
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.test.web.servlet.get
import kotlin.test.assertEquals

/** Roda contra os 5.571 municípios reais: a migration V004 carrega todos no banco de teste. */
class CidadeControllerTest : TesteDeApi() {
    @Autowired
    private lateinit var jdbcClient: JdbcClient

    @Test
    fun `todos os municipios do IBGE estao carregados`() {
        val total = jdbcClient.sql("select count(*) from cidades").query(Long::class.java).single()
        assertEquals(5571, total)
    }

    @Test
    fun `busca publica, sem sessao, devolve Lavras primeiro`() {
        mockMvc.get("/api/cidades") { param("busca", "lav") }.andExpect {
            status { isOk() }
            jsonPath("$[0].id") { value(3138203) }
            jsonPath("$[0].nome") { value("Lavras") }
            jsonPath("$[0].uf") { value("MG") }
        }
    }

    @Test
    fun `ignora acento, maiuscula e espacos em volta`() {
        mockMvc.get("/api/cidades") { param("busca", "  PERDOES ") }.andExpect {
            status { isOk() }
            jsonPath("$[0].nome") { value("Perdões") }
        }
        mockMvc.get("/api/cidades") { param("busca", "sao joao del") }.andExpect {
            jsonPath("$[0].nome") { value("São João del Rei") }
        }
    }

    @Test
    fun `ignora hifen e apostrofo`() {
        mockMvc.get("/api/cidades") { param("busca", "alta floresta doeste") }.andExpect {
            jsonPath("$[0].nome") { value("Alta Floresta D'Oeste") }
        }
    }

    @Test
    fun `quem comeca com o trecho vem antes de quem so tem uma palavra com ele`() {
        mockMvc.get("/api/cidades") { param("busca", "campo bel") }.andExpect {
            jsonPath("$[0].nome") { value("Campo Belo") }
        }
        mockMvc.get("/api/cidades") { param("busca", "belo") }.andExpect {
            jsonPath("$[0].nome") { value(startsWith("Belo")) }
        }
    }

    @Test
    fun `devolve no maximo 10 cidades`() {
        mockMvc.get("/api/cidades") { param("busca", "sa") }.andExpect {
            jsonPath("$.length()") { value(10) }
        }
    }

    @Test
    fun `curinga do SQL no trecho e tratado como texto comum`() {
        mockMvc.get("/api/cidades") { param("busca", "%%") }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(0) }
        }
    }

    @Test
    fun `trecho com menos de 2 letras devolve 400`() {
        mockMvc.get("/api/cidades") { param("busca", " a ") }.andExpect {
            status { isBadRequest() }
            jsonPath("$.codigo") { value("DADOS_INVALIDOS") }
        }
        mockMvc.get("/api/cidades").andExpect { status { isBadRequest() } }
    }
}
