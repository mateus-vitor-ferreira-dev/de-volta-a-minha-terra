package br.com.devoltaaminhaterra.viagem

import org.springframework.data.jpa.repository.JpaRepository

interface VagaCativaRepository : JpaRepository<VagaCativa, Long> {
    fun findByViagemRecorrenteIdAndStatus(
        viagemRecorrenteId: Long,
        status: StatusVagaCativa,
    ): List<VagaCativa>

    fun findByPassageiroIdOrderByCriadoEmDesc(passageiroId: Long): List<VagaCativa>

    fun existsByViagemRecorrenteIdAndPassageiroIdAndStatus(
        viagemRecorrenteId: Long,
        passageiroId: Long,
        status: StatusVagaCativa,
    ): Boolean
}
