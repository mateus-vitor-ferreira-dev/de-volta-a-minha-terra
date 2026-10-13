package br.com.devoltaaminhaterra.usuario

import jakarta.validation.constraints.AssertTrue
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CadastrarUsuarioEntrada(
    @NotBlank(message = "Informe o nome")
    @Size(max = 120, message = "O nome pode ter no máximo 120 caracteres")
    val nome: String = "",
    @NotBlank(message = "Informe o e-mail")
    @Email(message = "E-mail inválido")
    @Size(max = 254, message = "O e-mail pode ter no máximo 254 caracteres")
    val email: String = "",
    // O BCrypt só considera os primeiros 72 bytes da senha
    @Size(min = 8, max = 72, message = "A senha precisa ter de 8 a 72 caracteres")
    val senha: String = "",
    @AssertTrue(message = "É preciso aceitar os termos de uso e a política de privacidade")
    val aceitouTermos: Boolean = false,
)
