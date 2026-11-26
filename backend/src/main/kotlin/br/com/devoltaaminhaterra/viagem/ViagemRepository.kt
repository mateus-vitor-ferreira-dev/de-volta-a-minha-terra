package br.com.devoltaaminhaterra.viagem

import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant

interface ViagemRepository : JpaRepository<Viagem, Long> {
    fun existsByViagemRecorrenteIdAndPartidaEm(
        viagemRecorrenteId: Long,
        partidaEm: Instant,
    ): Boolean

    fun findByViagemRecorrenteIdAndPartidaEmAfterAndStatus(
        viagemRecorrenteId: Long,
        partidaEm: Instant,
        status: StatusViagem,
    ): List<Viagem>

    fun countByViagemRecorrenteId(viagemRecorrenteId: Long): Long
}
