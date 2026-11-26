package br.com.devoltaaminhaterra.verificacao

/** Informação pública do selo universitário confirmado. */
data class SeloUniversitario(
    val faculdadeId: Long,
    val faculdadeNome: String,
    val faculdadeSigla: String?,
    val curso: String,
)
