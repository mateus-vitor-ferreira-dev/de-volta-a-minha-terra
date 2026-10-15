package br.com.devoltaaminhaterra.usuario

import br.com.devoltaaminhaterra.cidade.CidadeResposta

/**
 * Perfil completo do próprio usuário (RF02). Traz WhatsApp e chave Pix porque quem lê é o dono;
 * para os outros, esses dados só aparecem depois da reserva (RN07).
 */
data class PerfilResposta(
    val id: Long,
    val nome: String,
    val email: String,
    val fotoUrl: String?,
    val whatsapp: String?,
    val curso: String?,
    val cidadeNatal: CidadeResposta?,
    val chavePix: String?,
) {
    companion object {
        fun de(
            usuario: Usuario,
            cidadeNatal: CidadeResposta?,
        ) = PerfilResposta(
            id = usuario.id!!,
            nome = usuario.nome,
            email = usuario.email,
            fotoUrl = usuario.fotoUrl,
            whatsapp = usuario.whatsapp,
            curso = usuario.curso,
            cidadeNatal = cidadeNatal,
            chavePix = usuario.chavePix,
        )
    }
}
