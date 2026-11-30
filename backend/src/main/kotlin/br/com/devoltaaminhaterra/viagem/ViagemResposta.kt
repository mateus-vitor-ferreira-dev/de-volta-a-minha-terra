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
    /** true = ponto fixo; false = combinável com o motorista */
    val pontoDeEncontroFixo: Boolean = true,
    val tipoConfirmacao: TipoConfirmacao = TipoConfirmacao.IMEDIATA,
    val veiculoModelo: String? = null,
    val veiculoCor: String? = null,
    val veiculoPlaca: String? = null,
    val status: StatusViagem,
    val motorista: MotoristaResposta,
    val viagemRecorrenteId: Long? = null,
)

enum class TipoConfirmacao {
    IMEDIATA,
    APROVACAO,
}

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
    /** Tempo médio estimado de resposta em minutos; `null` quando ainda não há histórico ("Novo motorista"). */
    val tempoMedioRespostaMinutos: Int? = null,
)
