package br.com.devoltaaminhaterra.viagem

import org.springframework.data.jpa.repository.JpaRepository

interface ViagemRecorrenteRepository : JpaRepository<ViagemRecorrente, Long> {
    fun findByStatus(status: StatusViagemRecorrente): List<ViagemRecorrente>

    fun findByMotoristaIdOrderByCriadoEmDesc(motoristaId: Long): List<ViagemRecorrente>
}
