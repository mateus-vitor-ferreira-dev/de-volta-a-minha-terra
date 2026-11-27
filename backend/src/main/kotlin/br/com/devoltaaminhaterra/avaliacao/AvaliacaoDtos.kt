package br.com.devoltaaminhaterra.avaliacao

import br.com.devoltaaminhaterra.cidade.CidadeResposta
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.Instant

data class CriarAvaliacaoEntrada(
    @NotNull(message = "Informe quem está sendo avaliado")
    val avaliadoId: Long? = null,
    @NotNull(message = "Informe uma nota de 1 a 5")
    @Min(value = 1, message = "A nota deve ser entre 1 e 5")
    @Max(value = 5, message = "A nota deve ser entre 1 e 5")
    val nota: Int? = null,
    @Size(max = 500, message = "O comentário pode ter no máximo 500 caracteres")
    val comentario: String? = null,
)

enum class PapelAvaliado {
    MOTORISTA,
    PASSAGEIRO,
}

data class AvaliacaoResposta(
    val id: Long,
    val viagemId: Long,
    val avaliadorId: Long,
    val avaliadorNome: String,
    val avaliadorFotoUrl: String?,
    val avaliadoId: Long,
    val avaliadoNome: String,
    val nota: Int,
    val comentario: String?,
    val criadoEm: Instant,
)

data class AvaliacaoPendenteResposta(
    val viagemId: Long,
    val origem: CidadeResposta,
    val destino: CidadeResposta,
    val partidaEm: Instant,
    val avaliadoId: Long,
    val avaliadoNome: String,
    val avaliadoFotoUrl: String?,
    val papelAvaliado: PapelAvaliado,
)

data class AvaliacoesDoUsuarioResposta(
    val usuarioId: Long,
    val media: Double?,
    val total: Int,
    val avaliacoes: List<AvaliacaoResposta>,
)
