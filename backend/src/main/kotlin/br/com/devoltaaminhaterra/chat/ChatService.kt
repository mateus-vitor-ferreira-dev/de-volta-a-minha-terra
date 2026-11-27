package br.com.devoltaaminhaterra.chat

import br.com.devoltaaminhaterra.compartilhado.erro.ErroDeNegocio
import br.com.devoltaaminhaterra.viagem.StatusViagem
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Instant

@Service
class ChatService(
    private val mensagemViagemRepository: MensagemViagemRepository,
    private val chatConsultaRepository: ChatConsultaRepository,
    private val relogio: Clock,
) {
    /**
     * Lista as mensagens da viagem para o motorista ou passageiro com reserva confirmada (RF17).
     * Para qualquer outra pessoa, devolve 404 para não revelar participantes ou reservas.
     */
    @Transactional(readOnly = true)
    fun listarMensagens(
        viagemId: Long,
        usuarioId: Long,
        aposId: Long? = null,
    ): ChatDaViagemResposta {
        val viagem = exigirParticipante(viagemId, usuarioId)
        val mensagens = chatConsultaRepository.listarMensagens(viagemId, aposId, LIMITE_DE_MENSAGENS)
        return ChatDaViagemResposta(
            viagemId = viagemId,
            podeEnviar = viagem.status != StatusViagem.CANCELADA.name,
            mensagens = mensagens,
        )
    }

    /** Envia uma nova mensagem no chat da viagem (RF17). */
    @Transactional
    fun enviarMensagem(
        viagemId: Long,
        usuarioId: Long,
        entrada: EnviarMensagemEntrada,
    ): MensagemResposta {
        val viagem = exigirParticipante(viagemId, usuarioId)
        if (viagem.status == StatusViagem.CANCELADA.name) {
            throw ErroDeNegocio(
                HttpStatus.CONFLICT,
                "CHAT_ENCERRADO",
                "Esta viagem foi cancelada e o chat está encerrado",
            )
        }
        val conteudo = requireNotNull(entrada.conteudo).trim()
        val agora = Instant.now(relogio)
        val salva =
            mensagemViagemRepository.saveAndFlush(
                MensagemViagem(
                    viagemId = viagemId,
                    autorId = usuarioId,
                    conteudo = conteudo,
                    criadoEm = agora,
                    atualizadoEm = agora,
                ),
            )
        return chatConsultaRepository.buscarMensagemPorId(requireNotNull(salva.id))
            ?: error("Mensagem salva não encontrada")
    }

    private fun exigirParticipante(
        viagemId: Long,
        usuarioId: Long,
    ): ViagemParaChat {
        val viagem =
            chatConsultaRepository.buscarViagemParaChat(viagemId)
                ?: throw conversaNaoEncontrada()
        val ehParticipante =
            viagem.motoristaId == usuarioId ||
                chatConsultaRepository.usuarioTemReservaConfirmada(viagemId, usuarioId)
        if (!ehParticipante) throw conversaNaoEncontrada()
        return viagem
    }

    private fun conversaNaoEncontrada() =
        ErroDeNegocio(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", "Conversa não encontrada")

    private companion object {
        const val LIMITE_DE_MENSAGENS = 200
    }
}
