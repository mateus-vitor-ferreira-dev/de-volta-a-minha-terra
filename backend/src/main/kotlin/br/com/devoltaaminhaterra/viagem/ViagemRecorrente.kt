package br.com.devoltaaminhaterra.viagem

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/**
 * Regra de viagem recorrente anunciada pelo motorista (RF04, RN04).
 * O agendador lê as regras com status ATIVA e mantém 4 semanas de ocorrências geradas em `viagens`.
 */
@Entity
@Table(name = "viagens_recorrentes")
class ViagemRecorrente(
    val motoristaId: Long,
    val origemCidadeId: Long,
    val destinoCidadeId: Long,
    /** 1 = Segunda-feira, ..., 7 = Domingo (ISO-8601) */
    var diaDaSemana: Int,
    /** Primeira data das ocorrências, no horário de Brasília; a quinzenal conta as semanas a partir dela */
    var dataInicio: LocalDate,
    var horarioSaida: LocalTime,
    @Enumerated(EnumType.STRING)
    var frequencia: FrequenciaRecorrencia,
    var vagasTotal: Short,
    var temDivisaoDeCustos: Boolean,
    var precoCentavos: Int,
    var pontoDeEncontro: String,
    var criadoEm: Instant,
    var atualizadoEm: Instant,
    var pontoDeEncontroFixo: Boolean = true,
    var veiculoModelo: String? = null,
    var veiculoCor: String? = null,
    var veiculoPlaca: String? = null,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @Enumerated(EnumType.STRING)
    var status: StatusViagemRecorrente = StatusViagemRecorrente.ATIVA
}

enum class FrequenciaRecorrencia {
    SEMANAL,
    QUINZENAL,
}

enum class StatusViagemRecorrente {
    ATIVA,
    ENCERRADA,
}
