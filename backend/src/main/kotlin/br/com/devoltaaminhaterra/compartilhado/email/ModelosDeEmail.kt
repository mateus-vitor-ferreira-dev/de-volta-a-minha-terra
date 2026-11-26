package br.com.devoltaaminhaterra.compartilhado.email

import org.springframework.core.io.ResourceLoader
import org.springframework.stereotype.Component
import org.springframework.web.util.HtmlUtils
import java.nio.charset.StandardCharsets

/**
 * Monta o HTML e a alternativa em texto de cada e-mail a partir de `templates/email/`, trocando cada
 * `{{variavel}}` pelo valor. No HTML o valor sai escapado: nome com HTML, como "<script>", sai como texto.
 */
@Component
class ModelosDeEmail(
    private val resourceLoader: ResourceLoader,
) {
    fun renderizar(
        modelo: ModeloDeEmail,
        variaveis: Map<String, String>,
    ): String = render(modelo.arquivo, variaveis, escapar = true)

    fun renderizarTexto(
        modelo: ModeloDeEmail,
        variaveis: Map<String, String>,
    ): String = render(modelo.arquivoTexto, variaveis, escapar = false)

    private fun render(
        arquivo: String,
        variaveis: Map<String, String>,
        escapar: Boolean,
    ): String {
        val conteudo =
            resourceLoader
                .getResource("classpath:templates/email/$arquivo")
                .getContentAsString(StandardCharsets.UTF_8)
        return PLACEHOLDER.replace(conteudo) { resultado ->
            val valor = variaveis[resultado.groupValues[1]] ?: ""
            if (escapar) HtmlUtils.htmlEscape(valor, StandardCharsets.UTF_8.name()) else valor
        }
    }

    private companion object {
        val PLACEHOLDER = Regex("\\{\\{([a-z0-9_]+)}}")
    }
}

enum class ModeloDeEmail(
    val arquivo: String,
    val arquivoTexto: String,
) {
    NOVA_RESERVA("nova-reserva.html", "nova-reserva.txt"),
    RESERVA_CONFIRMADA("reserva-confirmada.html", "reserva-confirmada.txt"),
    CANCELAMENTO("cancelamento.html", "cancelamento.txt"),
    VERIFICACAO_UNIVERSITARIA("verificacao-universitaria.html", "verificacao-universitaria.txt"),
}
