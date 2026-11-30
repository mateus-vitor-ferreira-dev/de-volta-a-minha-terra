package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.cidade.CidadeResposta
import br.com.devoltaaminhaterra.verificacao.SeloUniversitario
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.sql.Timestamp
import java.time.Clock
import java.time.Instant

/**
 * Consultas de leitura das viagens, já com o nome das cidades e o que se mostra do motorista (RF06),
 * e o que o anúncio precisa conferir.
 */
@Repository
class ViagemConsultaRepository(
    private val jdbcClient: JdbcClient,
    private val relogio: Clock,
) {
    fun buscarPorId(id: Long): ViagemResposta? =
        jdbcClient
            .sql("$SELECAO_DA_VIAGEM where v.id = :id")
            .param("id", id)
            .param("agora", Timestamp.from(Instant.now(relogio)))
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

    /** Se o motorista tem WhatsApp no perfil: é por onde os passageiros falam com ele depois de reservar. */
    fun motoristaTemWhatsapp(motoristaId: Long): Boolean =
        jdbcClient
            .sql(
                """
                select count(*) > 0 from usuarios
                where id = :id and removido_em is null and nullif(trim(whatsapp), '') is not null
                """.trimIndent(),
            ).param("id", motoristaId)
            .query(Boolean::class.java)
            .single()

    /** Atualiza o veículo padrão no perfil do motorista quando ele opta por salvar na oferta. */
    fun atualizarVeiculoPadraoDoMotorista(
        motoristaId: Long,
        modelo: String?,
        cor: String?,
        placa: String?,
        agora: Instant,
    ) {
        jdbcClient
            .sql(
                """
                update usuarios
                set veiculo_modelo = :modelo,
                    veiculo_cor = :cor,
                    veiculo_placa = :placa,
                    atualizado_em = :agora
                where id = :id and removido_em is null
                """.trimIndent(),
            ).param("modelo", modelo)
            .param("cor", cor)
            .param("placa", placa)
            .param("agora", Timestamp.from(agora))
            .param("id", motoristaId)
            .update()
    }

    private fun paraResposta(linha: ResultSet): ViagemResposta {
        val cidadeNatalId = linha.getLong("cidade_natal_id").takeUnless { linha.wasNull() }
        val viagemRecorrenteId = linha.getLong("viagem_recorrente_id").takeUnless { linha.wasNull() }
        val viagensRealizadas = linha.getInt("viagens_realizadas_motorista")
        return ViagemResposta(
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
            vagasLivres = linha.getInt("vagas_livres"),
            temDivisaoDeCustos = linha.getBoolean("tem_divisao_de_custos"),
            precoCentavos = linha.getInt("preco_centavos"),
            pontoDeEncontro = linha.getString("ponto_de_encontro"),
            pontoDeEncontroFixo = linha.getBoolean("ponto_de_encontro_fixo"),
            tipoConfirmacao = TipoConfirmacao.IMEDIATA,
            veiculoModelo = linha.getString("veiculo_modelo"),
            veiculoCor = linha.getString("veiculo_cor"),
            veiculoPlaca = linha.getString("veiculo_placa"),
            status = StatusViagem.valueOf(linha.getString("status")),
            motorista =
                MotoristaResposta(
                    id = linha.getLong("motorista_id"),
                    nome = linha.getString("motorista_nome"),
                    fotoUrl = linha.getString("motorista_foto_url"),
                    curso = linha.getString("motorista_curso"),
                    verificacaoUniversitaria =
                        linha.getObject("verificacao_faculdade_id")?.let {
                            SeloUniversitario(
                                faculdadeId = linha.getLong("verificacao_faculdade_id"),
                                faculdadeNome = linha.getString("verificacao_faculdade_nome"),
                                faculdadeSigla = linha.getString("verificacao_faculdade_sigla"),
                                curso = linha.getString("verificacao_curso"),
                            )
                        },
                    cidadeNatal =
                        cidadeNatalId?.let {
                            CidadeResposta(it, linha.getString("cidade_natal_nome"), linha.getString("cidade_natal_uf"))
                        },
                    tempoMedioRespostaMinutos =
                        if (viagensRealizadas >= MINIMO_VIAGENS_PARA_SLA) SLA_RESPOSTA_PADRAO_MINUTOS else null,
                ),
            viagemRecorrenteId = viagemRecorrenteId,
        )
    }

    private companion object {
        const val MINIMO_VIAGENS_PARA_SLA = 2
        const val SLA_RESPOSTA_PADRAO_MINUTOS = 15

        /**
         * Viagem com origem, destino e o que o passageiro pode ver do motorista. Nunca selecione
         * aqui e-mail, WhatsApp ou chave Pix (RN07). Campo em branco do perfil sai como `null`.
         */
        val SELECAO_DA_VIAGEM =
            """
            select v.id, v.partida_em, v.vagas_total, ${VagasLivres.SQL} as vagas_livres,
                   v.tem_divisao_de_custos, v.preco_centavos, v.status,
                   nullif(trim(v.ponto_de_encontro), '') as ponto_de_encontro,
                   v.ponto_de_encontro_fixo,
                   nullif(trim(v.veiculo_modelo), '') as veiculo_modelo,
                   nullif(trim(v.veiculo_cor), '') as veiculo_cor,
                   nullif(trim(v.veiculo_placa), '') as veiculo_placa,
                   v.viagem_recorrente_id,
                   o.id as origem_id, o.nome as origem_nome, o.uf as origem_uf,
                   d.id as destino_id, d.nome as destino_nome, d.uf as destino_uf,
                   m.id as motorista_id, m.nome as motorista_nome,
                   nullif(trim(m.foto_url), '') as motorista_foto_url,
                   nullif(trim(m.curso), '') as motorista_curso,
                   vf.id as verificacao_faculdade_id, vf.nome as verificacao_faculdade_nome,
                   vf.sigla as verificacao_faculdade_sigla, vu.curso as verificacao_curso,
                   cn.id as cidade_natal_id, cn.nome as cidade_natal_nome, cn.uf as cidade_natal_uf,
                   (
                       select count(*) from viagens vh
                       where vh.motorista_id = m.id and vh.status <> 'CANCELADA' and vh.partida_em < :agora
                   ) as viagens_realizadas_motorista
            from viagens v
            join cidades o on o.id = v.origem_cidade_id
            join cidades d on d.id = v.destino_cidade_id
            join usuarios m on m.id = v.motorista_id
            left join verificacoes_universitarias vu on vu.usuario_id = m.id and vu.status = 'VERIFICADO'
            left join faculdades vf on vf.id = vu.faculdade_id
            left join cidades cn on cn.id = m.cidade_natal_id
            """.trimIndent()
    }
}
