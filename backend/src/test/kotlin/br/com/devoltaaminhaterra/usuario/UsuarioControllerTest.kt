package br.com.devoltaaminhaterra.usuario

import br.com.devoltaaminhaterra.TesteDeApi
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class UsuarioControllerTest : TesteDeApi() {
    @Autowired
    private lateinit var usuarioRepository: UsuarioRepository

    @Test
    fun `cadastro cria a conta e ja deixa o usuario logado`() {
        val cadastro =
            cadastrar(nome = "Ana Souza", email = "Ana@Email.com").andExpect {
                status { isCreated() }
                jsonPath("$.id") { isNumber() }
                jsonPath("$.nome") { value("Ana Souza") }
                jsonPath("$.email") { value("ana@email.com") }
                jsonPath("$.senha") { doesNotExist() }
            }

        mockMvc.get("/api/usuarios/eu") { cookie(cadastro.cookieDeSessao()) }.andExpect {
            status { isOk() }
            jsonPath("$.email") { value("ana@email.com") }
        }
    }

    @Test
    fun `cadastro guarda a senha com hash bcrypt e o aceite dos termos`() {
        cadastrar(senha = "senha-segura")

        val usuario = usuarioRepository.findAll().single()
        assertNotEquals("senha-segura", usuario.senhaHash)
        assertEquals(true, usuario.senhaHash.startsWith("\$2a\$12\$"))
        assertEquals(relogio.instant(), usuario.termosAceitosEm)
    }

    @Test
    fun `cadastro com e-mail ja usado devolve 409, sem diferenciar maiusculas`() {
        cadastrar(email = "ana@email.com")

        cadastrar(email = "ANA@email.com").andExpect {
            status { isConflict() }
            jsonPath("$.codigo") { value("EMAIL_JA_CADASTRADO") }
        }
    }

    @Test
    fun `cadastro com campos invalidos devolve 400 com a mensagem de cada campo`() {
        mockMvc
            .post("/api/usuarios") {
                comCsrf()
                contentType = MediaType.APPLICATION_JSON
                content = """{"nome":"","email":"nao-e-email","senha":"curta","aceitouTermos":false}"""
            }.andExpect {
                status { isBadRequest() }
                jsonPath("$.codigo") { value("DADOS_INVALIDOS") }
                jsonPath("$.campos.nome") { value("Informe o nome") }
                jsonPath("$.campos.email") { value("E-mail inválido") }
                jsonPath("$.campos.senha") { value("A senha precisa ter de 8 a 72 caracteres") }
                jsonPath("$.campos.aceitouTermos") { exists() }
            }
        assertEquals(0, usuarioRepository.count())
    }

    @Test
    fun `cadastro com corpo que nao e JSON devolve 400`() {
        mockMvc
            .post("/api/usuarios") {
                comCsrf()
                contentType = MediaType.APPLICATION_JSON
                content = "{nome:"
            }.andExpect {
                status { isBadRequest() }
                jsonPath("$.codigo") { value("CORPO_INVALIDO") }
            }
    }

    @Test
    fun `cadastro sem token CSRF devolve 403`() {
        mockMvc
            .post("/api/usuarios") {
                contentType = MediaType.APPLICATION_JSON
                content = """{"nome":"Ana","email":"ana@email.com","senha":"senha-segura","aceitouTermos":true}"""
            }.andExpect {
                status { isForbidden() }
                jsonPath("$.codigo") { value("CSRF_INVALIDO") }
            }
        assertEquals(0, usuarioRepository.count())
    }

    @Test
    fun `usuario logado sem sessao devolve 401`() {
        mockMvc.get("/api/usuarios/eu").andExpect {
            status { isUnauthorized() }
            jsonPath("$.codigo") { value("NAO_AUTENTICADO") }
        }
    }
}
