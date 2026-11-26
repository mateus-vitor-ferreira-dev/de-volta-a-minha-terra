package br.com.devoltaaminhaterra.verificacao

import br.com.devoltaaminhaterra.TesteDeApi
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.security.MessageDigest
import java.sql.Timestamp
import kotlin.test.assertEquals

class VerificacaoUniversitariaControllerTest : TesteDeApi() {
    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Test
    fun `recusa e-mail pessoal e nao cria verificacao nem email`() {
        val sessao = cadastrar(email = "aluna@email.com").cookieDeSessao()

        mockMvc
            .post("/api/verificacoes-universitarias") {
                comCsrf()
                cookie(sessao)
                contentType = MediaType.APPLICATION_JSON
                content = solicitacao("aluna@bol.com.br", OUTRA_FACULDADE)
            }.andExpect {
                status { isUnprocessableContent() }
                jsonPath("$.codigo") { value("DOMINIO_INSTITUCIONAL_NAO_ACEITO") }
            }

        val totalVerificacoes =
            jdbcTemplate.queryForObject("select count(*) from verificacoes_universitarias", Int::class.java)
        val totalEmails = jdbcTemplate.queryForObject("select count(*) from emails_pendentes", Int::class.java)
        assertEquals(0, totalVerificacoes)
        assertEquals(0, totalEmails)
    }

    @Test
    fun `solicita confirmacao por email e confirma o selo uma unica vez`() {
        val sessao = cadastrar(email = "aluna@email.com").cookieDeSessao()
        val faculdadeId = faculdadeUflaId()

        mockMvc
            .post("/api/verificacoes-universitarias") {
                comCsrf()
                cookie(sessao)
                contentType = MediaType.APPLICATION_JSON
                content = solicitacao("aluna@ufla.br", faculdadeId)
            }.andExpect {
                status { isAccepted() }
                jsonPath("$.mensagem") { exists() }
            }

        val corpoDoEmail =
            jdbcTemplate.queryForObject(
                "select corpo_html from emails_pendentes where destinatario = ?",
                String::class.java,
                "aluna@ufla.br",
            )!!
        val token =
            Regex("/verificacao-universitaria/confirmar\\?token=([A-Za-z0-9_-]+)")
                .find(corpoDoEmail)!!
                .groupValues[1]
        val hashPersistido =
            jdbcTemplate
                .queryForObject(
                    "select token_hash from verificacoes_universitarias where email_institucional = ?",
                    String::class.java,
                    "aluna@ufla.br",
                )!!
                .trim()
        assertEquals(hashToken(token), hashPersistido)
        assertEquals(false, corpoDoEmail.contains(hashPersistido))

        mockMvc
            .post("/api/verificacoes-universitarias/confirmacao") {
                comCsrf()
                contentType = MediaType.APPLICATION_JSON
                content = """{"token":"$token"}"""
            }.andExpect {
                status { isOk() }
                jsonPath("$.faculdadeId") { value(faculdadeId) }
                jsonPath("$.faculdadeNome") { exists() }
                jsonPath("$.curso") { value("Agronomia") }
            }
        mockMvc
            .post("/api/verificacoes-universitarias/confirmacao") {
                comCsrf()
                contentType = MediaType.APPLICATION_JSON
                content = """{"token":"$token"}"""
            }.andExpect {
                status { isBadRequest() }
                jsonPath("$.codigo") { value("TOKEN_DE_VERIFICACAO_INVALIDO") }
            }

        mockMvc.get("/api/usuarios/eu") { cookie(sessao) }.andExpect {
            status { isOk() }
            jsonPath("$.verificacaoUniversitaria.faculdadeId") { value(faculdadeId) }
            jsonPath("$.verificacaoUniversitaria.faculdadeSigla") { exists() }
        }

        assertEquals(
            "VERIFICADO",
            jdbcTemplate.queryForObject(
                "select status from verificacoes_universitarias where email_institucional = ?",
                String::class.java,
                "aluna@ufla.br",
            ),
        )
    }

    @Test
    fun `token expirado e marcado e nao confirma o perfil`() {
        cadastrar(email = "aluna@email.com")
        val usuarioId =
            jdbcTemplate.queryForObject(
                "select id from usuarios where email = ?",
                Long::class.java,
                "aluna@email.com",
            )!!
        val faculdadeId = faculdadeUflaId()
        val token = "token-expirado-de-teste"
        jdbcTemplate.update(
            """
            insert into verificacoes_universitarias
                (usuario_id, email_institucional, dominio, faculdade_id, curso, token_hash,
                 status, token_expira_em, criado_em, atualizado_em)
            values (?, ?, 'ufla.br', ?, 'Agronomia', ?, 'PENDENTE', ?, ?, ?)
            """.trimIndent(),
            usuarioId,
            "aluna@ufla.br",
            faculdadeId,
            hashToken(token),
            Timestamp.from(relogio.instant().minusSeconds(1)),
            Timestamp.from(relogio.instant().minusSeconds(3600)),
            Timestamp.from(relogio.instant().minusSeconds(3600)),
        )

        mockMvc
            .post("/api/verificacoes-universitarias/confirmacao") {
                comCsrf()
                contentType = MediaType.APPLICATION_JSON
                content = """{"token":"$token"}"""
            }.andExpect {
                status { isGone() }
                jsonPath("$.codigo") { value("TOKEN_DE_VERIFICACAO_EXPIRADO") }
            }

        assertEquals(
            "EXPIRADO",
            jdbcTemplate.queryForObject(
                "select status from verificacoes_universitarias where usuario_id = ?",
                String::class.java,
                usuarioId,
            ),
        )
    }

    @Test
    fun `aceita subdominio da faculdade cadastrada`() {
        val sessao = cadastrar(email = "aluna@email.com").cookieDeSessao()

        mockMvc
            .post("/api/verificacoes-universitarias") {
                comCsrf()
                cookie(sessao)
                contentType = MediaType.APPLICATION_JSON
                content = solicitacao("aluna@estudante.ufla.br")
            }.andExpect { status { isAccepted() } }
    }

    @Test
    fun `recusa dominio de outra instituicao para faculdade com dominio cadastrado`() {
        val sessao = cadastrar(email = "aluna@email.com").cookieDeSessao()

        mockMvc
            .post("/api/verificacoes-universitarias") {
                comCsrf()
                cookie(sessao)
                contentType = MediaType.APPLICATION_JSON
                content = solicitacao("aluna@outra.edu.br")
            }.andExpect {
                status { isBadRequest() }
                jsonPath("$.codigo") { value("FACULDADE_NAO_CORRESPONDE_AO_DOMINIO") }
            }
    }

    @Test
    fun `faculdade sem dominio cadastrado aceita e-mail br e liga o dominio na confirmacao`() {
        val sessao = cadastrar(email = "aluna@email.com").cookieDeSessao()

        mockMvc
            .post("/api/verificacoes-universitarias") {
                comCsrf()
                cookie(sessao)
                contentType = MediaType.APPLICATION_JSON
                content = solicitacao("aluna@ufmt.br", OUTRA_FACULDADE)
            }.andExpect { status { isAccepted() } }

        val corpo = jdbcTemplate.queryForObject("select corpo_texto from emails_pendentes", String::class.java)!!
        val token = Regex("token=([A-Za-z0-9_-]+)").find(corpo)!!.groupValues[1]
        mockMvc
            .post("/api/verificacoes-universitarias/confirmacao") {
                comCsrf()
                contentType = MediaType.APPLICATION_JSON
                content = """{"token":"$token"}"""
            }.andExpect {
                status { isOk() }
                jsonPath("$.faculdadeId") { value(OUTRA_FACULDADE) }
            }

        assertEquals(
            OUTRA_FACULDADE,
            jdbcTemplate.queryForObject(
                "select faculdade_id from dominios_institucionais where dominio = 'ufmt.br'",
                Long::class.java,
            ),
        )
    }

    @Test
    fun `busca entre todas as faculdades pelo nome ou sigla`() {
        mockMvc
            .get("/api/verificacoes-universitarias/faculdades?busca=ufmt")
            .andExpect {
                status { isOk() }
                jsonPath("$[0].id") { value(OUTRA_FACULDADE) }
            }
    }

    @Test
    fun `lista publicamente faculdades com dominios habilitados`() {
        val resposta =
            mockMvc
                .get("/api/verificacoes-universitarias/faculdades")
                .andExpect { status { isOk() } }
                .andReturn()
                .response.contentAsString

        assertEquals(true, Regex("\"id\"\\s*:\\s*${faculdadeUflaId()}").containsMatchIn(resposta))
    }

    private companion object {
        /** Universidade Federal de Mato Grosso, sem domínio cadastrado. */
        const val OUTRA_FACULDADE = 1L
    }

    private fun faculdadeUflaId(): Long =
        jdbcTemplate.queryForObject(
            "select faculdade_id from dominios_institucionais where dominio = 'ufla.br'",
            Long::class.java,
        )!!

    private fun solicitacao(
        email: String,
        faculdadeId: Long = faculdadeUflaId(),
    ) = """{"emailInstitucional":"$email","faculdadeId":$faculdadeId,"curso":"Agronomia"}"""

    private fun hashToken(token: String): String =
        MessageDigest
            .getInstance("SHA-256")
            .digest(token.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
