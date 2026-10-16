package br.com.devoltaaminhaterra.reserva

import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull

/** Pedido de reserva (RF07). Se cabe na viagem, quem decide é o ReservaService (RN05). */
data class ReservarVagasEntrada(
    @NotNull(message = "Informe quantas vagas")
    @Min(value = 1, message = "Reserve de 1 a 6 vagas")
    @Max(value = 6, message = "Reserve de 1 a 6 vagas")
    val vagas: Int? = null,
)
