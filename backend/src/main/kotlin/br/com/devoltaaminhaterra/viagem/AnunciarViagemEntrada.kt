package br.com.devoltaaminhaterra.viagem

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.LocalDate
import java.time.LocalTime

/**
 * Anúncio de viagem única (RF03). `data` e `hora` são o horário de Brasília, como a pessoa digitou;
 * o serviço converte para UTC. As regras que dependem de mais de um campo ficam no ViagemService.
 */
data class AnunciarViagemEntrada(
    @NotNull(message = "Informe a cidade de origem")
    val origemCidadeId: Long? = null,
    @NotNull(message = "Informe a cidade de destino")
    val destinoCidadeId: Long? = null,
    @NotNull(message = "Informe a data")
    val data: LocalDate? = null,
    @NotNull(message = "Informe a hora")
    val hora: LocalTime? = null,
    @NotNull(message = "Informe as vagas")
    @Min(value = 1, message = "As vagas vão de 1 a 6")
    @Max(value = 6, message = "As vagas vão de 1 a 6")
    val vagasTotal: Int? = null,
    @NotNull(message = "Diga se a viagem tem divisão de custos")
    val temDivisaoDeCustos: Boolean? = null,
    /** Valor por passageiro. Obrigatório com divisão de custos; sem ela, é ignorado e vira 0. */
    val precoCentavos: Int? = null,
    /** Lugar público onde o motorista pega os passageiros. Aparece nos detalhes públicos da viagem. */
    @NotBlank(message = "Informe o ponto de encontro")
    @Size(max = 200, message = "O ponto de encontro pode ter no máximo 200 caracteres")
    val pontoDeEncontro: String? = null,
    /** true = ponto fixo; false = combinável com o motorista */
    val pontoDeEncontroFixo: Boolean = true,
    @Size(max = 80, message = "O modelo do veículo pode ter no máximo 80 caracteres")
    val veiculoModelo: String? = null,
    @Size(max = 40, message = "A cor do veículo pode ter no máximo 40 caracteres")
    val veiculoCor: String? = null,
    @Size(max = 10, message = "A placa pode ter no máximo 10 caracteres")
    val veiculoPlaca: String? = null,
    /** Se true, grava o veículo informado como padrão no perfil do motorista. */
    val salvarVeiculoNoPerfil: Boolean = false,
)
