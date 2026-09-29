package br.com.devoltaaminhaterra.cidade

/** Município do IBGE. O `id` é o código do IBGE (7 dígitos), usado em origem, destino e rota. */
data class CidadeResposta(
    val id: Long,
    val nome: String,
    val uf: String,
)
