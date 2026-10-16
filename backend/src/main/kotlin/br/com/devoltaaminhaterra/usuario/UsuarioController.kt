package br.com.devoltaaminhaterra.usuario

import br.com.devoltaaminhaterra.sessao.SessaoHttp
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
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

    /** Perfil do usuário da sessão atual (RF02), com WhatsApp e Pix porque é o próprio dono (RN07). */
    @GetMapping("/eu")
    fun buscarUsuarioLogado(
        @AuthenticationPrincipal usuarioId: Long,
    ): PerfilResposta = usuarioService.buscarPerfil(usuarioId)

    /** Edição do perfil (RF02): campo ausente não muda; `null` ou texto vazio apaga. */
    @PatchMapping("/eu")
    fun atualizarPerfil(
        @AuthenticationPrincipal usuarioId: Long,
        @Valid @RequestBody entrada: AtualizarPerfilEntrada,
    ): PerfilResposta = usuarioService.atualizarPerfil(usuarioId, entrada)

    /** Exclui a conta de quem está logado e encerra a sessão. A senha confirma o pedido. */
    @DeleteMapping("/eu")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun excluirConta(
        @AuthenticationPrincipal usuarioId: Long,
        @Valid @RequestBody entrada: ExcluirContaEntrada,
        requisicao: HttpServletRequest,
    ) {
        usuarioService.excluirConta(usuarioId, entrada.senha!!)
        sessaoHttp.encerrar(requisicao)
    }
}
