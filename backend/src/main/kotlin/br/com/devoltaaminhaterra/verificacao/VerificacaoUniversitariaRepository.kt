package br.com.devoltaaminhaterra.verificacao

import br.com.devoltaaminhaterra.faculdade.FaculdadeResposta
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.Timestamp
import java.time.Instant

@Repository
class VerificacaoUniversitariaRepository(
    private val jdbcClient: JdbcClient,
) {
    fun listarFaculdadesComDominio(): List<FaculdadeResposta> =
        jdbcClient
            .sql(
                """
                select distinct f.id, f.nome, f.sigla
                from dominios_institucionais d
                join faculdades f on f.id = d.faculdade_id
                order by f.nome
                """.trimIndent(),
            ).query { linha, _ ->
                FaculdadeResposta(linha.getLong("id"), linha.getString("nome"), linha.getString("sigla"))
            }.list()

    fun buscarFaculdadeDoDominio(dominio: String): Long? =
        jdbcClient
            .sql("select faculdade_id from dominios_institucionais where dominio = :dominio")
            .param("dominio", dominio)
            .query(Long::class.java)
            .optional()
            .orElse(null)

    fun buscarDominioVerificado(usuarioId: Long): String? =
        jdbcClient
            .sql(
                """
                select dominio from verificacoes_universitarias
                where usuario_id = :usuarioId and status = 'VERIFICADO'
                """.trimIndent(),
            ).param("usuarioId", usuarioId)
            .query(String::class.java)
            .optional()
            .orElse(null)

    fun buscarSelo(usuarioId: Long): SeloUniversitario? =
        jdbcClient
            .sql(
                """
                select f.id as faculdade_id, f.nome as faculdade_nome, f.sigla as faculdade_sigla,
                       v.curso
                from verificacoes_universitarias v
                join faculdades f on f.id = v.faculdade_id
                where v.usuario_id = :usuarioId and v.status = 'VERIFICADO'
                """.trimIndent(),
            ).param("usuarioId", usuarioId)
            .query { linha, _ ->
                SeloUniversitario(
                    faculdadeId = linha.getLong("faculdade_id"),
                    faculdadeNome = linha.getString("faculdade_nome"),
                    faculdadeSigla = linha.getString("faculdade_sigla"),
                    curso = linha.getString("curso"),
                )
            }.optional()
            .orElse(null)

    fun emailUsadoPorOutroUsuario(
        email: String,
        usuarioId: Long,
    ): Boolean =
        jdbcClient
            .sql(
                """
                select exists (
                    select 1 from verificacoes_universitarias
                    where email_institucional = :email and usuario_id <> :usuarioId
                )
                """.trimIndent(),
            ).param("email", email)
            .param("usuarioId", usuarioId)
            .query(Boolean::class.java)
            .single()

    fun salvarSolicitacao(
        usuarioId: Long,
        email: String,
        dominio: String,
        faculdadeId: Long,
        curso: String,
        tokenHash: String,
        expiraEm: Instant,
        agora: Instant,
    ) {
        val atualizado =
            jdbcClient
                .sql(
                    """
                    update verificacoes_universitarias
                    set email_institucional = :email, dominio = :dominio, faculdade_id = :faculdadeId,
                        curso = :curso, token_hash = :tokenHash, status = 'PENDENTE',
                        token_expira_em = :expiraEm, verificado_em = null, atualizado_em = :agora
                    where usuario_id = :usuarioId and status <> 'VERIFICADO'
                    """.trimIndent(),
                ).param("email", email)
                .param("dominio", dominio)
                .param("faculdadeId", faculdadeId)
                .param("curso", curso)
                .param("tokenHash", tokenHash)
                .param("expiraEm", Timestamp.from(expiraEm))
                .param("agora", Timestamp.from(agora))
                .param("usuarioId", usuarioId)
                .update()
        if (atualizado > 0) return

        jdbcClient
            .sql(
                """
                insert into verificacoes_universitarias
                    (usuario_id, email_institucional, dominio, faculdade_id, curso, token_hash,
                     status, token_expira_em, criado_em, atualizado_em)
                values (:usuarioId, :email, :dominio, :faculdadeId, :curso, :tokenHash,
                        'PENDENTE', :expiraEm, :agora, :agora)
                """.trimIndent(),
            ).param("usuarioId", usuarioId)
            .param("email", email)
            .param("dominio", dominio)
            .param("faculdadeId", faculdadeId)
            .param("curso", curso)
            .param("tokenHash", tokenHash)
            .param("expiraEm", Timestamp.from(expiraEm))
            .param("agora", Timestamp.from(agora))
            .update()
    }

    fun buscarPorTokenHash(tokenHash: String): VerificacaoPendente? =
        jdbcClient
            .sql(
                """
                select id, usuario_id, curso, status, token_expira_em
                from verificacoes_universitarias
                where token_hash = :tokenHash
                for update
                """.trimIndent(),
            ).param("tokenHash", tokenHash)
            .query { linha, _ ->
                VerificacaoPendente(
                    id = linha.getLong("id"),
                    usuarioId = linha.getLong("usuario_id"),
                    curso = linha.getString("curso"),
                    status = linha.getString("status"),
                    expiraEm = linha.getTimestamp("token_expira_em").toInstant(),
                )
            }.optional()
            .orElse(null)

    fun marcarExpirada(
        id: Long,
        agora: Instant,
    ) {
        jdbcClient
            .sql(
                """
                update verificacoes_universitarias
                set status = 'EXPIRADO', atualizado_em = :agora
                where id = :id and status = 'PENDENTE'
                """.trimIndent(),
            ).param("id", id)
            .param("agora", Timestamp.from(agora))
            .update()
    }

    fun confirmar(
        id: Long,
        usuarioId: Long,
        curso: String,
        agora: Instant,
    ) {
        jdbcClient
            .sql(
                """
                update verificacoes_universitarias
                set status = 'VERIFICADO', verificado_em = :agora, atualizado_em = :agora
                where id = :id and usuario_id = :usuarioId and status = 'PENDENTE'
                """.trimIndent(),
            ).param("id", id)
            .param("usuarioId", usuarioId)
            .param("agora", Timestamp.from(agora))
            .update()
        jdbcClient
            .sql("update usuarios set curso = :curso, atualizado_em = :agora where id = :usuarioId")
            .param("curso", curso)
            .param("agora", Timestamp.from(agora))
            .param("usuarioId", usuarioId)
            .update()
    }
}

data class VerificacaoPendente(
    val id: Long,
    val usuarioId: Long,
    val curso: String,
    val status: String,
    val expiraEm: Instant,
)
