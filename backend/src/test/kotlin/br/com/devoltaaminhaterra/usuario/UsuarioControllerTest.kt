package br.com.devoltaaminhaterra.usuario

import br.com.devoltaaminhaterra.TesteDeApi
import jakarta.servlet.http.Cookie
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import java.time.Duration
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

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

    @Test
    fun `perfil de quem acabou de se cadastrar vem com os campos opcionais vazios`() {
        val sessao = cadastrar().cookieDeSessao()

        mockMvc.get("/api/usuarios/eu") { cookie(sessao) }.andExpect {
            status { isOk() }
            jsonPath("$.nome") { value("Ana Souza") }
            jsonPath("$.fotoUrl") { value(null) }
            jsonPath("$.whatsapp") { value(null) }
            jsonPath("$.curso") { value(null) }
            jsonPath("$.cidadeNatal") { value(null) }
            jsonPath("$.chavePix") { value(null) }
        }
    }

    @Test
    fun `edicao do perfil grava os campos e o GET devolve a cidade natal por extenso`() {
        val sessao = cadastrar().cookieDeSessao()
        relogio.avancar(Duration.ofHours(1))

        atualizarPerfil(
            sessao,
            """
            {"nome":"  Ana Lima ","fotoUrl":"https://exemplo.com/ana.jpg","whatsapp":"35999991234",
             "curso":"Engenharia Ambiental","cidadeNatalId":$PERDOES,"chavePix":"ana@email.com","tipoChavePix":"EMAIL"}
            """.trimIndent(),
        ).andExpect {
            status { isOk() }
            jsonPath("$.nome") { value("Ana Lima") }
            jsonPath("$.cidadeNatal.nome") { value("Perdões") }
        }

        mockMvc.get("/api/usuarios/eu") { cookie(sessao) }.andExpect {
            status { isOk() }
            jsonPath("$.nome") { value("Ana Lima") }
            jsonPath("$.email") { value("ana@email.com") }
            jsonPath("$.fotoUrl") { value("https://exemplo.com/ana.jpg") }
            jsonPath("$.whatsapp") { value("35999991234") }
            jsonPath("$.curso") { value("Engenharia Ambiental") }
            jsonPath("$.cidadeNatal.id") { value(PERDOES) }
            jsonPath("$.cidadeNatal.nome") { value("Perdões") }
            jsonPath("$.cidadeNatal.uf") { value("MG") }
            jsonPath("$.chavePix") { value("ana@email.com") }
        }
        assertEquals(relogio.instant(), usuarioRepository.findAll().single().atualizadoEm)
    }

    @Test
    fun `campo ausente nao muda e null ou texto vazio apagam o campo`() {
        val sessao = cadastrar().cookieDeSessao()
        atualizarPerfil(
            sessao,
            """{"whatsapp":"35999991234","curso":"Direito","cidadeNatalId":$PERDOES,"chavePix":"ana@email.com","tipoChavePix":"EMAIL"}""",
        )

        atualizarPerfil(sessao, """{"curso":"","cidadeNatalId":null}""").andExpect {
            status { isOk() }
            jsonPath("$.nome") { value("Ana Souza") }
            jsonPath("$.whatsapp") { value("35999991234") }
            jsonPath("$.chavePix") { value("ana@email.com") }
            jsonPath("$.curso") { value(null) }
            jsonPath("$.cidadeNatal") { value(null) }
        }
    }

    @Test
    fun `edicao com campos invalidos devolve 400 e nao grava nada`() {
        val sessao = cadastrar().cookieDeSessao()

        atualizarPerfil(
            sessao,
            """{"nome":"  ","whatsapp":"(35) 99999-1234","fotoUrl":"javascript:alert(1)","curso":"${"a".repeat(
                121,
            )}"}""",
        ).andExpect {
            status { isBadRequest() }
            jsonPath("$.codigo") { value("DADOS_INVALIDOS") }
            jsonPath("$.campos.nome") { value("Informe o nome") }
            jsonPath("$.campos.whatsapp") { value("Informe o WhatsApp com DDD, só números") }
            jsonPath("$.campos.fotoUrl") { exists() }
            jsonPath("$.campos.curso") { value("O curso pode ter no máximo 120 caracteres") }
        }
        atualizarPerfil(sessao, """{"nome":null,"whatsapp":"359999"}""").andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.nome") { value("Informe o nome") }
            jsonPath("$.campos.whatsapp") { exists() }
        }

        val usuario = usuarioRepository.findAll().single()
        assertEquals("Ana Souza", usuario.nome)
        assertNull(usuario.whatsapp)
    }

    @Test
    fun `edicao com cidade natal inexistente devolve 400`() {
        val sessao = cadastrar().cookieDeSessao()

        atualizarPerfil(sessao, """{"curso":"Direito","cidadeNatalId":9999999}""").andExpect {
            status { isBadRequest() }
            jsonPath("$.codigo") { value("CIDADE_NAO_ENCONTRADA") }
        }
        assertNull(usuarioRepository.findAll().single().curso)
    }

    @Test
    fun `edicao do perfil sem sessao devolve 401`() {
        mockMvc
            .patch("/api/usuarios/eu") {
                comCsrf()
                contentType = MediaType.APPLICATION_JSON
                content = """{"nome":"Ana"}"""
            }.andExpect {
                status { isUnauthorized() }
                jsonPath("$.codigo") { value("NAO_AUTENTICADO") }
            }
    }

    @Test
    fun `edicao do perfil sem token CSRF devolve 403`() {
        val sessao = cadastrar().cookieDeSessao()

        mockMvc
            .patch("/api/usuarios/eu") {
                cookie(sessao)
                contentType = MediaType.APPLICATION_JSON
                content = """{"nome":"Ana"}"""
            }.andExpect {
                status { isForbidden() }
                jsonPath("$.codigo") { value("CSRF_INVALIDO") }
            }
    }

    @Test
    fun `chave Pix e gravada no formato do tipo escolhido`() {
        val sessao = cadastrar().cookieDeSessao()

        atualizarPerfil(sessao, """{"chavePix":"529.982.247-25","tipoChavePix":"CPF"}""").andExpect {
            status { isOk() }
            jsonPath("$.chavePix") { value("52998224725") }
            jsonPath("$.tipoChavePix") { value("CPF") }
        }
        atualizarPerfil(sessao, """{"chavePix":"11.222.333/0001-81","tipoChavePix":"CNPJ"}""").andExpect {
            jsonPath("$.chavePix") { value("11222333000181") }
        }
        atualizarPerfil(sessao, """{"chavePix":"(35) 99999-1234","tipoChavePix":"TELEFONE"}""").andExpect {
            jsonPath("$.chavePix") { value("+5535999991234") }
        }
        atualizarPerfil(
            sessao,
            """{"chavePix":"123E4567-E89B-12D3-A456-426614174000","tipoChavePix":"ALEATORIA"}""",
        ).andExpect { jsonPath("$.chavePix") { value("123e4567-e89b-12d3-a456-426614174000") } }
        atualizarPerfil(sessao, """{"chavePix":""}""").andExpect {
            jsonPath("$.chavePix") { value(null) }
            jsonPath("$.tipoChavePix") { value(null) }
        }
    }

    @Test
    fun `chave Pix invalida para o tipo ou sem tipo devolve 400`() {
        val sessao = cadastrar().cookieDeSessao()

        atualizarPerfil(sessao, """{"chavePix":"111.111.111-11","tipoChavePix":"CPF"}""").andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.chavePix") { value("CPF inválido. Confira os 11 dígitos") }
        }
        atualizarPerfil(sessao, """{"chavePix":"(35) 3829-1122","tipoChavePix":"TELEFONE"}""").andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.chavePix") { exists() }
        }
        atualizarPerfil(sessao, """{"chavePix":"52998224725"}""").andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.tipoChavePix") { value("Escolha o tipo da chave Pix") }
        }
    }

    @Test
    fun `cidade natal e cidade de estudo podem ser a mesma`() {
        val sessao = cadastrar().cookieDeSessao()

        atualizarPerfil(sessao, """{"cidadeNatalId":$PERDOES,"cidadeEstudoId":$PERDOES}""").andExpect {
            status { isOk() }
            jsonPath("$.cidadeNatal.id") { value(PERDOES) }
            jsonPath("$.cidadeEstudo.id") { value(PERDOES) }
        }
    }

    @Test
    fun `edicao do perfil grava veiculo padrao com placa normalizada e recusa placa invalida`() {
        val sessao = cadastrar().cookieDeSessao()

        atualizarPerfil(
            sessao,
            """{"veiculoModelo":"  Fiat Argo 1.0 ","veiculoCor":" Prata ","veiculoPlaca":"abc-1d23"}""",
        ).andExpect {
            status { isOk() }
            jsonPath("$.veiculoModelo") { value("Fiat Argo 1.0") }
            jsonPath("$.veiculoCor") { value("Prata") }
            jsonPath("$.veiculoPlaca") { value("ABC1D23") }
        }

        mockMvc.get("/api/usuarios/eu") { cookie(sessao) }.andExpect {
            status { isOk() }
            jsonPath("$.veiculoModelo") { value("Fiat Argo 1.0") }
            jsonPath("$.veiculoCor") { value("Prata") }
            jsonPath("$.veiculoPlaca") { value("ABC1D23") }
        }

        atualizarPerfil(sessao, """{"veiculoPlaca":"12345"}""").andExpect {
            status { isBadRequest() }
            jsonPath("$.codigo") { value("DADOS_INVALIDOS") }
            jsonPath("$.campos.veiculoPlaca") { exists() }
        }

        atualizarPerfil(sessao, """{"veiculoPlaca":""}""").andExpect {
            status { isOk() }
            jsonPath("$.veiculoPlaca") { value(null) }
        }
    }

    private fun atualizarPerfil(
        sessao: Cookie,
        corpo: String,
    ) = mockMvc.patch("/api/usuarios/eu") {
        comCsrf()
        cookie(sessao)
        contentType = MediaType.APPLICATION_JSON
        content = corpo
    }

    private companion object {
        const val PERDOES = 3149903
    }
}
