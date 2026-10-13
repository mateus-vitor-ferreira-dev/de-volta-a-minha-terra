package br.com.devoltaaminhaterra.compartilhado.config

data class CsrfResposta(
    val nomeDoCabecalho: String,
    val token: String,
)
