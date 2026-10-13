package br.com.devoltaaminhaterra.sessao

import br.com.devoltaaminhaterra.usuario.UsuarioResposta
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/sessoes")
class SessaoController(
    private val sessaoService: SessaoService,
    private val sessaoHttp: SessaoHttp,
) {
    /** Login (RF01, RNF02). */
    @PostMapping
    fun criarSessao(
        @Valid @RequestBody entrada: CriarSessaoEntrada,
        requisicao: HttpServletRequest,
        resposta: HttpServletResponse,
    ): UsuarioResposta {
        val usuario = sessaoService.autenticar(entrada)
        sessaoHttp.abrir(usuario.id!!, requisicao, resposta)
        return UsuarioResposta.de(usuario)
    }

    /** Logout (RF01): apaga a sessão no banco, então o cookie antigo deixa de valer na hora. */
    @DeleteMapping("/atual")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun encerrarSessaoAtual(requisicao: HttpServletRequest) {
        sessaoHttp.encerrar(requisicao)
    }
}
