package br.com.devoltaaminhaterra.viagem

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

/**
 * Vaga cativa em viagem recorrente (RF14).
 * Fixa a vaga do passageiro na regra semanal ou quinzenal, sendo reservada automaticamente
 * em todas as ocorrências geradas daquela viagem recorrente.
 */
@Entity
@Table(name = "vagas_cativas")
class VagaCativa(
    val viagemRecorrenteId: Long,
    val passageiroId: Long,
    val vagas: Short = 1,
    var criadoEm: Instant,
    var atualizadoEm: Instant,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @Enumerated(EnumType.STRING)
    var status: StatusVagaCativa = StatusVagaCativa.ATIVA
}

enum class StatusVagaCativa {
    ATIVA,
    CANCELADA,
}
