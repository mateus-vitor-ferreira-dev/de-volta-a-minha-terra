package br.com.devoltaaminhaterra

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import

@Import(TestcontainersConfiguration::class)
@SpringBootTest(properties = ["app.email.envio-habilitado=false", "app.email.modo=falso"])
class BackendApplicationTests {
    @Test
    fun contextLoads() {
    }
}
