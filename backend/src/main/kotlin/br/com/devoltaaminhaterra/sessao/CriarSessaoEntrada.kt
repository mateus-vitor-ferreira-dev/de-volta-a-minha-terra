package br.com.devoltaaminhaterra.sessao

import jakarta.validation.constraints.NotBlank

data class CriarSessaoEntrada(
    @NotBlank(message = "Informe o e-mail")
    val email: String = "",
    @NotBlank(message = "Informe a senha")
    val senha: String = "",
)
