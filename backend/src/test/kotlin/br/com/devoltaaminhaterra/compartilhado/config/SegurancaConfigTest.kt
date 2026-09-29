package br.com.devoltaaminhaterra.compartilhado.config

import br.com.devoltaaminhaterra.TestcontainersConfiguration
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration::class)
class SegurancaConfigTest(
    @Autowired private val mockMvc: MockMvc,
) {
    @Test
    fun `health check e publico`() {
        mockMvc.get("/actuator/health").andExpect { status { isOk() } }
    }

    @Test
    fun `rota protegida sem sessao devolve 401 sem redirecionar`() {
        mockMvc.get("/api/viagens").andExpect {
            status { isUnauthorized() }
            header { doesNotExist("Location") }
        }
    }
}
