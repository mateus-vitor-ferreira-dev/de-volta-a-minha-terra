package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.cidade.CidadeResposta
import java.time.Instant

/**
 * Viagem na lista de resultados da busca (RF05). Só o que o cartão mostra: o motorista aparece
 * pelo nome; WhatsApp e Pix nunca saem aqui (RN07).
 */
data class ViagemEncontrada(
    val id: Long,
    val origem: CidadeResposta,
    val destino: CidadeResposta,
    val partidaEm: Instant,
    val vagasLivres: Int,
    val temDivisaoDeCustos: Boolean,
    val precoCentavos: Int,
    val nomeDoMotorista: String,
    /** Para a pessoa não ver a própria viagem entre as que pode reservar */
    val motoristaId: Long,
)
