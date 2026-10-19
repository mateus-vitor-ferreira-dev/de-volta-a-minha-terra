package br.com.devoltaaminhaterra.compartilhado.email

import jakarta.persistence.LockModeType
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Lock
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import java.time.Instant

interface EmailPendenteRepository : JpaRepository<EmailPendente, Long> {
    fun findTop20ByStatusAndProximaTentativaEmLessThanEqualOrderById(
        status: StatusEmail,
        agora: Instant,
    ): List<EmailPendente>

    /** Trava a linha durante o envio, para duas execuções nunca mandarem o mesmo e-mail. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from EmailPendente e where e.id = :id")
    fun buscarParaEnvio(id: Long): EmailPendente?

    /** Os que falharam ou foram descartados ficam alguns dias, para dar para investigar, e saem. */
    @Modifying
    @Query(
        "delete from EmailPendente e " +
            "where e.status <> br.com.devoltaaminhaterra.compartilhado.email.StatusEmail.PENDENTE " +
            "and e.atualizadoEm < :limite",
    )
    fun apagarEncerradosAntesDe(limite: Instant): Int
}
