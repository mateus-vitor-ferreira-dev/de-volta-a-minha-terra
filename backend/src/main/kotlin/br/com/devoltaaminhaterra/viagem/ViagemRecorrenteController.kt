package br.com.devoltaaminhaterra.viagem

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class ViagemRecorrenteController(
    private val viagemRecorrenteService: ViagemRecorrenteService,
) {
    /** Anuncia viagem recorrente do motorista logado e gera as ocorrências de 4 semanas (RF04). */
    @PostMapping("/api/viagens-recorrentes")
    @ResponseStatus(HttpStatus.CREATED)
    fun anunciar(
        @AuthenticationPrincipal usuarioId: Long,
        @Valid @RequestBody entrada: AnunciarViagemRecorrenteEntrada,
    ): ViagemRecorrenteResposta = viagemRecorrenteService.anunciar(usuarioId, entrada)

    /** Viagens recorrentes criadas pelo motorista logado. */
    @GetMapping("/api/viagens-recorrentes/minhas")
    fun listarMinhasViagensRecorrentes(
        @AuthenticationPrincipal usuarioId: Long,
    ): List<ViagemRecorrenteResposta> = viagemRecorrenteService.listarMinhasViagensRecorrentes(usuarioId)

    /** Detalhes de uma viagem recorrente. */
    @GetMapping("/api/viagens-recorrentes/{id}")
    fun buscarPorId(
        @PathVariable id: Long,
    ): ViagemRecorrenteResposta = viagemRecorrenteService.buscarPorId(id)

    /** Encerra a recorrência (novas ocorrências não são geradas; as já publicadas continuam). */
    @DeleteMapping("/api/viagens-recorrentes/{id}")
    fun encerrar(
        @PathVariable id: Long,
        @AuthenticationPrincipal usuarioId: Long,
    ): ViagemRecorrenteResposta = viagemRecorrenteService.encerrar(id, usuarioId)

    /** Fixa vaga cativa na viagem recorrente para o passageiro logado (RF14). */
    @PostMapping("/api/viagens-recorrentes/{id}/vaga-cativa")
    @ResponseStatus(HttpStatus.CREATED)
    fun fixarVagaCativa(
        @PathVariable id: Long,
        @AuthenticationPrincipal usuarioId: Long,
        @Valid @RequestBody entrada: FixarVagaCativaEntrada,
    ): VagaCativaResposta = viagemRecorrenteService.fixarVagaCativa(id, usuarioId, entrada)

    /** Vagas cativas do passageiro logado. */
    @GetMapping("/api/vagas-cativas/minhas")
    fun listarMinhasVagasCativas(
        @AuthenticationPrincipal usuarioId: Long,
    ): List<VagaCativaResposta> = viagemRecorrenteService.listarMinhasVagasCativas(usuarioId)

    /** Cancela uma vaga cativa do passageiro logado. */
    @DeleteMapping("/api/vagas-cativas/{id}")
    fun cancelarVagaCativa(
        @PathVariable id: Long,
        @AuthenticationPrincipal usuarioId: Long,
    ): VagaCativaResposta = viagemRecorrenteService.cancelarVagaCativa(id, usuarioId)
}
