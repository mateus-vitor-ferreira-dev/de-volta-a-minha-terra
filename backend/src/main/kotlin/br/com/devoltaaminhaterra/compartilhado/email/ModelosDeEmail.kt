package br.com.devoltaaminhaterra.compartilhado.email

import org.springframework.core.io.ResourceLoader
import org.springframework.stereotype.Component
import org.springframework.web.util.HtmlUtils
import java.nio.charset.StandardCharsets

/**
 * Monta o HTML de cada e-mail a partir de `templates/email/`, trocando cada `{{variavel}}` pelo valor
 * já escapado: nome com HTML, como "<script>", sai como texto.
 */
@Component
class ModelosDeEmail(
    private val resourceLoader: ResourceLoader,
) {
    fun renderizar(
        modelo: ModeloDeEmail,
        variaveis: Map<String, String>,
    ): String {
        val html =
            resourceLoader
                .getResource("classpath:templates/email/${modelo.arquivo}")
                .getContentAsString(StandardCharsets.UTF_8)
        return PLACEHOLDER.replace(html) { resultado ->
            HtmlUtils.htmlEscape(variaveis[resultado.groupValues[1]] ?: "", StandardCharsets.UTF_8.name())
        }
    }

    private companion object {
        val PLACEHOLDER = Regex("\\{\\{([a-z0-9_]+)}}")
    }
}

enum class ModeloDeEmail(
    val arquivo: String,
) {
    NOVA_RESERVA("nova-reserva.html"),
    RESERVA_CONFIRMADA("reserva-confirmada.html"),
    CANCELAMENTO("cancelamento.html"),
    VERIFICACAO_UNIVERSITARIA("verificacao-universitaria.html"),
}
