package br.com.devoltaaminhaterra.sessao

import br.com.devoltaaminhaterra.TesteDeApi
import org.hamcrest.Matchers.allOf
import org.hamcrest.Matchers.containsString
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import java.time.Duration

class SessaoControllerTest : TesteDeApi() {
    @BeforeEach
    fun criarConta() {
        cadastrar(email = "ana@email.com", senha = "senha-segura")
    }

    @Test
    fun `login com e-mail e senha corretos abre a sessao`() {
        val login =
            entrar(email = "ANA@email.com", senha = "senha-segura").andExpect {
                status { isOk() }
                jsonPath("$.email") { value("ana@email.com") }
                header { string("Set-Cookie", allOf(containsString("HttpOnly"), containsString("SameSite=Lax"))) }
            }

        mockMvc.get("/api/usuarios/eu") { cookie(login.cookieDeSessao()) }.andExpect { status { isOk() } }
    }

    @Test
    fun `senha errada e e-mail inexistente recebem a mesma resposta`() {
        entrar(senha = "senha-errada").andExpect {
            status { isUnauthorized() }
            jsonPath("$.codigo") { value("CREDENCIAIS_INVALIDAS") }
            jsonPath("$.mensagem") { value("E-mail ou senha incorretos") }
        }
        entrar(email = "ninguem@email.com").andExpect {
            status { isUnauthorized() }
            jsonPath("$.codigo") { value("CREDENCIAIS_INVALIDAS") }
            jsonPath("$.mensagem") { value("E-mail ou senha incorretos") }
        }
    }

    @Test
    fun `a quinta senha errada bloqueia a conta, mesmo para a senha certa`() {
        repeat(4) { entrar(senha = "senha-errada").andExpect { status { isUnauthorized() } } }

        entrar(senha = "senha-errada").andExpect {
            status { isLocked() }
            jsonPath("$.codigo") { value("CONTA_BLOQUEADA") }
            jsonPath("$.mensagem") { value("Muitas tentativas de login. Tente novamente em 15 min") }
        }
        entrar(senha = "senha-segura").andExpect {
            status { isLocked() }
            jsonPath("$.codigo") { value("CONTA_BLOQUEADA") }
        }
    }

    @Test
    fun `o bloqueio termina depois de 15 minutos`() {
        repeat(5) { entrar(senha = "senha-errada") }

        relogio.avancar(Duration.ofMinutes(14))
        entrar().andExpect { status { isLocked() } }

        relogio.avancar(Duration.ofMinutes(1))
        entrar().andExpect { status { isOk() } }
    }

    @Test
    fun `login certo zera a contagem de senhas erradas`() {
        repeat(4) { entrar(senha = "senha-errada") }
        entrar().andExpect { status { isOk() } }

        repeat(4) { entrar(senha = "senha-errada").andExpect { status { isUnauthorized() } } }
    }

    @Test
    fun `logout apaga a sessao e o cookie antigo deixa de valer`() {
        val sessao = entrar().cookieDeSessao()

        mockMvc
            .delete("/api/sessoes/atual") {
                comCsrf()
                cookie(sessao)
            }.andExpect { status { isNoContent() } }

        mockMvc.get("/api/usuarios/eu") { cookie(sessao) }.andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `logout sem sessao devolve 401`() {
        mockMvc.delete("/api/sessoes/atual") { comCsrf() }.andExpect { status { isUnauthorized() } }
    }
}
