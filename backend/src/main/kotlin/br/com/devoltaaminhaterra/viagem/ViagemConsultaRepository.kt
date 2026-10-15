package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.cidade.CidadeResposta
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.sql.Timestamp
import java.time.Instant

/** Consultas de leitura das viagens, já com o nome das cidades, e o que o anúncio precisa conferir. */
@Repository
class ViagemConsultaRepository(
    private val jdbcClient: JdbcClient,
) {
    fun buscarPorId(id: Long): ViagemResposta? =
        jdbcClient
            .sql("$SELECAO_DA_VIAGEM where v.id = :id")
            .param("id", id)
            .query { linha, _ -> paraResposta(linha) }
            .optional()
            .orElse(null)

    /** "Minhas viagens": as publicadas do motorista que ainda não partiram, da mais próxima à mais distante. */
    fun listarFuturasDoMotorista(
        motoristaId: Long,
        agora: Instant,
    ): List<ViagemResposta> =
        jdbcClient
            .sql(
                """
                $SELECAO_DA_VIAGEM
                where v.motorista_id = :motoristaId
                  and v.status = 'PUBLICADA'
                  and v.partida_em > :agora
                order by v.partida_em, v.id
                """.trimIndent(),
            ).param("motoristaId", motoristaId)
            .param("agora", Timestamp.from(agora))
            .query { linha, _ -> paraResposta(linha) }
            .list()

    /** Quais destes ids são cidades cadastradas. */
    fun buscarCidadesExistentes(ids: Collection<Long>): Set<Long> =
        jdbcClient
            .sql("select id from cidades where id in (:ids)")
            .param("ids", ids)
            .query(Long::class.java)
            .set()
            .filterNotNull()
            .toSet()

    /**
     * Se o motorista tem chave Pix cadastrada (RN01). Lê direto da tabela para não depender do
     * mapeamento do perfil; o valor da chave não sai daqui.
     */
    fun motoristaTemChavePix(motoristaId: Long): Boolean =
        jdbcClient
            .sql(
                """
                select count(*) > 0 from usuarios
                where id = :id and removido_em is null and nullif(trim(chave_pix), '') is not null
                """.trimIndent(),
            ).param("id", motoristaId)
            .query(Boolean::class.java)
            .single()

    private fun paraResposta(linha: ResultSet) =
        ViagemResposta(
            id = linha.getLong("id"),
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
            vagasTotal = linha.getInt("vagas_total"),
            temDivisaoDeCustos = linha.getBoolean("tem_divisao_de_custos"),
            precoCentavos = linha.getInt("preco_centavos"),
        )

    private companion object {
        val SELECAO_DA_VIAGEM =
            """
            select v.id, v.partida_em, v.vagas_total, v.tem_divisao_de_custos, v.preco_centavos,
                   o.id as origem_id, o.nome as origem_nome, o.uf as origem_uf,
                   d.id as destino_id, d.nome as destino_nome, d.uf as destino_uf
            from viagens v
            join cidades o on o.id = v.origem_cidade_id
            join cidades d on d.id = v.destino_cidade_id
            """.trimIndent()
    }
}
