package br.com.devoltaaminhaterra.cidade

import br.com.devoltaaminhaterra.compartilhado.erro.ErroDeNegocio
import br.com.devoltaaminhaterra.compartilhado.texto.BuscaSemAcento
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/cidades")
class CidadeController(
    private val cidadeRepository: CidadeRepository,
) {
    /** Autocompletar de cidades para origem, destino e Minha rota (RF03, RF05, RF10). Público. */
    @GetMapping
    fun buscarCidades(
        @RequestParam(defaultValue = "") busca: String,
    ): List<CidadeResposta> {
        if (BuscaSemAcento.normalizar(busca).length !in MINIMO_DE_LETRAS..MAXIMO_DE_LETRAS) {
            throw ErroDeNegocio(
                HttpStatus.BAD_REQUEST,
                "DADOS_INVALIDOS",
                "Digite de $MINIMO_DE_LETRAS a $MAXIMO_DE_LETRAS letras do nome da cidade",
            )
        }
        return cidadeRepository.buscarPorTrecho(busca, LIMITE_DE_RESULTADOS)
    }

    private companion object {
        const val MINIMO_DE_LETRAS = 2
        const val MAXIMO_DE_LETRAS = 60
        const val LIMITE_DE_RESULTADOS = 10
    }
}
