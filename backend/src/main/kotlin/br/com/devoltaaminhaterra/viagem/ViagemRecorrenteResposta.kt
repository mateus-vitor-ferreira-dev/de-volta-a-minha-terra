package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.cidade.CidadeResposta
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

data class ViagemRecorrenteResposta(
    val id: Long,
    val motoristaId: Long,
    val origem: CidadeResposta,
    val destino: CidadeResposta,
    val diaDaSemana: Int,
    val dataInicio: LocalDate,
    val horarioSaida: LocalTime,
    val frequencia: FrequenciaRecorrencia,
    val vagasTotal: Short,
    val temDivisaoDeCustos: Boolean,
    val precoCentavos: Int,
    val pontoDeEncontro: String,
    val pontoDeEncontroFixo: Boolean = true,
    val veiculoModelo: String? = null,
    val veiculoCor: String? = null,
    val veiculoPlaca: String? = null,
    val status: StatusViagemRecorrente,
    val criadoEm: Instant,
    val ocorrenciasPublicadas: Long = 0,
    val vagasCativasAtivas: Int = 0,
)
