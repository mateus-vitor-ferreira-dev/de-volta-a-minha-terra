package br.com.devoltaaminhaterra.compartilhado.config

import org.springframework.security.web.csrf.CsrfToken
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

/**
 * Entrega o token CSRF: grava o cookie `XSRF-TOKEN` e devolve o mesmo valor no corpo.
 *
 * O front chama esta rota ao abrir; Insomnia e Postman usam o `token` do corpo no cabeçalho.
 */
@RestController
@RequestMapping("/api/csrf")
class CsrfController {
    @GetMapping
    fun obterTokenCsrf(tokenCsrf: CsrfToken): CsrfResposta = CsrfResposta(tokenCsrf.headerName, tokenCsrf.token)
}
