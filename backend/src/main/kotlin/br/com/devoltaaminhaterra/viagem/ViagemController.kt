package br.com.devoltaaminhaterra.viagem

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/viagens")
class ViagemController(
    private val viagemService: ViagemService,
) {
    /** Anuncia uma viagem única do usuário logado, que é o motorista (RF03, RN02, RN04). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun anunciar(
        @AuthenticationPrincipal usuarioId: Long,
        @Valid @RequestBody entrada: AnunciarViagemEntrada,
    ): ViagemResposta = viagemService.anunciar(usuarioId, entrada)

    /** Viagens futuras anunciadas pelo usuário logado ("Minhas viagens"). */
    @GetMapping("/minhas")
    fun listarMinhasViagens(
        @AuthenticationPrincipal usuarioId: Long,
    ): List<ViagemResposta> = viagemService.listarMinhasViagens(usuarioId)

    /** Detalhes da viagem (RF06), também abertos pelo link compartilhado (RF18). Público, sem contatos (RN07). */
    @GetMapping("/{id}")
    fun buscarPorId(
        @PathVariable id: Long,
    ): ViagemResposta = viagemService.buscarPorId(id)
}
