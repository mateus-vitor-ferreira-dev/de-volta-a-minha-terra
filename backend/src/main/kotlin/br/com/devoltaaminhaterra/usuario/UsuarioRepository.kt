package br.com.devoltaaminhaterra.usuario

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query

interface UsuarioRepository : JpaRepository<Usuario, Long> {
    // lower() nos dois lados para usar o índice uq_usuarios_email
    @Query("select u from Usuario u where lower(u.email) = lower(:email) and u.removidoEm is null")
    fun buscarAtivoPorEmail(email: String): Usuario?

    @Query("select count(u) > 0 from Usuario u where lower(u.email) = lower(:email) and u.removidoEm is null")
    fun existeAtivoComEmail(email: String): Boolean

    @Query("select u from Usuario u where u.id = :id and u.removidoEm is null")
    fun buscarAtivoPorId(id: Long): Usuario?
}
