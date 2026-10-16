package br.com.devoltaaminhaterra.viagem

import org.junit.jupiter.api.Test
import java.math.BigDecimal
import kotlin.test.assertEquals

/** A fórmula sozinha, sem Spring. Os mesmos casos estão no teste do front (`divisao-de-custos.test.ts`). */
class DivisaoDeCustosTest {
    @Test
    fun `divide combustivel e pedagios entre os passageiros e o motorista`() {
        // 300 km a 12,5 km/l = 24 litros; × R$ 6,29 = R$ 150,96; + R$ 20 de pedágio = R$ 170,96; ÷ 4
        val conta = DivisaoDeCustos.calcular(300, BigDecimal("12.5"), 629, 2000, 3)

        assertEquals(BigDecimal("24.0"), conta.litros)
        assertEquals(15096, conta.combustivelCentavos)
        assertEquals(2000, conta.pedagiosCentavos)
        assertEquals(17096, conta.totalCentavos)
        assertEquals(4, conta.pessoas)
        assertEquals(4274, conta.valorPorPessoaCentavos)
    }

    @Test
    fun `arredonda ao centavo mais proximo, e meio centavo sobe`() {
        // 37 km a 11,3 km/l = 3,274 l; × R$ 5,89 = R$ 19,2853 → R$ 19,29; ÷ 3 = R$ 6,43
        assertEquals(643, DivisaoDeCustos.calcular(37, BigDecimal("11.3"), 589, 0, 2).valorPorPessoaCentavos)
        // R$ 10,01 ÷ 2 = R$ 5,005 → R$ 5,01
        assertEquals(501, DivisaoDeCustos.calcular(10, BigDecimal("10"), 1001, 0, 1).valorPorPessoaCentavos)
    }
}
