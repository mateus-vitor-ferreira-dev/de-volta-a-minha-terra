package br.com.devoltaaminhaterra.compartilhado.config

import br.com.devoltaaminhaterra.TesteDeApi
import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.get

class SegurancaConfigTest : TesteDeApi() {
    @Test
    fun `health check e publico`() {
        mockMvc.get("/actuator/health").andExpect { status { isOk() } }
    }

    @Test
    fun `rota protegida sem sessao devolve 401 sem redirecionar`() {
        mockMvc.get("/api/viagens/minhas").andExpect {
            status { isUnauthorized() }
            header { doesNotExist("Location") }
            jsonPath("$.codigo") { value("NAO_AUTENTICADO") }
        }
    }
}
