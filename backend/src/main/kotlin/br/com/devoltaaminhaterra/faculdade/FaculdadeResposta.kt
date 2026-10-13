package br.com.devoltaaminhaterra.faculdade

/** Instituição de ensino superior do e-MEC. O `id` é o código dela no e-MEC. */
data class FaculdadeResposta(
    val id: Long,
    val nome: String,
    val sigla: String?,
)
