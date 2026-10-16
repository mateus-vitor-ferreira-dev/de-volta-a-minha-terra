package br.com.devoltaaminhaterra.reserva

import br.com.devoltaaminhaterra.compartilhado.erro.ErroDeNegocio
import br.com.devoltaaminhaterra.viagem.ViagemConsultaRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Instant

@Service
class ReservaService(
    private val reservaRepository: ReservaRepository,
    private val reservaConsultaRepository: ReservaConsultaRepository,
    private val viagemConsultaRepository: ViagemConsultaRepository,
    private val relogio: Clock,
) {
    /**
     * RF07, RN05 e RN06: reserva `vagas` na viagem para o passageiro logado, já confirmada.
     *
     * Tudo numa transação que começa travando a viagem: de quem disputa a última vaga, só o
     * primeiro a pegar a trava reserva; o seguinte lê as vagas já ocupadas e recebe 409 SEM_VAGAS.
     */
    @Transactional
    fun reservar(
        viagemId: Long,
        passageiroId: Long,
        entrada: ReservarVagasEntrada,
    ): ReservaResposta {
        val agora = Instant.now(relogio)
        val vagas = entrada.vagas!!
        val viagem =
            reservaConsultaRepository.travarViagem(viagemId)
                ?: throw ErroDeNegocio(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", "Viagem não encontrada")

        if (viagem.motoristaId == passageiroId) {
            throw ErroDeNegocio(HttpStatus.CONFLICT, "VIAGEM_PROPRIA", "Você é o motorista desta viagem")
        }
        if (viagem.status != "PUBLICADA" || !viagem.partidaEm.isAfter(agora) || viagem.motoristaRemovido) {
            throw ErroDeNegocio(
                HttpStatus.CONFLICT,
                "VIAGEM_INDISPONIVEL",
                "Esta viagem não aceita mais reservas",
            )
        }
        if (reservaConsultaRepository.buscarIdDaReservaConfirmada(viagemId, passageiroId) != null) {
            throw ErroDeNegocio(HttpStatus.CONFLICT, "RESERVA_EXISTENTE", "Você já tem reserva nesta viagem")
        }
        // RN05
        if (vagas > viagem.vagasLivres) {
            throw ErroDeNegocio(HttpStatus.CONFLICT, "SEM_VAGAS", mensagemSemVagas(viagem.vagasLivres))
        }
        // O motorista fala com o passageiro pelo WhatsApp (RF08): sem ele, não há como combinar
        if (!reservaConsultaRepository.passageiroTemWhatsapp(passageiroId)) {
            throw ErroDeNegocio(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "WHATSAPP_OBRIGATORIO",
                "Cadastre seu WhatsApp no perfil para o motorista combinar a viagem com você",
            )
        }

        val reserva =
            reservaRepository.saveAndFlush(
                Reserva(
                    viagemId = viagemId,
                    passageiroId = passageiroId,
                    vagas = vagas.toShort(),
                    criadoEm = agora,
                    atualizadoEm = agora,
                ),
            )
        return paraResposta(reserva)
    }

    /**
     * A reserva, para o passageiro dono ou o motorista da viagem. Para qualquer outra pessoa ela não
     * existe (404), para não revelar quem reservou o quê.
     */
    @Transactional(readOnly = true)
    fun buscarPorId(
        id: Long,
        usuarioId: Long,
    ): ReservaResposta {
        val reserva = reservaRepository.findById(id).orElse(null)
        val resposta = reserva?.let { paraResposta(it) }
        if (resposta == null || (reserva.passageiroId != usuarioId && resposta.viagem.motorista.id != usuarioId)) {
            throw ErroDeNegocio(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", "Reserva não encontrada")
        }
        return resposta
    }

    /** A reserva confirmada do usuário logado nesta viagem, ou `null` quando ele não reservou. */
    @Transactional(readOnly = true)
    fun buscarMinhaReserva(
        viagemId: Long,
        passageiroId: Long,
    ): ReservaResposta? =
        reservaConsultaRepository
            .buscarIdDaReservaConfirmada(viagemId, passageiroId)
            ?.let { paraResposta(reservaRepository.findById(it).orElseThrow()) }

    private fun paraResposta(reserva: Reserva): ReservaResposta {
        val viagem = viagemConsultaRepository.buscarPorId(reserva.viagemId)!!
        return ReservaResposta(
            id = reserva.id!!,
            vagas = reserva.vagas.toInt(),
            status = reserva.status,
            valorTotalCentavos = reserva.vagas * viagem.precoCentavos,
            criadoEm = reserva.criadoEm,
            passageiroId = reserva.passageiroId,
            viagem = viagem,
        )
    }

    private fun mensagemSemVagas(vagasLivres: Int): String =
        when (vagasLivres) {
            0 -> "Não há vagas suficientes: a viagem lotou"
            1 -> "Não há vagas suficientes: só resta 1"
            else -> "Não há vagas suficientes: só restam $vagasLivres"
        }
}
