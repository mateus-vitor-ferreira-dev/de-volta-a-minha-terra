package br.com.devoltaaminhaterra.usuario

import br.com.devoltaaminhaterra.sessao.SessaoHttp
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/usuarios")
class UsuarioController(
    private val usuarioService: UsuarioService,
    private val sessaoHttp: SessaoHttp,
) {
    /** Cadastro (RF01, RNF01): cria a conta e já deixa o usuário logado. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun cadastrar(
        @Valid @RequestBody entrada: CadastrarUsuarioEntrada,
        requisicao: HttpServletRequest,
        resposta: HttpServletResponse,
    ): UsuarioResposta {
        val usuario = usuarioService.cadastrar(entrada)
        sessaoHttp.abrir(usuario.id!!, requisicao, resposta)
        return UsuarioResposta.de(usuario)
    }

    /** Usuário da sessão atual. O perfil completo (WhatsApp, Pix, rota) chega com o RF02. */
    @GetMapping("/eu")
    fun buscarUsuarioLogado(
        @AuthenticationPrincipal usuarioId: Long,
    ): UsuarioResposta = UsuarioResposta.de(usuarioService.buscarAtivoPorId(usuarioId))
}
