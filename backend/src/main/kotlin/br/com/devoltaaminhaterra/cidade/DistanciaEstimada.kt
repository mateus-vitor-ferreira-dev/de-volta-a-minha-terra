package br.com.devoltaaminhaterra.cidade

import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** Latitude e longitude da sede do município, em graus. */
data class Coordenada(
    val latitude: Double,
    val longitude: Double,
)

/**
 * Distância de estrada estimada entre duas cidades, sem serviço de rotas: a linha reta entre as
 * sedes vezes o quanto as estradas costumam desviar dela. Erra uns 10 a 20% em rotas com muita
 * serra ou volta, por isso a tela mostra o número como estimativa e o motorista pode trocar.
 */
object DistanciaEstimada {
    private const val RAIO_DA_TERRA_KM = 6371.0

    /** Desvio médio da estrada em relação à linha reta, entre cidades do interior */
    const val FATOR_DE_ESTRADA = 1.3

    fun emKm(
        origem: Coordenada,
        destino: Coordenada,
    ): Int = (linhaRetaEmKm(origem, destino) * FATOR_DE_ESTRADA).roundToInt()

    /** Fórmula de haversine: distância sobre a superfície da Terra, tratada como esfera */
    fun linhaRetaEmKm(
        origem: Coordenada,
        destino: Coordenada,
    ): Double {
        val lat1 = Math.toRadians(origem.latitude)
        val lat2 = Math.toRadians(destino.latitude)
        val dLat = lat2 - lat1
        val dLon = Math.toRadians(destino.longitude - origem.longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) + cos(lat1) * cos(lat2) * sin(dLon / 2) * sin(dLon / 2)
        return 2 * RAIO_DA_TERRA_KM * asin(sqrt(a))
    }
}
