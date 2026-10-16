package br.com.devoltaaminhaterra.reserva

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class ReservaController(
    private val reservaService: ReservaService,
) {
    /** Reserva vagas na viagem para o usuário logado, confirmada na hora (RF07, RN05, RN06). */
    @PostMapping("/api/viagens/{viagemId}/reservas")
    @ResponseStatus(HttpStatus.CREATED)
    fun reservar(
        @PathVariable viagemId: Long,
        @AuthenticationPrincipal usuarioId: Long,
        @Valid @RequestBody entrada: ReservarVagasEntrada,
    ): ReservaResposta = reservaService.reservar(viagemId, usuarioId, entrada)

    /**
     * A reserva confirmada do usuário logado nesta viagem, para a tela de detalhes mostrar "Você
     * reservou" em vez do botão de reservar. 204 quando ele não tem reserva nela.
     */
    @GetMapping("/api/viagens/{viagemId}/reservas/minha")
    fun buscarMinhaReserva(
        @PathVariable viagemId: Long,
        @AuthenticationPrincipal usuarioId: Long,
    ): ResponseEntity<ReservaResposta> =
        reservaService
            .buscarMinhaReserva(viagemId, usuarioId)
            ?.let { ResponseEntity.ok(it) }
            ?: ResponseEntity.noContent().build()

    /**
     * Passageiros confirmados com o WhatsApp de cada um, para o motorista combinar o encontro. Só ele
     * vê: telefone de passageiro não fica exposto a quem só abriu o link da viagem.
     */
    @GetMapping("/api/viagens/{viagemId}/passageiros")
    fun listarPassageiros(
        @PathVariable viagemId: Long,
        @AuthenticationPrincipal usuarioId: Long,
    ): List<PassageiroDaViagem> = reservaService.listarPassageiros(viagemId, usuarioId)

    /** As reservas do usuário logado em viagens que ainda não partiram, inclusive as canceladas. */
    @GetMapping("/api/usuarios/eu/reservas")
    fun listarMinhasReservas(
        @AuthenticationPrincipal usuarioId: Long,
    ): List<ReservaResposta> = reservaService.listarMinhasReservas(usuarioId)

    /** A reserva com os contatos para combinar a viagem, para quem reservou ou para o motorista dela. */
    @GetMapping("/api/reservas/{id}")
    fun buscarPorId(
        @PathVariable id: Long,
        @AuthenticationPrincipal usuarioId: Long,
    ): ReservaResposta = reservaService.buscarPorId(id, usuarioId)
}
