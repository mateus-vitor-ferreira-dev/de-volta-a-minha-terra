package br.com.devoltaaminhaterra.cidade

import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DistanciaEstimadaTest {
    private val lavras = Coordenada(-21.248, -45.0009)
    private val beloHorizonte = Coordenada(-19.9102, -43.9266)

    @Test
    fun `linha reta entre Lavras e Belo Horizonte`() {
        // ~186 km em linha reta; pela Fernão Dias são ~230 km
        val km = DistanciaEstimada.linhaRetaEmKm(lavras, beloHorizonte)
        assertTrue(km in 180.0..192.0, "linha reta deu $km km")
    }

    @Test
    fun `a estimativa de estrada fica perto da distancia real`() {
        val km = DistanciaEstimada.emKm(lavras, beloHorizonte)
        assertTrue(km in 230..250, "estimativa deu $km km")
    }

    @Test
    fun `mesma cidade da zero`() {
        assertEquals(0, DistanciaEstimada.emKm(lavras, lavras))
    }

    @Test
    fun `nao depende do sentido`() {
        assertEquals(DistanciaEstimada.emKm(lavras, beloHorizonte), DistanciaEstimada.emKm(beloHorizonte, lavras))
    }
}
