package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.cidade.CidadeResposta
import java.time.Instant

/**
 * Resumo público da viagem. Não leva WhatsApp nem Pix do motorista (RN07): esses dados só saem para
 * quem tem reserva confirmada.
 */
data class ViagemResposta(
    val id: Long,
    val origem: CidadeResposta,
    val destino: CidadeResposta,
    val partidaEm: Instant,
    val vagasTotal: Int,
    val temDivisaoDeCustos: Boolean,
    val precoCentavos: Int,
)
