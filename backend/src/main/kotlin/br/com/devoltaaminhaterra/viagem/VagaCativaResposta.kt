package br.com.devoltaaminhaterra.viagem

import java.time.Instant

data class VagaCativaResposta(
    val id: Long,
    val viagemRecorrenteId: Long,
    val passageiroId: Long,
    val vagas: Short,
    val status: StatusVagaCativa,
    val criadoEm: Instant,
    val viagemRecorrente: ViagemRecorrenteResposta? = null,
)
