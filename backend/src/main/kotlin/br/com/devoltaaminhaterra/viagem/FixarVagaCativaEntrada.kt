package br.com.devoltaaminhaterra.viagem

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull

data class FixarVagaCativaEntrada(
    @NotNull(message = "Informe a quantidade de vagas")
    @Min(value = 1, message = "As vagas vão de 1 a 6")
    @Max(value = 6, message = "As vagas vão de 1 a 6")
    val vagas: Short? = 1,
)
