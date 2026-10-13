package br.com.devoltaaminhaterra.usuario

import br.com.devoltaaminhaterra.compartilhado.erro.ErroDeNegocio
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Instant

@Service
class UsuarioService(
    private val usuarioRepository: UsuarioRepository,
    private val codificadorDeSenha: PasswordEncoder,
    private val relogio: Clock,
) {
    /** RF01 e RNF01: cria a conta com o aceite dos termos. O e-mail é guardado em minúsculas. */
    @Transactional
    fun cadastrar(entrada: CadastrarUsuarioEntrada): Usuario {
        val email = entrada.email.trim().lowercase()
        if (usuarioRepository.existeAtivoComEmail(email)) throw emailJaCadastrado()

        val agora = Instant.now(relogio)
        val usuario =
            Usuario(
                nome = entrada.nome.trim(),
                email = email,
                senhaHash = codificadorDeSenha.encode(entrada.senha)!!,
                termosAceitosEm = agora,
                criadoEm = agora,
                atualizadoEm = agora,
            )
        return try {
            usuarioRepository.saveAndFlush(usuario)
        } catch (_: DataIntegrityViolationException) {
            // dois cadastros com o mesmo e-mail ao mesmo tempo: o índice único barra o segundo
            throw emailJaCadastrado()
        }
    }

    @Transactional(readOnly = true)
    fun buscarAtivoPorId(id: Long): Usuario =
        usuarioRepository.buscarAtivoPorId(id)
            ?: throw ErroDeNegocio(HttpStatus.UNAUTHORIZED, "NAO_AUTENTICADO", "Faça login para continuar")

    private fun emailJaCadastrado() =
        ErroDeNegocio(HttpStatus.CONFLICT, "EMAIL_JA_CADASTRADO", "Já existe uma conta com este e-mail")
}
