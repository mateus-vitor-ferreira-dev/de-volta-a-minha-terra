package br.com.devoltaaminhaterra.chat

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant

data class EnviarMensagemEntrada(
    @NotBlank(message = "Escreva uma mensagem")
    @Size(max = 1000, message = "A mensagem pode ter no máximo 1000 caracteres")
    val conteudo: String? = null,
)

enum class PapelNoChat {
    MOTORISTA,
    PASSAGEIRO,
}

data class MensagemResposta(
    val id: Long,
    val autorId: Long,
    val autorNome: String,
    val autorFotoUrl: String?,
    val papelAutor: PapelNoChat,
    val conteudo: String,
    val criadoEm: Instant,
)

data class ChatDaViagemResposta(
    val viagemId: Long,
    val podeEnviar: Boolean,
    val mensagens: List<MensagemResposta>,
)
