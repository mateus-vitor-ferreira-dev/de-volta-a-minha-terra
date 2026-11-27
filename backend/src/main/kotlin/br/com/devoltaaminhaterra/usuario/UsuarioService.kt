package br.com.devoltaaminhaterra.usuario

import br.com.devoltaaminhaterra.cidade.CidadeRepository
import br.com.devoltaaminhaterra.compartilhado.erro.ErroDeNegocio
import br.com.devoltaaminhaterra.verificacao.VerificacaoUniversitariaRepository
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
    private val cidadeRepository: CidadeRepository,
    private val codificadorDeSenha: PasswordEncoder,
    private val exclusaoDeContaRepository: ExclusaoDeContaRepository,
    private val verificacaoUniversitariaRepository: VerificacaoUniversitariaRepository,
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

    /**
     * Exclui a conta a pedido da pessoa: cancela o que ainda ia acontecer, apaga os dados pessoais e
     * encerra as sessões em todos os aparelhos. Pede a senha, porque não há como desfazer.
     */
    @Transactional
    fun excluirConta(
        id: Long,
        senha: String,
    ) {
        val usuario = usuarioRepository.buscarAtivoPorId(id) ?: throw naoAutenticado()
        if (!codificadorDeSenha.matches(senha, usuario.senhaHash)) {
            throw ErroDeNegocio(
                HttpStatus.BAD_REQUEST,
                "DADOS_INVALIDOS",
                "Confira os campos destacados",
                mapOf("senha" to "Senha incorreta"),
            )
        }
        val agora = Instant.now(relogio)
        exclusaoDeContaRepository.cancelarViagensFuturasDoMotorista(id, agora)
        exclusaoDeContaRepository.cancelarReservasFuturasDoPassageiro(id, agora)
        exclusaoDeContaRepository.apagarEmailsDaFila(id)
        exclusaoDeContaRepository.apagarVerificacaoUniversitaria(id)
        exclusaoDeContaRepository.anonimizar(id, agora)
        exclusaoDeContaRepository.encerrarSessoes(id)
    }

    @Transactional(readOnly = true)
    fun buscarAtivoPorId(id: Long): Usuario = usuarioRepository.buscarAtivoPorId(id) ?: throw naoAutenticado()

    /** RF02: perfil completo do próprio usuário, com a cidade natal por extenso. */
    @Transactional(readOnly = true)
    fun buscarPerfil(id: Long): PerfilResposta = montarPerfil(buscarAtivoPorId(id))

    /**
     * RF02: atualiza só os campos que vieram no corpo. Texto vazio apaga o campo opcional; a
     * cidade natal precisa existir na tabela do IBGE.
     */
    @Transactional
    fun atualizarPerfil(
        id: Long,
        entrada: AtualizarPerfilEntrada,
    ): PerfilResposta {
        val usuario = usuarioRepository.buscarAtivoPorId(id) ?: throw naoAutenticado()

        if (entrada.foiInformado("nome")) usuario.nome = entrada.nome!!.trim()
        if (entrada.foiInformado("fotoUrl")) usuario.fotoUrl = textoOuNulo(entrada.fotoUrl)
        if (entrada.foiInformado("whatsapp")) usuario.whatsapp = textoOuNulo(entrada.whatsapp)
        if (entrada.foiInformado("curso")) usuario.curso = textoOuNulo(entrada.curso)
        if (entrada.foiInformado("chavePix")) {
            val chave = textoOuNulo(entrada.chavePix)
            if (chave == null) {
                usuario.chavePix = null
                usuario.tipoChavePix = null
            } else {
                val tipo =
                    entrada.tipoChavePix ?: throw campoInvalido("tipoChavePix", "Escolha o tipo da chave Pix")
                usuario.chavePix =
                    ChavePix.normalizar(tipo, chave) ?: throw campoInvalido("chavePix", ChavePix.mensagemDeErro(tipo))
                usuario.tipoChavePix = tipo
            }
        }
        if (entrada.foiInformado("consumoKmPorLitro")) usuario.consumoKmPorLitro = entrada.consumoKmPorLitro
        if (entrada.foiInformado("veiculoModelo")) usuario.veiculoModelo = textoOuNulo(entrada.veiculoModelo)
        if (entrada.foiInformado("veiculoCor")) usuario.veiculoCor = textoOuNulo(entrada.veiculoCor)
        if (entrada.foiInformado("veiculoPlaca")) {
            val placa = textoOuNulo(entrada.veiculoPlaca)
            usuario.veiculoPlaca =
                if (placa == null) {
                    null
                } else {
                    PlacaVeiculo.normalizar(placa)
                        ?: throw campoInvalido("veiculoPlaca", PlacaVeiculo.MENSAGEM_DE_ERRO)
                }
        }
        if (entrada.foiInformado("cidadeNatalId")) {
            val cidadeNatalId = entrada.cidadeNatalId
            if (cidadeNatalId != null && cidadeRepository.buscarPorId(cidadeNatalId) == null) {
                throw ErroDeNegocio(
                    HttpStatus.BAD_REQUEST,
                    "CIDADE_NAO_ENCONTRADA",
                    "Cidade natal não encontrada. Escolha uma cidade da lista",
                )
            }
            usuario.cidadeNatalId = cidadeNatalId
        }
        if (entrada.foiInformado("cidadeEstudoId")) {
            val cidadeEstudoId = entrada.cidadeEstudoId
            if (cidadeEstudoId != null && cidadeRepository.buscarPorId(cidadeEstudoId) == null) {
                throw campoInvalido("cidadeEstudoId", "Cidade não encontrada. Escolha uma cidade da lista")
            }
            usuario.cidadeEstudoId = cidadeEstudoId
        }
        usuario.atualizadoEm = Instant.now(relogio)

        return montarPerfil(usuario)
    }

    private fun montarPerfil(usuario: Usuario): PerfilResposta =
        PerfilResposta.de(
            usuario,
            cidadeNatal = usuario.cidadeNatalId?.let { cidadeRepository.buscarPorId(it) },
            cidadeEstudo = usuario.cidadeEstudoId?.let { cidadeRepository.buscarPorId(it) },
            verificacaoUniversitaria = usuario.id?.let { verificacaoUniversitariaRepository.buscarSelo(it) },
        )

    private fun campoInvalido(
        campo: String,
        mensagem: String,
    ) = ErroDeNegocio(
        HttpStatus.BAD_REQUEST,
        "DADOS_INVALIDOS",
        "Confira os campos destacados",
        mapOf(campo to mensagem),
    )

    private fun textoOuNulo(valor: String?): String? = valor?.trim()?.ifEmpty { null }

    private fun naoAutenticado() =
        ErroDeNegocio(HttpStatus.UNAUTHORIZED, "NAO_AUTENTICADO", "Faça login para continuar")

    private fun emailJaCadastrado() =
        ErroDeNegocio(HttpStatus.CONFLICT, "EMAIL_JA_CADASTRADO", "Já existe uma conta com este e-mail")
}
