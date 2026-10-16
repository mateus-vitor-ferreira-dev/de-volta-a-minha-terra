package br.com.devoltaaminhaterra.reserva

import br.com.devoltaaminhaterra.viagem.ViagemResposta
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class CancelamentoController(
    private val cancelamentoService: CancelamentoService,
) {
    /** O passageiro desiste da reserva. Devolve a reserva já cancelada, sem os contatos. */
    @PostMapping("/api/reservas/{id}/cancelamento")
    fun cancelarReserva(
        @PathVariable id: Long,
        @AuthenticationPrincipal usuarioId: Long,
    ): ReservaResposta = cancelamentoService.cancelarReserva(id, usuarioId)

    /** O motorista tira um passageiro da própria viagem. */
    @DeleteMapping("/api/viagens/{viagemId}/reservas/{reservaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun removerPassageiro(
        @PathVariable viagemId: Long,
        @PathVariable reservaId: Long,
        @AuthenticationPrincipal usuarioId: Long,
    ) = cancelamentoService.removerPassageiro(viagemId, reservaId, usuarioId)

    /** O motorista cancela a viagem inteira, com as reservas dela. */
    @PostMapping("/api/viagens/{viagemId}/cancelamento")
    fun cancelarViagem(
        @PathVariable viagemId: Long,
        @AuthenticationPrincipal usuarioId: Long,
    ): ViagemResposta = cancelamentoService.cancelarViagem(viagemId, usuarioId)
}
