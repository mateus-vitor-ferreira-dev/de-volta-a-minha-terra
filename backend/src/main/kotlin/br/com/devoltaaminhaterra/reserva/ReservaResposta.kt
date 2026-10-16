package br.com.devoltaaminhaterra.reserva

import br.com.devoltaaminhaterra.viagem.ViagemResposta
import java.time.Instant

/**
 * Reserva como o passageiro e o motorista da viagem veem. `valorTotalCentavos` é vagas × valor por
 * passageiro, 0 na carona gratuita. A viagem vem como nos detalhes (RF06), sem WhatsApp nem Pix:
 * os contatos entram com o RF08 (#14).
 */
data class ReservaResposta(
    val id: Long,
    val vagas: Int,
    val status: StatusReserva,
    val valorTotalCentavos: Int,
    val criadoEm: Instant,
    val passageiroId: Long,
    val viagem: ViagemResposta,
)
