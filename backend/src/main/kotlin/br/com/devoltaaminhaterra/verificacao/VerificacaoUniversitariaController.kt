package br.com.devoltaaminhaterra.verificacao

import br.com.devoltaaminhaterra.compartilhado.erro.ErroDeNegocio
import br.com.devoltaaminhaterra.faculdade.FaculdadeResposta
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/verificacoes-universitarias")
class VerificacaoUniversitariaController(
    private val service: VerificacaoUniversitariaService,
) {
    @GetMapping("/faculdades")
    fun buscarFaculdades(
        @RequestParam(defaultValue = "") busca: String,
    ): List<FaculdadeResposta> {
        if (busca.length > MAXIMO_DE_LETRAS) {
            throw ErroDeNegocio(
                HttpStatus.BAD_REQUEST,
                "DADOS_INVALIDOS",
                "A busca pode ter no máximo $MAXIMO_DE_LETRAS letras",
            )
        }
        return service.buscarFaculdades(busca)
    }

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

    private companion object {
        const val MAXIMO_DE_LETRAS = 60
    }
}
