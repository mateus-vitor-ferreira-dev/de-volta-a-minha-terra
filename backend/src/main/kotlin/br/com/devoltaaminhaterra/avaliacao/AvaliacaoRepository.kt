package br.com.devoltaaminhaterra.avaliacao

import org.springframework.data.jpa.repository.JpaRepository

interface AvaliacaoRepository : JpaRepository<Avaliacao, Long> {
    fun existsByViagemIdAndAvaliadorIdAndAvaliadoId(
        viagemId: Long,
        avaliadorId: Long,
        avaliadoId: Long,
    ): Boolean
}
