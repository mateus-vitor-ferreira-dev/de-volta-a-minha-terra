package br.com.devoltaaminhaterra.chat

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet

/** Consultas de acesso e leitura do chat da viagem (RF17). Nunca expõe WhatsApp, Pix ou e-mail. */
@Repository
class ChatConsultaRepository(
    private val jdbcClient: JdbcClient,
) {
    fun buscarViagemParaChat(viagemId: Long): ViagemParaChat? =
        jdbcClient
            .sql("select motorista_id, status from viagens where id = :viagemId")
            .param("viagemId", viagemId)
            .query { linha, _ ->
                ViagemParaChat(
                    motoristaId = linha.getLong("motorista_id"),
                    status = linha.getString("status"),
                )
            }.optional()
            .orElse(null)

    fun usuarioTemReservaConfirmada(
        viagemId: Long,
        usuarioId: Long,
    ): Boolean =
        jdbcClient
            .sql(
                """
                select exists (
                    select 1 from reservas
                    where viagem_id = :viagemId
                      and passageiro_id = :usuarioId
                      and status = 'CONFIRMADA'
                )
                """.trimIndent(),
            ).param("viagemId", viagemId)
            .param("usuarioId", usuarioId)
            .query(Boolean::class.java)
            .single()

    fun listarMensagens(
        viagemId: Long,
        aposId: Long?,
        limite: Int,
    ): List<MensagemResposta> {
        val filtroApos = if (aposId != null) "and m.id > :aposId" else ""
        val consulta =
            jdbcClient
                .sql(
                    """
                    select m.id, m.autor_id, m.conteudo, m.criado_em,
                           u.nome as autor_nome,
                           nullif(trim(u.foto_url), '') as autor_foto_url,
                           (m.autor_id = v.motorista_id) as autor_eh_motorista
                    from mensagens_viagem m
                    join viagens v on v.id = m.viagem_id
                    join usuarios u on u.id = m.autor_id
                    where m.viagem_id = :viagemId
                      $filtroApos
                    order by m.criado_em asc, m.id asc
                    limit :limite
                    """.trimIndent(),
                ).param("viagemId", viagemId)
                .param("limite", limite)
        if (aposId != null) {
            consulta.param("aposId", aposId)
        }
        return consulta.query { linha, _ -> paraResposta(linha) }.list()
    }

    fun buscarMensagemPorId(id: Long): MensagemResposta? =
        jdbcClient
            .sql(
                """
                select m.id, m.autor_id, m.conteudo, m.criado_em,
                       u.nome as autor_nome,
                       nullif(trim(u.foto_url), '') as autor_foto_url,
                       (m.autor_id = v.motorista_id) as autor_eh_motorista
                from mensagens_viagem m
                join viagens v on v.id = m.viagem_id
                join usuarios u on u.id = m.autor_id
                where m.id = :id
                """.trimIndent(),
            ).param("id", id)
            .query { linha, _ -> paraResposta(linha) }
            .optional()
            .orElse(null)

    private fun paraResposta(linha: ResultSet) =
        MensagemResposta(
            id = linha.getLong("id"),
            autorId = linha.getLong("autor_id"),
            autorNome = linha.getString("autor_nome"),
            autorFotoUrl = linha.getString("autor_foto_url"),
            papelAutor = if (linha.getBoolean("autor_eh_motorista")) PapelNoChat.MOTORISTA else PapelNoChat.PASSAGEIRO,
            conteudo = linha.getString("conteudo"),
            criadoEm = linha.getTimestamp("criado_em").toInstant(),
        )
}

data class ViagemParaChat(
    val motoristaId: Long,
    val status: String,
)
