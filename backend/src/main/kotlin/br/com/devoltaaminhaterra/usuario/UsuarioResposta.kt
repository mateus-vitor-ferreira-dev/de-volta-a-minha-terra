package br.com.devoltaaminhaterra.usuario

data class UsuarioResposta(
    val id: Long,
    val nome: String,
    val email: String,
) {
    companion object {
        fun de(usuario: Usuario) = UsuarioResposta(usuario.id!!, usuario.nome, usuario.email)
    }
}
