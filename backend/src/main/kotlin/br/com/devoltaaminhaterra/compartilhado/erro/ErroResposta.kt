package br.com.devoltaaminhaterra.compartilhado.erro

import com.fasterxml.jackson.annotation.JsonInclude

/**
 * Formato único de erro da API: `{ "codigo": "SEM_VAGAS", "mensagem": "Não há vagas suficientes" }`.
 *
 * `campos` só aparece em erro de validação, com a mensagem de cada campo inválido.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class ErroResposta(
    val codigo: String,
    val mensagem: String,
    val campos: Map<String, String>? = null,
)
