package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.compartilhado.erro.ErroDeNegocio
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.math.BigDecimal

@RestController
class DivisaoDeCustosController {
    /**
     * Valor justo por passageiro e a conta aberta. As faixas só barram erro de digitação: uma viagem
     * entre cidades do país, combustível entre R$ 1 e R$ 20 o litro.
     */
    @GetMapping("/api/divisao-de-custos")
    fun calcular(
        @RequestParam(required = false) distanciaKm: Int?,
        @RequestParam(required = false) consumo: BigDecimal?,
        @RequestParam(required = false) precoCombustivelCentavos: Int?,
        @RequestParam(required = false) pedagiosCentavos: Int?,
        @RequestParam(required = false) vagas: Int?,
    ): DetalheDaDivisao {
        val erros = mutableMapOf<String, String>()
        if (distanciaKm == null || distanciaKm !in 1..5000) erros["distanciaKm"] = "A distância vai de 1 a 5.000 km"
        if (consumo == null || consumo < BigDecimal.ONE || consumo > BigDecimal(50)) {
            erros["consumo"] = "O consumo vai de 1 a 50 km/l"
        }
        if (precoCombustivelCentavos == null || precoCombustivelCentavos !in 100..2000) {
            erros["precoCombustivelCentavos"] = "O preço do litro vai de R$ 1,00 a R$ 20,00"
        }
        if (pedagiosCentavos != null && pedagiosCentavos !in 0..100_000) {
            erros["pedagiosCentavos"] = "Os pedágios vão de R$ 0,00 a R$ 1.000,00"
        }
        if (vagas == null || vagas !in 1..6) erros["vagas"] = "As vagas vão de 1 a 6"
        if (erros.isNotEmpty()) {
            throw ErroDeNegocio(HttpStatus.BAD_REQUEST, "DADOS_INVALIDOS", "Confira os campos destacados", erros)
        }
        return DivisaoDeCustos.calcular(
            distanciaKm!!,
            consumo!!,
            precoCombustivelCentavos!!,
            pedagiosCentavos ?: 0,
            vagas!!,
        )
    }
}
