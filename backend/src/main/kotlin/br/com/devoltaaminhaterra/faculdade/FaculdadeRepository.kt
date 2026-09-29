package br.com.devoltaaminhaterra.faculdade

import br.com.devoltaaminhaterra.compartilhado.texto.BuscaSemAcento
import br.com.devoltaaminhaterra.compartilhado.texto.BuscaSemAcento.escaparLike
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class FaculdadeRepository(
    private val jdbcClient: JdbcClient,
) {
    /**
     * Faculdades com curso presencial na cidade (ou sediadas nela), das que têm mais cursos ali
     * para as que têm menos. Com `trecho`, filtra por nome ou sigla, sem diferenciar acento.
     */
    fun buscarPorCidade(
        cidadeId: Long,
        trecho: String,
        limite: Int,
    ): List<FaculdadeResposta> {
        val contem = "%" + escaparLike(BuscaSemAcento.normalizar(trecho)) + "%"
        return jdbcClient
            .sql(
                """
                select f.id, f.nome, f.sigla
                from faculdades_cidades fc
                join faculdades f on f.id = fc.faculdade_id
                where fc.cidade_id = :cidadeId
                  and (
                      ${BuscaSemAcento.normalizarNoBanco("f.nome")} like :contem
                      or ${BuscaSemAcento.normalizarNoBanco("coalesce(f.sigla, '')")} like :contem
                  )
                order by fc.cursos_presenciais desc, f.nome
                limit :limite
                """.trimIndent(),
            ).param("cidadeId", cidadeId)
            .param("contem", contem)
            .param("limite", limite)
            .query {
                linha,
                _,
                ->
                FaculdadeResposta(linha.getLong("id"), linha.getString("nome"), linha.getString("sigla"))
            }.list()
    }
}
