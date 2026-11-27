package br.com.devoltaaminhaterra.avaliacao

import br.com.devoltaaminhaterra.compartilhado.erro.ErroDeNegocio
import br.com.devoltaaminhaterra.viagem.StatusViagem
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Instant
import kotlin.math.roundToInt

@Service
class AvaliacaoService(
    private val avaliacaoRepository: AvaliacaoRepository,
    private val avaliacaoConsultaRepository: AvaliacaoConsultaRepository,
    private val relogio: Clock,
) {
    /**
     * Registra uma avaliação após a viagem (RF16): passageiro confirmado avalia o motorista, ou
     * motorista avalia um passageiro confirmado. Cada par (viagem, avaliador, avaliado) é único.
     */
    @Transactional
    fun avaliar(
        viagemId: Long,
        avaliadorId: Long,
        entrada: CriarAvaliacaoEntrada,
    ): AvaliacaoResposta {
        val avaliadoId = requireNotNull(entrada.avaliadoId)
        val nota = requireNotNull(entrada.nota)
        if (avaliadorId == avaliadoId) {
            throw ErroDeNegocio(
                HttpStatus.BAD_REQUEST,
                "AUTOAVALIACAO_NAO_PERMITIDA",
                "Você não pode avaliar a si mesmo",
            )
        }

        val viagem =
            avaliacaoConsultaRepository.buscarViagemParaAvaliacao(viagemId)
                ?: throw ErroDeNegocio(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", "Viagem não encontrada")

        if (viagem.status == StatusViagem.CANCELADA.name) {
            throw ErroDeNegocio(
                HttpStatus.CONFLICT,
                "VIAGEM_CANCELADA",
                "Não é possível avaliar uma viagem cancelada",
            )
        }

        val agora = Instant.now(relogio)
        if (viagem.status != StatusViagem.CONCLUIDA.name && viagem.partidaEm.isAfter(agora)) {
            throw ErroDeNegocio(
                HttpStatus.CONFLICT,
                "VIAGEM_AINDA_NAO_ACONTECEU",
                "Você só pode avaliar depois que a viagem acontecer",
            )
        }

        val podeAvaliar =
            when {
                avaliadorId == viagem.motoristaId ->
                    avaliacaoConsultaRepository.passageiroTeveReservaConfirmada(viagemId, avaliadoId)
                avaliadoId == viagem.motoristaId ->
                    avaliacaoConsultaRepository.passageiroTeveReservaConfirmada(viagemId, avaliadorId)
                else -> false
            }
        if (!podeAvaliar) {
            throw ErroDeNegocio(
                HttpStatus.FORBIDDEN,
                "AVALIACAO_NAO_PERMITIDA",
                "Apenas motorista e passageiros confirmados desta viagem podem se avaliar",
            )
        }

        if (avaliacaoRepository.existsByViagemIdAndAvaliadorIdAndAvaliadoId(viagemId, avaliadorId, avaliadoId)) {
            throw avaliacaoJaRegistrada()
        }

        val comentario = entrada.comentario?.trim()?.ifEmpty { null }
        val salva =
            try {
                avaliacaoRepository.saveAndFlush(
                    Avaliacao(
                        viagemId = viagemId,
                        avaliadorId = avaliadorId,
                        avaliadoId = avaliadoId,
                        nota = nota.toShort(),
                        comentario = comentario,
                        criadoEm = agora,
                        atualizadoEm = agora,
                    ),
                )
            } catch (_: DataIntegrityViolationException) {
                throw avaliacaoJaRegistrada()
            }

        return avaliacaoConsultaRepository.buscarPorId(requireNotNull(salva.id))
            ?: error("Avaliação salva não encontrada")
    }

    @Transactional(readOnly = true)
    fun listarPendentes(usuarioId: Long): List<AvaliacaoPendenteResposta> =
        avaliacaoConsultaRepository.listarPendentes(usuarioId, Instant.now(relogio))

    @Transactional(readOnly = true)
    fun listarRecebidas(usuarioId: Long): AvaliacoesDoUsuarioResposta {
        val lista = avaliacaoConsultaRepository.listarRecebidasPorUsuario(usuarioId)
        val media =
            if (lista.isEmpty()) {
                null
            } else {
                ((lista.map { it.nota }.average()) * 10.0).roundToInt() / 10.0
            }
        return AvaliacoesDoUsuarioResposta(
            usuarioId = usuarioId,
            media = media,
            total = lista.size,
            avaliacoes = lista,
        )
    }

    private fun avaliacaoJaRegistrada() =
        ErroDeNegocio(
            HttpStatus.CONFLICT,
            "AVALIACAO_JA_REGISTRADA",
            "Você já avaliou esta pessoa nesta viagem",
        )
}
