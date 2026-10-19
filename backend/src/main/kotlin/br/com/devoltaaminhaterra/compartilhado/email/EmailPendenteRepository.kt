package br.com.devoltaaminhaterra.compartilhado.email

import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Query
import java.time.Instant

interface EmailPendenteRepository : JpaRepository<EmailPendente, Long> {
    fun findTop20ByStatusAndProximaTentativaEmLessThanEqualOrderById(
        status: StatusEmail,
        agora: Instant,
    ): List<EmailPendente>

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from EmailPendente e where e.id = :id")
    fun buscarParaEnvio(id: Long): EmailPendente?
}
