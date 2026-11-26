package br.com.devoltaaminhaterra.verificacao

import br.com.devoltaaminhaterra.compartilhado.email.EmailPendente
import br.com.devoltaaminhaterra.compartilhado.email.EmailPendenteRepository
import br.com.devoltaaminhaterra.compartilhado.email.ModeloDeEmail
import br.com.devoltaaminhaterra.compartilhado.email.ModelosDeEmail
import br.com.devoltaaminhaterra.compartilhado.erro.ErroDeNegocio
import br.com.devoltaaminhaterra.faculdade.FaculdadeResposta
import org.springframework.beans.factory.annotation.Value
import org.springframework.dao.DuplicateKeyException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.security.MessageDigest
import java.security.SecureRandom
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.Base64

@Service
class VerificacaoUniversitariaService(
    private val verificacaoRepository: VerificacaoUniversitariaRepository,
    private val emailPendenteRepository: EmailPendenteRepository,
    private val modelosDeEmail: ModelosDeEmail,
    private val relogio: Clock,
    @Value("\${app.url-publica}") private val urlPublica: String,
) {
    @Transactional(readOnly = true)
    fun listarFaculdades(): List<FaculdadeResposta> = verificacaoRepository.listarFaculdadesComDominio()

    @Transactional
    fun solicitar(
        usuarioId: Long,
        entrada: VerificacaoUniversitariaEntrada,
    ): SolicitacaoVerificacaoUniversitariaResposta {
        val email = entrada.emailInstitucional.trim().lowercase()
        val dominio = email.substringAfterLast('@', "")
        val faculdadeId = requireNotNull(entrada.faculdadeId)
        val faculdadeDoDominio =
            verificacaoRepository.buscarFaculdadeDoDominio(dominio)
                ?: throw ErroDeNegocio(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "DOMINIO_INSTITUCIONAL_NAO_ACEITO",
                    "Esse domínio de e-mail não está habilitado para verificação universitária",
                    mapOf("emailInstitucional" to "Use um e-mail de uma instituição aceita"),
                )
        if (faculdadeDoDominio != faculdadeId) {
            throw ErroDeNegocio(
                HttpStatus.BAD_REQUEST,
                "FACULDADE_NAO_CORRESPONDE_AO_DOMINIO",
                "A faculdade selecionada não corresponde ao domínio do e-mail",
                mapOf("faculdadeId" to "Escolha a faculdade correspondente ao seu e-mail"),
            )
        }
        if (verificacaoRepository.buscarSelo(usuarioId) != null) {
            throw ErroDeNegocio(
                HttpStatus.CONFLICT,
                "USUARIO_JA_VERIFICADO",
                "Seu perfil já tem uma verificação universitária ativa",
            )
        }
        if (verificacaoRepository.emailUsadoPorOutroUsuario(email, usuarioId)) {
            throw ErroDeNegocio(
                HttpStatus.CONFLICT,
                "EMAIL_INSTITUCIONAL_EM_USO",
                "Esse e-mail institucional já está associado a outra conta",
                mapOf("emailInstitucional" to "Use outro e-mail institucional"),
            )
        }

        val agora = Instant.now(relogio)
        val token = gerarToken()
        val expiraEm = agora.plus(VALIDADE_DO_TOKEN)
        try {
            verificacaoRepository.salvarSolicitacao(
                usuarioId = usuarioId,
                email = email,
                dominio = dominio,
                faculdadeId = faculdadeId,
                curso = entrada.curso.trim(),
                tokenHash = hashToken(token),
                expiraEm = expiraEm,
                agora = agora,
            )
        } catch (_: DuplicateKeyException) {
            throw ErroDeNegocio(
                HttpStatus.CONFLICT,
                "EMAIL_INSTITUCIONAL_EM_USO",
                "Esse e-mail institucional já está associado a outra conta",
                mapOf("emailInstitucional" to "Use outro e-mail institucional"),
            )
        }

        val link = "${urlPublica.trimEnd('/')}/verificacao-universitaria/confirmar?token=$token"
        val variaveis = mapOf("link" to link)
        val corpo = modelosDeEmail.renderizar(ModeloDeEmail.VERIFICACAO_UNIVERSITARIA, variaveis)
        val corpoTexto = modelosDeEmail.renderizarTexto(ModeloDeEmail.VERIFICACAO_UNIVERSITARIA, variaveis)
        emailPendenteRepository.save(
            EmailPendente(
                destinatario = email,
                assunto = "Confirme seu e-mail universitário",
                corpoHtml = corpo,
                corpoTexto = corpoTexto,
                proximaTentativaEm = agora,
                criadoEm = agora,
                atualizadoEm = agora,
            ),
        )
        return SolicitacaoVerificacaoUniversitariaResposta(
            "Enviamos um link de confirmação para seu e-mail institucional. O link expira em 24 horas.",
        )
    }

    @Transactional(noRollbackFor = [ErroDeNegocio::class])
    fun confirmar(token: String): SeloUniversitario {
        if (token.length > TAMANHO_MAXIMO_DO_TOKEN) throw tokenInvalido()
        val agora = Instant.now(relogio)
        val verificacao = verificacaoRepository.buscarPorTokenHash(hashToken(token)) ?: throw tokenInvalido()
        if (verificacao.status != STATUS_PENDENTE) throw tokenInvalido()
        if (!verificacao.expiraEm.isAfter(agora)) {
            verificacaoRepository.marcarExpirada(verificacao.id, agora)
            throw ErroDeNegocio(
                HttpStatus.GONE,
                "TOKEN_DE_VERIFICACAO_EXPIRADO",
                "Este link expirou. Solicite uma nova verificação pelo seu perfil",
            )
        }
        verificacaoRepository.confirmar(
            id = verificacao.id,
            usuarioId = verificacao.usuarioId,
            curso = verificacao.curso,
            agora = agora,
        )
        return verificacaoRepository.buscarSelo(verificacao.usuarioId)
            ?: error("A verificação foi confirmada, mas o selo não foi encontrado")
    }

    private fun gerarToken(): String {
        val bytes = ByteArray(TAMANHO_DOS_BYTES_DO_TOKEN)
        GERADOR_DE_TOKEN.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    private fun hashToken(token: String): String =
        MessageDigest
            .getInstance("SHA-256")
            .digest(token.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    private fun tokenInvalido() =
        ErroDeNegocio(
            HttpStatus.BAD_REQUEST,
            "TOKEN_DE_VERIFICACAO_INVALIDO",
            "Este link de confirmação é inválido ou já foi utilizado",
        )

    private companion object {
        const val STATUS_PENDENTE = "PENDENTE"
        const val TAMANHO_DOS_BYTES_DO_TOKEN = 32
        const val TAMANHO_MAXIMO_DO_TOKEN = 128
        val VALIDADE_DO_TOKEN: Duration = Duration.ofHours(24)
        val GERADOR_DE_TOKEN = SecureRandom()
    }
}
