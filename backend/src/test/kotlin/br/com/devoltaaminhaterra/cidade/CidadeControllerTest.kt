package br.com.devoltaaminhaterra.cidade

import br.com.devoltaaminhaterra.TesteDeApi
import org.hamcrest.Matchers.nullValue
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

    @Test
    fun `todos os municipios tem coordenada`() {
        val semCoordenada =
            jdbcClient.sql("select count(*) from cidades where latitude is null").query(Long::class.java).single()
        assertEquals(0, semCoordenada)
    }

    @Test
    fun `estima a distancia entre Lavras e Belo Horizonte para quem esta logado`() {
        cadastrar()
        val sessao = entrar().cookieDeSessao()

        mockMvc
            .get("/api/cidades/distancia") {
                cookie(sessao)
                param("origem", "3138203")
                param("destino", "3106200")
            }.andExpect {
                status { isOk() }
                jsonPath("$.km") { value(242) }
                jsonPath("$.estimada") { value(true) }
            }
    }

    @Test
    fun `sem coordenada, a distancia vem nula para o motorista digitar`() {
        cadastrar()
        val sessao = entrar().cookieDeSessao()
        jdbcClient.sql("update cidades set latitude = null, longitude = null where id = 3128105").update()

        try {
            mockMvc
                .get("/api/cidades/distancia") {
                    cookie(sessao)
                    param("origem", "3138203")
                    param("destino", "3128105")
                }.andExpect {
                    status { isOk() }
                    jsonPath("$.km") { value(nullValue()) }
                }
        } finally {
            jdbcClient.sql("update cidades set latitude = -20.7631, longitude = -45.9152 where id = 3128105").update()
        }
    }

    @Test
    fun `cidade que nao existe responde 404`() {
        cadastrar()
        val sessao = entrar().cookieDeSessao()

        mockMvc
            .get("/api/cidades/distancia") {
                cookie(sessao)
                param("origem", "3138203")
                param("destino", "9999999")
            }.andExpect {
                status { isNotFound() }
                jsonPath("$.codigo") { value("CIDADE_NAO_ENCONTRADA") }
            }
    }

    @Test
    fun `distancia pede sessao`() {
        mockMvc
            .get("/api/cidades/distancia") {
                param("origem", "3138203")
                param("destino", "3106200")
            }.andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `sem o destino responde 400`() {
        cadastrar()
        val sessao = entrar().cookieDeSessao()

        mockMvc
            .get("/api/cidades/distancia") {
                cookie(sessao)
                param("origem", "3138203")
            }.andExpect {
                status { isBadRequest() }
                jsonPath("$.codigo") { value("DADOS_INVALIDOS") }
            }
    }
}
