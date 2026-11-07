package br.com.devoltaaminhaterra.verificacao

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size

data class VerificacaoUniversitariaEntrada(
    @field:NotBlank(message = "Informe o e-mail institucional")
    @field:Email(message = "E-mail institucional inválido")
    @field:Size(max = 254, message = "O e-mail pode ter no máximo 254 caracteres")
    val emailInstitucional: String = "",
    @field:NotNull(message = "Escolha a faculdade")
    val faculdadeId: Long? = null,
    @field:NotBlank(message = "Informe o curso")
    @field:Size(max = 120, message = "O curso pode ter no máximo 120 caracteres")
    val curso: String = "",
)

data class ConfirmarVerificacaoUniversitariaEntrada(
    @field:NotBlank(message = "Token de confirmação obrigatório")
    val token: String = "",
)

data class SolicitacaoVerificacaoUniversitariaResposta(
    val mensagem: String,
)
