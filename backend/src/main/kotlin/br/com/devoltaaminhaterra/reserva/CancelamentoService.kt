package br.com.devoltaaminhaterra.reserva

import br.com.devoltaaminhaterra.compartilhado.email.NotificacaoService
import br.com.devoltaaminhaterra.compartilhado.erro.ErroDeNegocio
import br.com.devoltaaminhaterra.viagem.ViagemConsultaRepository
import br.com.devoltaaminhaterra.viagem.ViagemResposta
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Instant

/**
 * Imprevistos: o passageiro desiste, o motorista tira alguém da viagem ou cancela a viagem inteira.
 * Toda mudança libera as vagas na hora, porque as vagas livres são contadas só das reservas
 * confirmadas. Todas começam travando a viagem, na mesma ordem da reserva, para não disputarem com
 * quem está reservando naquele instante.
 *
 * Quem não é dono do que tenta cancelar recebe 404, como nas consultas: a API não confirma que a
 * reserva ou a viagem de outra pessoa existe.
 */
@Service
class CancelamentoService(
    private val reservaRepository: ReservaRepository,
    private val reservaConsultaRepository: ReservaConsultaRepository,
    private val reservaService: ReservaService,
    private val viagemConsultaRepository: ViagemConsultaRepository,
    private val notificacaoService: NotificacaoService,
    private val relogio: Clock,
) {
    /** O passageiro desiste da reserva; as vagas voltam para a viagem. */
    @Transactional
    fun cancelarReserva(
        reservaId: Long,
        passageiroId: Long,
    ): ReservaResposta {
        val reserva =
            reservaRepository.findById(reservaId).orElse(null)?.takeIf { it.passageiroId == passageiroId }
                ?: throw reservaNaoEncontrada()
        val viagem = reservaConsultaRepository.travarViagem(reserva.viagemId)!!
        exigirConfirmada(reserva)
        exigirQueNaoPartiu(viagem)

        mudarStatus(reserva, StatusReserva.CANCELADA)
        notificacaoService.reservaCanceladaPeloPassageiro(reservaId)
        return reservaService.buscarPorId(reservaId, passageiroId)
    }

    /** O motorista tira um passageiro da viagem; a vaga volta e o passageiro não pode reservar de novo. */
    @Transactional
    fun removerPassageiro(
        viagemId: Long,
        reservaId: Long,
        motoristaId: Long,
    ) {
        val viagem = travarViagemDoMotorista(viagemId, motoristaId)
        val reserva =
            reservaRepository.findById(reservaId).orElse(null)?.takeIf { it.viagemId == viagemId }
                ?: throw reservaNaoEncontrada()
        exigirConfirmada(reserva)
        exigirQueNaoPartiu(viagem)

        mudarStatus(reserva, StatusReserva.REMOVIDA)
        notificacaoService.passageiroRemovido(reservaId)
    }

    /** O motorista cancela a viagem: ela sai da busca e todas as reservas confirmadas são canceladas. */
    @Transactional
    fun cancelarViagem(
        viagemId: Long,
        motoristaId: Long,
    ): ViagemResposta {
        val viagem = travarViagemDoMotorista(viagemId, motoristaId)
        if (viagem.status != "PUBLICADA") {
            throw ErroDeNegocio(HttpStatus.CONFLICT, "VIAGEM_INDISPONIVEL", "Esta viagem já foi cancelada")
        }
        exigirQueNaoPartiu(viagem)

        notificacaoService.viagemCancelada(viagemId)
        reservaConsultaRepository.cancelarViagemEReservas(viagemId, Instant.now(relogio))
        return viagemConsultaRepository.buscarPorId(viagemId)!!
    }

    private fun travarViagemDoMotorista(
        viagemId: Long,
        motoristaId: Long,
    ): ViagemParaReservar =
        reservaConsultaRepository.travarViagem(viagemId)?.takeIf { it.motoristaId == motoristaId }
            ?: throw ErroDeNegocio(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", "Viagem não encontrada")

    private fun exigirConfirmada(reserva: Reserva) {
        if (reserva.status != StatusReserva.CONFIRMADA) {
            throw ErroDeNegocio(HttpStatus.CONFLICT, "RESERVA_INATIVA", "Esta reserva já não está confirmada")
        }
    }

    /** Depois da partida, o combinado já aconteceu (ou não) fora do app: não há o que cancelar aqui. */
    private fun exigirQueNaoPartiu(viagem: ViagemParaReservar) {
        if (!viagem.partidaEm.isAfter(Instant.now(relogio))) {
            throw ErroDeNegocio(HttpStatus.CONFLICT, "VIAGEM_INDISPONIVEL", "Esta viagem já partiu")
        }
    }

    private fun mudarStatus(
        reserva: Reserva,
        status: StatusReserva,
    ) {
        reserva.status = status
        reserva.atualizadoEm = Instant.now(relogio)
        reservaRepository.saveAndFlush(reserva)
    }

    private fun reservaNaoEncontrada() = ErroDeNegocio(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", "Reserva não encontrada")
}
