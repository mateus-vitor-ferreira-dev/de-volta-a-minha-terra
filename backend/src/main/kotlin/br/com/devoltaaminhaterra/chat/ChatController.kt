package br.com.devoltaaminhaterra.chat

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/viagens/{viagemId}/mensagens")
class ChatController(
    private val chatService: ChatService,
) {
    /** Lista as mensagens do chat da viagem (RF17), opcionalmente apenas após `aposId`. */
    @GetMapping
    fun listar(
        @PathVariable viagemId: Long,
        @RequestParam(required = false) aposId: Long?,
        @AuthenticationPrincipal usuarioId: Long,
    ): ChatDaViagemResposta = chatService.listarMensagens(viagemId, usuarioId, aposId)

    /** Envia uma mensagem no chat da viagem (RF17). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun enviar(
        @PathVariable viagemId: Long,
        @AuthenticationPrincipal usuarioId: Long,
        @Valid @RequestBody entrada: EnviarMensagemEntrada,
    ): MensagemResposta = chatService.enviarMensagem(viagemId, usuarioId, entrada)
}
