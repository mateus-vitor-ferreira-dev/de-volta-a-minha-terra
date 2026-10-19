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
 * Viagem anunciada por um motorista (RF03). Vagas livres não ficam aqui: são calculadas a partir
 * das reservas, para nunca dessincronizar.
 *
 * `precoCentavos` é o valor por passageiro: maior que zero com divisão de custos, zero sem ela.
 */
@Entity
@Table(name = "viagens")
class Viagem(
    val motoristaId: Long,
    val origemCidadeId: Long,
    val destinoCidadeId: Long,
    var partidaEm: Instant,
    var vagasTotal: Short,
    var temDivisaoDeCustos: Boolean,
    var precoCentavos: Int,
    /** Onde o motorista pega os passageiros. Nulo só nas viagens anunciadas antes deste campo. */
    var pontoDeEncontro: String?,
    var criadoEm: Instant,
    var atualizadoEm: Instant,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @Enumerated(EnumType.STRING)
    var status: StatusViagem = StatusViagem.PUBLICADA
}

enum class StatusViagem {
    PUBLICADA,
    CANCELADA,
    CONCLUIDA,
}
