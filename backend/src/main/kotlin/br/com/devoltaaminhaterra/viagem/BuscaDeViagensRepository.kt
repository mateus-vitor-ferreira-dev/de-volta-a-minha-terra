package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.cidade.CidadeResposta
import br.com.devoltaaminhaterra.compartilhado.tempo.HorarioDeBrasilia
import br.com.devoltaaminhaterra.verificacao.SeloUniversitario
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.sql.Timestamp
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/** Consulta da busca de viagens (RF05). Usa o índice `idx_viagens_origem_destino_partida`. */
@Repository
class BuscaDeViagensRepository(
    private val jdbcClient: JdbcClient,
) {
    /**
     * Viagens publicadas da rota que partem em `[inicio, fim)`, ainda não partiram e têm vaga
     * livre, por horário de partida.
     */
    fun buscarComVagas(
        origemCidadeId: Long,
        destinoCidadeId: Long,
        inicio: Instant,
        fim: Instant,
        agora: Instant,
        excluirDia: LocalDate? = null,
        faculdadeVerificada: Long? = null,
    ): List<ViagemEncontrada> {
        val filtroDeExclusao =
            if (excluirDia != null) {
                "and (v.partida_em < :excluirInicio or v.partida_em >= :excluirFim)"
            } else {
                ""
            }
        val filtroDeFaculdade =
            if (faculdadeVerificada != null) {
                "and vm.faculdade_id = :faculdadeVerificada"
            } else {
                ""
            }
        val consulta =
            jdbcClient
                .sql(
                    """
                    select v.id, v.partida_em, v.tem_divisao_de_custos, v.preco_centavos, v.ponto_de_encontro,
                           v.ponto_de_encontro_fixo,
                           $VAGAS_LIVRES as vagas_livres,
                           o.id as origem_id, o.nome as origem_nome, o.uf as origem_uf,
                           d.id as destino_id, d.nome as destino_nome, d.uf as destino_uf,
                           m.id as motorista_id, m.nome as motorista_nome, m.curso as motorista_curso,
                           n.id as natal_id, n.nome as natal_nome, n.uf as natal_uf,
                           vf.id as verificacao_faculdade_id, vf.nome as verificacao_faculdade_nome,
                           vf.sigla as verificacao_faculdade_sigla, vm.curso as verificacao_curso,
                           (
                               select count(*) from viagens vh
                               where vh.motorista_id = m.id and vh.status <> 'CANCELADA' and vh.partida_em < :agora
                           ) as viagens_realizadas_motorista
                    from viagens v
                    join cidades o on o.id = v.origem_cidade_id
                    join cidades d on d.id = v.destino_cidade_id
                    join usuarios m on m.id = v.motorista_id
                    left join verificacoes_universitarias vm on vm.usuario_id = m.id and vm.status = 'VERIFICADO'
                    left join faculdades vf on vf.id = vm.faculdade_id
                    left join cidades n on n.id = m.cidade_natal_id
                    where v.origem_cidade_id = :origemCidadeId
                      and v.destino_cidade_id = :destinoCidadeId
                      and v.status = 'PUBLICADA'
                      and v.partida_em >= :inicio
                      and v.partida_em < :fim
                      and v.partida_em > :agora
                      and $VAGAS_LIVRES > 0
                      and m.removido_em is null
                      $filtroDeExclusao
                      $filtroDeFaculdade
                    order by v.partida_em, v.id
                    """.trimIndent(),
                ).param("origemCidadeId", origemCidadeId)
                .param("destinoCidadeId", destinoCidadeId)
                .param("inicio", Timestamp.from(inicio))
                .param("fim", Timestamp.from(fim))
                .param("agora", Timestamp.from(agora))
        if (faculdadeVerificada != null) {
            consulta.param("faculdadeVerificada", faculdadeVerificada)
        }
        if (excluirDia != null) {
            consulta
                .param(
                    "excluirInicio",
                    Timestamp.from(HorarioDeBrasilia.paraInstante(excluirDia, LocalTime.MIDNIGHT)),
                ).param(
                    "excluirFim",
                    Timestamp.from(HorarioDeBrasilia.paraInstante(excluirDia.plusDays(1), LocalTime.MIDNIGHT)),
                )
        }
        return consulta
            .query { linha, _ -> paraViagemEncontrada(linha) }
            .list()
    }

    private fun paraViagemEncontrada(linha: ResultSet) =
        ViagemEncontrada(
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
            vagasLivres = linha.getInt("vagas_livres"),
            temDivisaoDeCustos = linha.getBoolean("tem_divisao_de_custos"),
            precoCentavos = linha.getInt("preco_centavos"),
            pontoDeEncontro = linha.getString("ponto_de_encontro"),
            pontoDeEncontroFixo = linha.getBoolean("ponto_de_encontro_fixo"),
            tipoConfirmacao = TipoConfirmacao.IMEDIATA,
            nomeDoMotorista = linha.getString("motorista_nome"),
            cursoDoMotorista = linha.getString("motorista_curso"),
            cidadeNatalDoMotorista =
                linha.getObject("natal_id")?.let {
                    CidadeResposta(
                        linha.getLong("natal_id"),
                        linha.getString("natal_nome"),
                        linha.getString("natal_uf"),
                    )
                },
            verificacaoUniversitariaDoMotorista =
                linha.getObject("verificacao_faculdade_id")?.let {
                    SeloUniversitario(
                        faculdadeId = linha.getLong("verificacao_faculdade_id"),
                        faculdadeNome = linha.getString("verificacao_faculdade_nome"),
                        faculdadeSigla = linha.getString("verificacao_faculdade_sigla"),
                        curso = linha.getString("verificacao_curso"),
                    )
                },
            tempoMedioRespostaMinutos =
                if (linha.getInt("viagens_realizadas_motorista") >= MINIMO_VIAGENS_PARA_SLA) {
                    SLA_RESPOSTA_PADRAO_MINUTOS
                } else {
                    null
                },
            motoristaId = linha.getLong("motorista_id"),
        )

    private companion object {
        const val VAGAS_LIVRES = VagasLivres.SQL
        const val MINIMO_VIAGENS_PARA_SLA = 2
        const val SLA_RESPOSTA_PADRAO_MINUTOS = 15
    }
}
