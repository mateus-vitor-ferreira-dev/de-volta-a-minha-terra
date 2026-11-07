package br.com.devoltaaminhaterra.verificacao

import jakarta.validation.Valid
import br.com.devoltaaminhaterra.faculdade.FaculdadeResposta
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/verificacoes-universitarias")
class VerificacaoUniversitariaController(
    private val service: VerificacaoUniversitariaService,
) {
    @GetMapping("/faculdades")
    fun listarFaculdades(): List<FaculdadeResposta> = service.listarFaculdades()

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun solicitar(
        @AuthenticationPrincipal usuarioId: Long,
        @Valid @RequestBody entrada: VerificacaoUniversitariaEntrada,
    ): SolicitacaoVerificacaoUniversitariaResposta = service.solicitar(usuarioId, entrada)

    @PostMapping("/confirmacao")
    fun confirmar(
        @Valid @RequestBody entrada: ConfirmarVerificacaoUniversitariaEntrada,
    ): SeloUniversitario = service.confirmar(entrada.token.trim())
}
