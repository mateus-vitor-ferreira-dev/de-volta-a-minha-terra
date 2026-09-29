package br.com.devoltaaminhaterra.sessao

import br.com.devoltaaminhaterra.compartilhado.erro.ErroDeNegocio
import br.com.devoltaaminhaterra.usuario.Usuario
import br.com.devoltaaminhaterra.usuario.UsuarioRepository
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Duration
import java.time.Instant

@Service
class SessaoService(
    private val usuarioRepository: UsuarioRepository,
    private val codificadorDeSenha: PasswordEncoder,
    private val relogio: Clock,
) {
    // Hash de uma senha qualquer: e-mail inexistente também paga o custo do BCrypt,
    // para o tempo de resposta não revelar quem tem conta
    private val hashDeReferencia = codificadorDeSenha.encode("senha-de-referencia")

    /**
     * RF01 e RNF02: confere e-mail e senha e devolve o usuário. E-mail inexistente e senha errada
     * recebem a mesma resposta.
     *
     * `noRollbackFor`: a falha de login lança erro, mas a contagem de tentativas precisa ser gravada.
     */
    @Transactional(noRollbackFor = [ErroDeNegocio::class])
    fun autenticar(entrada: CriarSessaoEntrada): Usuario {
        val agora = Instant.now(relogio)
        val usuario = usuarioRepository.buscarAtivoPorEmail(entrada.email.trim())
        if (usuario == null) {
            codificadorDeSenha.matches(entrada.senha, hashDeReferencia)
            throw credenciaisInvalidas()
        }
        if (usuario.estaBloqueado(agora)) throw contaBloqueada(usuario.bloqueadoAte!!, agora)

        if (!codificadorDeSenha.matches(entrada.senha, usuario.senhaHash)) {
            usuario.registrarFalhaDeLogin(agora)
            if (usuario.estaBloqueado(agora)) throw contaBloqueada(usuario.bloqueadoAte!!, agora)
            throw credenciaisInvalidas()
        }

        usuario.registrarLoginComSucesso(agora)
        return usuario
    }

    private fun credenciaisInvalidas() =
        ErroDeNegocio(HttpStatus.UNAUTHORIZED, "CREDENCIAIS_INVALIDAS", "E-mail ou senha incorretos")

    private fun contaBloqueada(
        bloqueadoAte: Instant,
        agora: Instant,
    ): ErroDeNegocio {
        val minutosRestantes = Duration.between(agora, bloqueadoAte).plusSeconds(59).toMinutes()
        return ErroDeNegocio(
            HttpStatus.LOCKED,
            "CONTA_BLOQUEADA",
            "Muitas tentativas de login. Tente novamente em $minutosRestantes min",
        )
    }
}
