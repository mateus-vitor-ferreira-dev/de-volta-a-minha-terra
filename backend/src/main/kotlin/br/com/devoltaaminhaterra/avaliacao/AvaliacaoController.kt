package br.com.devoltaaminhaterra.avaliacao

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class AvaliacaoController(
    private val avaliacaoService: AvaliacaoService,
) {
    /** Registra uma avaliação pós-viagem (RF16). */
    @PostMapping("/api/viagens/{viagemId}/avaliacoes")
    @ResponseStatus(HttpStatus.CREATED)
    fun avaliar(
        @PathVariable viagemId: Long,
        @AuthenticationPrincipal usuarioId: Long,
        @Valid @RequestBody entrada: CriarAvaliacaoEntrada,
    ): AvaliacaoResposta = avaliacaoService.avaliar(viagemId, usuarioId, entrada)

    /** Pessoas de viagens já realizadas que o usuário logado ainda pode avaliar. */
    @GetMapping("/api/avaliacoes/pendentes")
    fun listarPendentes(
        @AuthenticationPrincipal usuarioId: Long,
    ): List<AvaliacaoPendenteResposta> = avaliacaoService.listarPendentes(usuarioId)

    /** Avaliações recebidas e média geral do usuário logado. */
    @GetMapping("/api/usuarios/eu/avaliacoes")
    fun listarMinhasRecebidas(
        @AuthenticationPrincipal usuarioId: Long,
    ): AvaliacoesDoUsuarioResposta = avaliacaoService.listarRecebidas(usuarioId)

    /** Avaliações recebidas e média geral de um usuário específico. */
    @GetMapping("/api/usuarios/{usuarioId}/avaliacoes")
    fun listarRecebidasPorUsuario(
        @PathVariable usuarioId: Long,
    ): AvaliacoesDoUsuarioResposta = avaliacaoService.listarRecebidas(usuarioId)
}
