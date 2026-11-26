package br.com.devoltaaminhaterra.usuario

/** Os cinco tipos de chave Pix do Banco Central. */
enum class TipoChavePix { CPF, CNPJ, EMAIL, TELEFONE, ALEATORIA }

/**
 * Confere a chave Pix pelo tipo e a deixa no formato que os bancos aceitam ao colar: CPF e CNPJ
 * só com dígitos, telefone com +55 e DDD, e-mail e chave aleatória em minúsculas.
 */
object ChavePix {
    private val EMAIL = Regex("^[a-z0-9._%+-]+@[a-z0-9-]+(\\.[a-z0-9-]+)+$")
    private val ALEATORIA = Regex("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$")
    private const val EMAIL_MAXIMO = 77

    /** A chave normalizada, ou `null` se ela não vale para o tipo. */
    fun normalizar(
        tipo: TipoChavePix,
        chave: String,
    ): String? {
        val texto = chave.trim()
        val digitos = texto.filter(Char::isDigit)
        return when (tipo) {
            TipoChavePix.CPF -> digitos.takeIf { cpfValido(it) }
            TipoChavePix.CNPJ -> digitos.takeIf { cnpjValido(it) }
            TipoChavePix.TELEFONE -> {
                val nacional = if (digitos.length == 13 && digitos.startsWith("55")) digitos.drop(2) else digitos
                // Chave de telefone é celular: DDD e nove dígitos começando por 9
                if (nacional.length == 11 && nacional[2] == '9' && nacional[0] != '0') "+55$nacional" else null
            }
            TipoChavePix.EMAIL -> texto.lowercase().takeIf { it.length <= EMAIL_MAXIMO && EMAIL.matches(it) }
            TipoChavePix.ALEATORIA -> texto.lowercase().takeIf { ALEATORIA.matches(it) }
        }
    }

    fun mensagemDeErro(tipo: TipoChavePix): String =
        when (tipo) {
            TipoChavePix.CPF -> "CPF inválido. Confira os 11 dígitos"
            TipoChavePix.CNPJ -> "CNPJ inválido. Confira os 14 dígitos"
            TipoChavePix.TELEFONE -> "Digite o celular com DDD, como (35) 99999-1234"
            TipoChavePix.EMAIL -> "E-mail inválido"
            TipoChavePix.ALEATORIA -> "Chave aleatória inválida. Cole a chave como o banco mostra"
        }

    private fun cpfValido(cpf: String): Boolean {
        if (cpf.length != 11 || cpf.all { it == cpf[0] }) return false
        val numeros = cpf.map { it.digitToInt() }
        return digitoVerificador(numeros.take(9), (10 downTo 2).toList()) == numeros[9] &&
            digitoVerificador(numeros.take(10), (11 downTo 2).toList()) == numeros[10]
    }

    private fun cnpjValido(cnpj: String): Boolean {
        if (cnpj.length != 14 || cnpj.all { it == cnpj[0] }) return false
        val numeros = cnpj.map { it.digitToInt() }
        val pesos1 = listOf(5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2)
        val pesos2 = listOf(6) + pesos1
        return digitoVerificador(numeros.take(12), pesos1) == numeros[12] &&
            digitoVerificador(numeros.take(13), pesos2) == numeros[13]
    }

    private fun digitoVerificador(
        numeros: List<Int>,
        pesos: List<Int>,
    ): Int {
        val resto = numeros.zip(pesos).sumOf { (n, p) -> n * p } % 11
        return if (resto < 2) 0 else 11 - resto
    }
}
