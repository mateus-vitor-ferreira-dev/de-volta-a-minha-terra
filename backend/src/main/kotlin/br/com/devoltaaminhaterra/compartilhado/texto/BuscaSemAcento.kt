package br.com.devoltaaminhaterra.compartilhado.texto

import java.text.Normalizer

/**
 * Busca por trecho sem diferenciar acento, maiúscula, hífen nem apóstrofo: "perdoes" acha Perdões.
 * A mesma regra roda no Kotlin (o que a pessoa digitou) e no banco (a coluna comparada).
 */
object BuscaSemAcento {
    /** Minúsculas, sem acento, hífen vira espaço, sem apóstrofo e sem espaços repetidos. */
    fun normalizar(texto: String): String =
        Normalizer
            .normalize(texto.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .replace('-', ' ')
            .replace("'", "")
            .replace(Regex("\\s+"), " ")
            .trim()

    /** A mesma normalização em SQL. translate() apaga o apóstrofo, que fica sem par. */
    fun normalizarNoBanco(coluna: String): String = "translate(lower($coluna), 'áâãàçéêèíóôõúü-''', 'aaaaceeeiooouu ')"

    /** Para usar o trecho dentro de um LIKE sem que % e _ virem curinga. */
    fun escaparLike(texto: String): String = texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
}
