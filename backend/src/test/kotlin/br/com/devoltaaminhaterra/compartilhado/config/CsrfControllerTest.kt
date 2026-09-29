package br.com.devoltaaminhaterra.compartilhado.config

import br.com.devoltaaminhaterra.TesteDeApi
import com.jayway.jsonpath.JsonPath
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import kotlin.test.assertEquals

/** O caminho que o front, o Insomnia e o Postman fazem, sem o atalho `csrf()` do Spring Security Test. */
class CsrfControllerTest : TesteDeApi() {
    @Test
    fun `token do corpo e do cookie funciona no cabecalho X-XSRF-TOKEN`() {
        val resposta =
            mockMvc
                .get("/api/csrf")
                .andExpect {
                    status { isOk() }
                    jsonPath("$.nomeDoCabecalho") { value("X-XSRF-TOKEN") }
                    cookie { httpOnly("XSRF-TOKEN", false) }
                }.andReturn()
                .response
        val cookieCsrf = resposta.getCookie("XSRF-TOKEN")!!
        val token = JsonPath.read<String>(resposta.contentAsString, "$.token")
        assertEquals(cookieCsrf.value, token)

        mockMvc
            .post("/api/usuarios") {
                cookie(cookieCsrf)
                header("X-XSRF-TOKEN", token)
                contentType = MediaType.APPLICATION_JSON
                content = """{"nome":"Ana","email":"ana@email.com","senha":"senha-segura","aceitouTermos":true}"""
            }.andExpect { status { isCreated() } }
    }

    @Test
    fun `token no cabecalho diferente do cookie devolve 403`() {
        val cookieCsrf =
            mockMvc
                .get("/api/csrf")
                .andReturn()
                .response
                .getCookie("XSRF-TOKEN")!!

        mockMvc
            .post("/api/sessoes") {
                cookie(cookieCsrf)
                header("X-XSRF-TOKEN", "outro-valor")
                contentType = MediaType.APPLICATION_JSON
                content = """{"email":"ana@email.com","senha":"senha-segura"}"""
            }.andExpect {
                status { isForbidden() }
                jsonPath("$.codigo") { value("CSRF_INVALIDO") }
            }
    }
}
