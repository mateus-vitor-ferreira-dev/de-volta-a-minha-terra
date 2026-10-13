package br.com.devoltaaminhaterra.compartilhado.config

import br.com.devoltaaminhaterra.TesteDeApi
import org.hamcrest.Matchers.containsString
import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.head
import org.springframework.test.web.servlet.post

/** A SPA servida pelo próprio Spring (ADR 0005), com o `index.html` falso de `src/test/resources/static`. */
class SpaConfigTest : TesteDeApi() {
    @Test
    fun `raiz encaminha para o index`() {
        mockMvc.get("/").andExpect { forwardedUrl("index.html") }
    }

    @Test
    fun `index sempre revalida para pegar o deploy novo`() {
        mockMvc.get("/index.html").andExpect {
            status { isOk() }
            content { string(containsString("SPA de teste")) }
            header { string("Cache-Control", "no-cache") }
        }
    }

    @Test
    fun `rota do vue devolve o index para o roteador do front resolver`() {
        mockMvc.get("/cadastro").andExpect {
            status { isOk() }
            content { string(containsString("SPA de teste")) }
        }
    }

    @Test
    fun `arquivo com hash do vite fica em cache por um ano`() {
        mockMvc.get("/assets/app-1a2b3c.js").andExpect {
            status { isOk() }
            header { string("Cache-Control", containsString("max-age=31536000")) }
        }
    }

    @Test
    fun `head nas paginas e publico para previas de link`() {
        mockMvc.head("/cadastro").andExpect { status { isOk() } }
    }

    @Test
    fun `arquivo de assets inexistente devolve 404 e nao o index`() {
        mockMvc.get("/assets/nao-existe.js").andExpect { status { isNotFound() } }
    }

    @Test
    fun `rota inexistente da api nao cai no index`() {
        cadastrar()
        val sessao = entrar().cookieDeSessao()

        mockMvc.get("/api/rota-que-nao-existe") { cookie(sessao) }.andExpect {
            status { isNotFound() }
            content { string(org.hamcrest.Matchers.not(containsString("SPA de teste"))) }
        }
    }

    @Test
    fun `fora da api so leitura e permitida`() {
        mockMvc.post("/cadastro") { comCsrf() }.andExpect { status { is4xxClientError() } }
    }
}
