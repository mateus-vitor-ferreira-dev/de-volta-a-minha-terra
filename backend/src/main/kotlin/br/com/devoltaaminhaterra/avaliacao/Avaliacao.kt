package br.com.devoltaaminhaterra.avaliacao

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

/** Avaliação registrada entre motorista e passageiro após a realização da viagem (RF16). */
@Entity
@Table(name = "avaliacoes")
class Avaliacao(
    val viagemId: Long,
    val avaliadorId: Long,
    val avaliadoId: Long,
    val nota: Short,
    val comentario: String?,
    val criadoEm: Instant,
    val atualizadoEm: Instant,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}
