package br.com.devoltaaminhaterra.cidade

/**
 * Distância estimada da viagem, em km inteiros. `km` é `null` quando falta a coordenada de uma
 * das cidades: a tela deixa o motorista digitar.
 */
data class DistanciaResposta(
    val km: Int?,
    val estimada: Boolean = true,
)
