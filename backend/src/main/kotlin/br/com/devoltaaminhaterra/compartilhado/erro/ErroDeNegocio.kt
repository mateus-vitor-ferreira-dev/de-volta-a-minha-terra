package br.com.devoltaaminhaterra.compartilhado.erro

import org.springframework.http.HttpStatus

/**
 * Regra de negócio violada. Vira a resposta `{ codigo, mensagem }` com o status informado.
 *
 * A mensagem vai para o usuário: nunca coloque e-mail, telefone ou Pix nela (LGPD).
 */
class ErroDeNegocio(
    val status: HttpStatus,
    val codigo: String,
    override val message: String,
) : RuntimeException(message)
