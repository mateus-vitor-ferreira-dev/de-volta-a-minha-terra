package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.cidade.CidadeResposta
import br.com.devoltaaminhaterra.verificacao.SeloUniversitario
import java.time.Instant

/**
 * Viagem como qualquer pessoa vê (RF06): rota, partida, vagas, valor e quem leva. Não leva WhatsApp
 * nem Pix do motorista (RN07): esses dados só saem para quem tem reserva confirmada.
 */
data class ViagemResposta(
    val id: Long,
    val origem: CidadeResposta,
    val destino: CidadeResposta,
    val partidaEm: Instant,
    val vagasTotal: Int,
    /** Calculadas, nunca gravadas: veja `VagasLivres`. */
    val vagasLivres: Int,
    val temDivisaoDeCustos: Boolean,
    val precoCentavos: Int,
    /** Público, como a rota: ajuda o passageiro a escolher. `null` nas viagens anteriores ao campo. */
    val pontoDeEncontro: String?,
    val status: StatusViagem,
    val motorista: MotoristaResposta,
    val viagemRecorrenteId: Long? = null,
)

/**
 * O que o passageiro vê de quem leva, para escolher por afinidade (RF06). Foto, curso e cidade natal
 * vêm `null` quando o motorista não preencheu. Sem e-mail, WhatsApp nem Pix (RN07).
 */
data class MotoristaResposta(
    val id: Long,
    val nome: String,
    val fotoUrl: String?,
    val curso: String?,
    val cidadeNatal: CidadeResposta?,
    val verificacaoUniversitaria: SeloUniversitario?,
    val mediaAvaliacoes: Double? = null,
    val totalAvaliacoes: Int = 0,
)
