package br.com.devoltaaminhaterra.viagem

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.LocalDate
import java.time.LocalTime

/**
 * Anúncio de viagem recorrente (RF04). `dataInicio` é a primeira viagem; sem ela, vale
 * `diaDaSemana` (1=Segunda a 7=Domingo) a partir de hoje. `horarioSaida` no horário de Brasília. O serviço converte e mantém 4 semanas de ocorrências em UTC.
 */
data class AnunciarViagemRecorrenteEntrada(
    @NotNull(message = "Informe a cidade de origem")
    val origemCidadeId: Long? = null,
    @NotNull(message = "Informe a cidade de destino")
    val destinoCidadeId: Long? = null,
    @NotNull(message = "Informe o dia da semana")
    @Min(value = 1, message = "Dia da semana deve ser entre 1 (Segunda) e 7 (Domingo)")
    @Max(value = 7, message = "Dia da semana deve ser entre 1 (Segunda) e 7 (Domingo)")
    val diaDaSemana: Int? = null,
    /** Primeira data da viagem. Quando vem, o dia da semana sai dela */
    val dataInicio: LocalDate? = null,
    @NotNull(message = "Informe o horário de saída")
    val horarioSaida: LocalTime? = null,
    @NotNull(message = "Informe a frequência")
    val frequencia: FrequenciaRecorrencia? = null,
    @NotNull(message = "Informe as vagas")
    @Min(value = 1, message = "As vagas vão de 1 a 6")
    @Max(value = 6, message = "As vagas vão de 1 a 6")
    val vagasTotal: Int? = null,
    @NotNull(message = "Diga se a viagem tem divisão de custos")
    val temDivisaoDeCustos: Boolean? = null,
    val precoCentavos: Int? = null,
    @NotBlank(message = "Informe o ponto de encontro")
    @Size(max = 200, message = "O ponto de encontro pode ter no máximo 200 caracteres")
    val pontoDeEncontro: String? = null,
    val pontoDeEncontroFixo: Boolean = true,
    @Size(max = 80, message = "O modelo do veículo pode ter no máximo 80 caracteres")
    val veiculoModelo: String? = null,
    @Size(max = 40, message = "A cor do veículo pode ter no máximo 40 caracteres")
    val veiculoCor: String? = null,
    @Size(max = 10, message = "A placa pode ter no máximo 10 caracteres")
    val veiculoPlaca: String? = null,
    val salvarVeiculoNoPerfil: Boolean = false,
)
