package br.com.devoltaaminhaterra.usuario

import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.math.BigDecimal

/**
 * Edição do perfil (RF02), no estilo do JSON Merge Patch: campo ausente não muda; `null` ou texto
 * vazio apaga o valor. Os setters anotam quais campos vieram no corpo.
 *
 * O nome é obrigatório: `null` vira texto vazio e cai na validação.
 */
class AtualizarPerfilEntrada {
    private val camposInformados = mutableSetOf<String>()

    fun foiInformado(campo: String): Boolean = campo in camposInformados

    @field:Pattern(regexp = "(?s).*\\S.*", message = "Informe o nome")
    @field:Size(max = 120, message = "O nome pode ter no máximo 120 caracteres")
    var nome: String? = null
        set(valor) {
            field = valor ?: ""
            camposInformados += "nome"
        }

    @field:Pattern(regexp = "(https?://\\S+)?", message = "Informe um link que comece com http:// ou https://")
    @field:Size(max = 500, message = "O link da foto pode ter no máximo 500 caracteres")
    var fotoUrl: String? = null
        set(valor) {
            field = valor
            camposInformados += "fotoUrl"
        }

    // Só dígitos, com DDD: 10 ou 11 dígitos, ou 12 e 13 com o código do país (55)
    @field:Pattern(regexp = "(\\d{10,13})?", message = "Informe o WhatsApp com DDD, só números")
    var whatsapp: String? = null
        set(valor) {
            field = valor
            camposInformados += "whatsapp"
        }

    @field:Size(max = 120, message = "O curso pode ter no máximo 120 caracteres")
    var curso: String? = null
        set(valor) {
            field = valor
            camposInformados += "curso"
        }

    /** Código do IBGE da cidade natal, vindo do autocompletar de cidades. */
    var cidadeNatalId: Long? = null
        set(valor) {
            field = valor
            camposInformados += "cidadeNatalId"
        }

    /** Código do IBGE da cidade onde a pessoa estuda, vindo do autocompletar de cidades. */
    var cidadeEstudoId: Long? = null
        set(valor) {
            field = valor
            camposInformados += "cidadeEstudoId"
        }

    @field:Size(max = 140, message = "A chave Pix pode ter no máximo 140 caracteres")
    var chavePix: String? = null
        set(valor) {
            field = valor
            camposInformados += "chavePix"
        }

    /** Obrigatório junto com uma chave Pix: diz como conferir e formatar a chave. */
    var tipoChavePix: TipoChavePix? = null
        set(valor) {
            field = valor
            camposInformados += "tipoChavePix"
        }

    // Na estrada, um carro de passeio faz entre uns 5 e 25 km/l; a faixa larga só barra erro de digitação
    @field:DecimalMin(value = "1.0", message = "O consumo vai de 1 a 50 km/l")
    @field:DecimalMax(value = "50.0", message = "O consumo vai de 1 a 50 km/l")
    @field:Digits(integer = 2, fraction = 1, message = "Use no máximo uma casa decimal, como 12,5")
    var consumoKmPorLitro: BigDecimal? = null
        set(valor) {
            field = valor
            camposInformados += "consumoKmPorLitro"
        }

    @field:Size(max = 80, message = "O modelo do veículo pode ter no máximo 80 caracteres")
    var veiculoModelo: String? = null
        set(valor) {
            field = valor
            camposInformados += "veiculoModelo"
        }

    @field:Size(max = 40, message = "A cor do veículo pode ter no máximo 40 caracteres")
    var veiculoCor: String? = null
        set(valor) {
            field = valor
            camposInformados += "veiculoCor"
        }

    @field:Size(max = 10, message = "A placa pode ter no máximo 10 caracteres")
    var veiculoPlaca: String? = null
        set(valor) {
            field = valor
            camposInformados += "veiculoPlaca"
        }
}
