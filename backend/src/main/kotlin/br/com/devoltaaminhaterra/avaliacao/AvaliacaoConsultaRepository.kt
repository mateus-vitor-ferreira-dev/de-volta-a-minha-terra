package br.com.devoltaaminhaterra.avaliacao

import br.com.devoltaaminhaterra.cidade.CidadeResposta
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.sql.Timestamp
import java.time.Instant

/** Consultas de elegibilidade, pendências e histórico de avaliações (RF16). Sem dados sensíveis. */
@Repository
class AvaliacaoConsultaRepository(
    private val jdbcClient: JdbcClient,
) {
    fun buscarViagemParaAvaliacao(viagemId: Long): ViagemParaAvaliacao? =
        jdbcClient
            .sql("select motorista_id, status, partida_em from viagens where id = :viagemId")
            .param("viagemId", viagemId)
            .query { linha, _ ->
                ViagemParaAvaliacao(
                    motoristaId = linha.getLong("motorista_id"),
                    status = linha.getString("status"),
                    partidaEm = linha.getTimestamp("partida_em").toInstant(),
                )
            }.optional()
            .orElse(null)

    fun passageiroTeveReservaConfirmada(
        viagemId: Long,
        passageiroId: Long,
    ): Boolean =
        jdbcClient
            .sql(
                """
                select exists (
                    select 1 from reservas
                    where viagem_id = :viagemId
                      and passageiro_id = :passageiroId
                      and status = 'CONFIRMADA'
                )
                """.trimIndent(),
            ).param("viagemId", viagemId)
            .param("passageiroId", passageiroId)
            .query(Boolean::class.java)
            .single()

    fun buscarPorId(id: Long): AvaliacaoResposta? =
        jdbcClient
            .sql("$SELECAO_AVALIACAO where a.id = :id")
            .param("id", id)
            .query { linha, _ -> paraResposta(linha) }
            .optional()
            .orElse(null)

    fun listarRecebidasPorUsuario(usuarioId: Long): List<AvaliacaoResposta> =
        jdbcClient
            .sql(
                """
                $SELECAO_AVALIACAO
                where a.avaliado_id = :usuarioId
                order by a.criado_em desc, a.id desc
                """.trimIndent(),
            ).param("usuarioId", usuarioId)
            .query { linha, _ -> paraResposta(linha) }
            .list()

    /**
     * Lista pares (viagem passada não cancelada, outro participante) ainda não avaliados pelo
     * usuário logado: motoristas das viagens em que reservou + passageiros das viagens que dirigiu.
     */
    fun listarPendentes(
        usuarioId: Long,
        agora: Instant,
    ): List<AvaliacaoPendenteResposta> {
        val quando = Timestamp.from(agora)
        return jdbcClient
            .sql(
                """
                select v.id as viagem_id, v.partida_em,
                       o.id as origem_id, o.nome as origem_nome, o.uf as origem_uf,
                       d.id as destino_id, d.nome as destino_nome, d.uf as destino_uf,
                       u.id as avaliado_id, u.nome as avaliado_nome,
                       nullif(trim(u.foto_url), '') as avaliado_foto_url,
                       'MOTORISTA' as papel_avaliado
                from reservas r
                join viagens v on v.id = r.viagem_id
                join cidades o on o.id = v.origem_cidade_id
                join cidades d on d.id = v.destino_cidade_id
                join usuarios u on u.id = v.motorista_id
                where r.passageiro_id = :usuarioId
                  and r.status = 'CONFIRMADA'
                  and v.status <> 'CANCELADA'
                  and (v.partida_em <= :agora or v.status = 'CONCLUIDA')
                  and not exists (
                      select 1 from avaliacoes a
                      where a.viagem_id = v.id
                        and a.avaliador_id = :usuarioId
                        and a.avaliado_id = v.motorista_id
                  )

                union all

                select v.id as viagem_id, v.partida_em,
                       o.id as origem_id, o.nome as origem_nome, o.uf as origem_uf,
                       d.id as destino_id, d.nome as destino_nome, d.uf as destino_uf,
                       u.id as avaliado_id, u.nome as avaliado_nome,
                       nullif(trim(u.foto_url), '') as avaliado_foto_url,
                       'PASSAGEIRO' as papel_avaliado
                from viagens v
                join reservas r on r.viagem_id = v.id and r.status = 'CONFIRMADA'
                join cidades o on o.id = v.origem_cidade_id
                join cidades d on d.id = v.destino_cidade_id
                join usuarios u on u.id = r.passageiro_id
                where v.motorista_id = :usuarioId
                  and v.status <> 'CANCELADA'
                  and (v.partida_em <= :agora or v.status = 'CONCLUIDA')
                  and not exists (
                      select 1 from avaliacoes a
                      where a.viagem_id = v.id
                        and a.avaliador_id = :usuarioId
                        and a.avaliado_id = r.passageiro_id
                  )

                order by partida_em desc, viagem_id desc, avaliado_id asc
                """.trimIndent(),
            ).param("usuarioId", usuarioId)
            .param("agora", quando)
            .query { linha, _ ->
                AvaliacaoPendenteResposta(
                    viagemId = linha.getLong("viagem_id"),
                    origem =
                        CidadeResposta(
                            linha.getLong("origem_id"),
                            linha.getString("origem_nome"),
                            linha.getString("origem_uf"),
                        ),
                    destino =
                        CidadeResposta(
                            linha.getLong("destino_id"),
                            linha.getString("destino_nome"),
                            linha.getString("destino_uf"),
                        ),
                    partidaEm = linha.getTimestamp("partida_em").toInstant(),
                    avaliadoId = linha.getLong("avaliado_id"),
                    avaliadoNome = linha.getString("avaliado_nome"),
                    avaliadoFotoUrl = linha.getString("avaliado_foto_url"),
                    papelAvaliado = PapelAvaliado.valueOf(linha.getString("papel_avaliado")),
                )
            }.list()
    }

    private fun paraResposta(linha: ResultSet) =
        AvaliacaoResposta(
            id = linha.getLong("id"),
            viagemId = linha.getLong("viagem_id"),
            avaliadorId = linha.getLong("avaliador_id"),
            avaliadorNome = linha.getString("avaliador_nome"),
            avaliadorFotoUrl = linha.getString("avaliador_foto_url"),
            avaliadoId = linha.getLong("avaliado_id"),
            avaliadoNome = linha.getString("avaliado_nome"),
            nota = linha.getInt("nota"),
            comentario = linha.getString("comentario"),
            criadoEm = linha.getTimestamp("criado_em").toInstant(),
        )

    private companion object {
        val SELECAO_AVALIACAO =
            """
            select a.id, a.viagem_id, a.avaliador_id, a.avaliado_id, a.nota,
                   nullif(trim(a.comentario), '') as comentario, a.criado_em,
                   av.nome as avaliador_nome,
                   nullif(trim(av.foto_url), '') as avaliador_foto_url,
                   ad.nome as avaliado_nome
            from avaliacoes a
            join usuarios av on av.id = a.avaliador_id
            join usuarios ad on ad.id = a.avaliado_id
            """.trimIndent()
    }
}

data class ViagemParaAvaliacao(
    val motoristaId: Long,
    val status: String,
    val partidaEm: Instant,
)
