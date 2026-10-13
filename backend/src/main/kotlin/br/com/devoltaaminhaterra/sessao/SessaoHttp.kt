package br.com.devoltaaminhaterra.sessao

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.context.SecurityContextRepository
import org.springframework.stereotype.Component

/**
 * Abre e encerra a sessão de login. A sessão guarda só o id do usuário, que os controllers recebem
 * com `@AuthenticationPrincipal usuarioId: Long`.
 */
@Component
class SessaoHttp(
    private val repositorioDoContexto: SecurityContextRepository,
) {
    fun abrir(
        usuarioId: Long,
        requisicao: HttpServletRequest,
        resposta: HttpServletResponse,
    ) {
        // Troca o id de uma sessão que já existia antes do login (fixação de sessão)
        if (requisicao.getSession(false) != null) requisicao.changeSessionId()

        val autenticacao = UsernamePasswordAuthenticationToken.authenticated(usuarioId, null, emptyList())
        val contexto = SecurityContextHolder.getContextHolderStrategy().createEmptyContext()
        contexto.authentication = autenticacao
        SecurityContextHolder.getContextHolderStrategy().context = contexto
        repositorioDoContexto.saveContext(contexto, requisicao, resposta)
    }

    fun encerrar(requisicao: HttpServletRequest) {
        requisicao.getSession(false)?.invalidate()
        SecurityContextHolder.getContextHolderStrategy().clearContext()
    }
}
