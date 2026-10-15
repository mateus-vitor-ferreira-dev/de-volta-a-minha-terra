package br.com.devoltaaminhaterra.compartilhado.erro

import org.springframework.http.HttpStatus

/**
 * Regra de negócio violada. Vira a resposta `{ codigo, mensagem }` com o status informado.
 *
 * A mensagem vai para o usuário: nunca coloque e-mail, telefone ou Pix nela (LGPD).
 *
 * `campos` serve para regra que o Bean Validation não alcança (ex.: origem igual ao destino): a
 * resposta sai igual à de validação, com a mensagem de cada campo.
 */
class ErroDeNegocio(
    val status: HttpStatus,
    val codigo: String,
    override val message: String,
    val campos: Map<String, String>? = null,
) : RuntimeException(message)
