package br.com.devoltaaminhaterra.viagem

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * A conta da carona solidária: o custo da viagem (combustível e pedágios) dividido igualmente
 * entre todos no carro, motorista incluído. Por isso divide por `vagas + 1`. O resultado é o teto
 * do que é justo cobrar de cada passageiro sem que o motorista lucre.
 *
 * Tudo em centavos, arredondado ao centavo mais próximo (meio centavo sobe), a mesma regra do
 * front (`divisao-de-custos.ts`), para a sugestão da tela e a da API nunca divergirem.
 */
object DivisaoDeCustos {
    fun calcular(
        distanciaKm: Int,
        consumoKmPorLitro: BigDecimal,
        precoCombustivelCentavos: Int,
        pedagiosCentavos: Int,
        vagas: Int,
    ): DetalheDaDivisao {
        val litros = BigDecimal(distanciaKm).divide(consumoKmPorLitro, 10, RoundingMode.HALF_UP)
        val combustivelCentavos = litros.multiply(BigDecimal(precoCombustivelCentavos)).arredondar()
        val totalCentavos = combustivelCentavos + pedagiosCentavos
        val pessoas = vagas + 1
        return DetalheDaDivisao(
            litros = litros.setScale(1, RoundingMode.HALF_UP),
            combustivelCentavos = combustivelCentavos,
            pedagiosCentavos = pedagiosCentavos,
            totalCentavos = totalCentavos,
            pessoas = pessoas,
            valorPorPessoaCentavos =
                BigDecimal(
                    totalCentavos,
                ).divide(BigDecimal(pessoas), 10, RoundingMode.HALF_UP).arredondar(),
        )
    }

    private fun BigDecimal.arredondar(): Int = setScale(0, RoundingMode.HALF_UP).intValueExact()
}

/** A conta aberta, para o motorista ver de onde saiu o valor sugerido. */
data class DetalheDaDivisao(
    val litros: BigDecimal,
    val combustivelCentavos: Int,
    val pedagiosCentavos: Int,
    val totalCentavos: Int,
    /** Os passageiros mais o motorista */
    val pessoas: Int,
    val valorPorPessoaCentavos: Int,
)
