package br.com.devoltaaminhaterra.reserva

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

/** Vagas de um passageiro numa viagem (RF07). Nasce confirmada: não há aprovação do motorista (RN06). */
@Entity
@Table(name = "reservas")
class Reserva(
    val viagemId: Long,
    val passageiroId: Long,
    val vagas: Short,
    var criadoEm: Instant,
    var atualizadoEm: Instant,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @Enumerated(EnumType.STRING)
    var status: StatusReserva = StatusReserva.CONFIRMADA
}

enum class StatusReserva {
    CONFIRMADA,

    /** Cancelada pelo passageiro (RF12) */
    CANCELADA,

    /** Passageiro removido pelo motorista (RF12, RN06) */
    REMOVIDA,
}
