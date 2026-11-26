package br.com.devoltaaminhaterra.rota

import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class MinhaRotaController(
    private val minhaRotaService: MinhaRotaService,
) {
    /** As próximas viagens com vaga na rota de quem está logado, nos dois sentidos. */
    @GetMapping("/api/minha-rota/viagens")
    fun buscar(
        @AuthenticationPrincipal usuarioId: Long,
    ): MinhaRota = minhaRotaService.buscar(usuarioId)
}
