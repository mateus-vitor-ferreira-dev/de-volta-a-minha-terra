package br.com.devoltaaminhaterra.reserva

import org.springframework.data.jpa.repository.JpaRepository

interface ReservaRepository : JpaRepository<Reserva, Long> {
    fun existsByViagemIdAndPassageiroIdAndStatus(
        viagemId: Long,
        passageiroId: Long,
        status: StatusReserva,
    ): Boolean
}
