package br.com.devoltaaminhaterra.usuario

import jakarta.validation.constraints.NotBlank

/** A senha confirma que é a própria pessoa: excluir a conta não se desfaz. */
data class ExcluirContaEntrada(
    @field:NotBlank(message = "Digite sua senha para confirmar")
    val senha: String? = null,
)
