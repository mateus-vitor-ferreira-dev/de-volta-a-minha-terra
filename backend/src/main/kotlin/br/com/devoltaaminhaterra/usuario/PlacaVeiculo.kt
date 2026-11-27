package br.com.devoltaaminhaterra.usuario

/**
 * Validação e normalização de placas brasileiras (padrão antigo ABC1234 e Mercosul ABC1D23).
 * Remove espaços e hífens e converte para maiúsculas antes de salvar.
 */
object PlacaVeiculo {
    private val FORMATO_PLACA = Regex("^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$")

    const val MENSAGEM_DE_ERRO = "Informe uma placa válida, como ABC1D23 ou ABC-1234"

    fun normalizar(texto: String): String? {
        val limpa = texto.uppercase().replace(Regex("[\\s-]"), "")
        return limpa.takeIf { FORMATO_PLACA.matches(it) }
    }
}
