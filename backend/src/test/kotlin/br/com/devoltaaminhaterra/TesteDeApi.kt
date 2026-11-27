package br.com.devoltaaminhaterra

import jakarta.servlet.http.Cookie
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.MockHttpServletRequestDsl
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.post
import java.time.Instant

/**
 * Base dos testes de integração da API: Postgres real (Testcontainers), MockMvc com os filtros de
 * segurança e de sessão, relógio ajustável e banco limpo antes de cada teste.
 */
@SpringBootTest(properties = ["app.email.envio-habilitado=false", "app.email.modo=falso"])
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration::class, RelogioAjustavelConfiguration::class)
abstract class TesteDeApi {
    @Autowired
    protected lateinit var mockMvc: MockMvc

    @Autowired
    protected lateinit var relogio: RelogioAjustavel

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @BeforeEach
    fun limparBanco() {
        jdbcTemplate.execute(
            "truncate table spring_session_attributes, spring_session, emails_pendentes, verificacoes_universitarias, reservas, vagas_cativas, viagens, viagens_recorrentes, usuarios restart identity",
        )
        relogio.ajustar(Instant.parse("2026-10-01T12:00:00Z"))
    }

    protected fun cadastrar(
        nome: String = "Ana Souza",
        email: String = "ana@email.com",
        senha: String = "senha-segura",
    ): ResultActionsDsl =
        mockMvc.post("/api/usuarios") {
            comCsrf()
            contentType = MediaType.APPLICATION_JSON
            content = """{"nome":"$nome","email":"$email","senha":"$senha","aceitouTermos":true}"""
        }

    protected fun entrar(
        email: String = "ana@email.com",
        senha: String = "senha-segura",
    ): ResultActionsDsl =
        mockMvc.post("/api/sessoes") {
            comCsrf()
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"$email","senha":"$senha"}"""
        }

    /**
     * Manda o mesmo token no cookie `XSRF-TOKEN` e no cabeçalho `X-XSRF-TOKEN`, como o front faz.
     *
     * Não use o `csrf()` do Spring Security Test: ele troca o repositório de CSRF do contexto, que é
     * compartilhado entre as classes de teste, por um que guarda o token na sessão.
     */
    protected fun MockHttpServletRequestDsl.comCsrf() {
        cookie(Cookie("XSRF-TOKEN", TOKEN_CSRF_DE_TESTE))
        header("X-XSRF-TOKEN", TOKEN_CSRF_DE_TESTE)
    }

    /** Cookie da sessão aberta pela requisição, para mandar nas próximas como o navegador faria. */
    protected fun ResultActionsDsl.cookieDeSessao(): Cookie =
        requireNotNull(andReturn().response.getCookie("SESSION")) { "A resposta não abriu sessão" }

    private companion object {
        const val TOKEN_CSRF_DE_TESTE = "token-csrf-de-teste"
    }
}
