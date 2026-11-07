package br.com.devoltaaminhaterra.viagem

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.security.core.annotation.AuthenticationPrincipal

@RestController
@RequestMapping("/api/viagens")
class BuscaDeViagensController(
    private val buscaDeViagensService: BuscaDeViagensService,
) {
    /**
     * Busca por rota e data, com as datas próximas quando o dia está vazio (RF05). Pública: quem
     * chega pelo link do grupo procura antes de ter conta. Sem contatos do motorista (RN07).
     *
     * `origem` e `destino` são códigos IBGE; `data` é `AAAA-MM-DD`, no horário de Brasília.
     */
    @GetMapping
    fun buscar(
        @RequestParam(required = false) origem: String?,
        @RequestParam(required = false) destino: String?,
        @RequestParam(required = false) data: String?,
        @RequestParam(defaultValue = "false") soDaMinhaFaculdade: Boolean,
        @AuthenticationPrincipal usuarioId: Long?,
    ): ResultadoDaBusca = buscaDeViagensService.buscar(origem, destino, data, soDaMinhaFaculdade, usuarioId)
}
