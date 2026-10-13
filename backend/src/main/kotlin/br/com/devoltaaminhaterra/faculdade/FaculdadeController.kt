package br.com.devoltaaminhaterra.faculdade

import br.com.devoltaaminhaterra.compartilhado.erro.ErroDeNegocio
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/faculdades")
class FaculdadeController(
    private val faculdadeRepository: FaculdadeRepository,
) {
    /** Faculdades de uma cidade, para a verificação universitária e o selo (RF09). Público. */
    @GetMapping
    fun buscarFaculdades(
        @RequestParam(required = false) cidadeId: Long?,
        @RequestParam(defaultValue = "") busca: String,
    ): List<FaculdadeResposta> {
        if (cidadeId == null) {
            throw ErroDeNegocio(HttpStatus.BAD_REQUEST, "DADOS_INVALIDOS", "Informe a cidade (cidadeId)")
        }
        if (busca.length > MAXIMO_DE_LETRAS) {
            throw ErroDeNegocio(
                HttpStatus.BAD_REQUEST,
                "DADOS_INVALIDOS",
                "A busca pode ter no máximo $MAXIMO_DE_LETRAS letras",
            )
        }
        return faculdadeRepository.buscarPorCidade(cidadeId, busca, LIMITE_DE_RESULTADOS)
    }

    private companion object {
        const val MAXIMO_DE_LETRAS = 60
        const val LIMITE_DE_RESULTADOS = 50
    }
}
