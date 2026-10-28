package br.com.devoltaaminhaterra.cidade

import br.com.devoltaaminhaterra.compartilhado.texto.BuscaSemAcento
import br.com.devoltaaminhaterra.compartilhado.texto.BuscaSemAcento.escaparLike
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository

@Repository
class CidadeRepository(
    private val jdbcClient: JdbcClient,
) {
    fun buscarPorId(id: Long): CidadeResposta? =
        jdbcClient
            .sql("select id, nome, uf from cidades where id = :id")
            .param("id", id)
            .query { linha, _ -> CidadeResposta(linha.getLong("id"), linha.getString("nome"), linha.getString("uf")) }
            .optional()
            .orElse(null)

    /** Coordenada da sede; `null` se a cidade não existe ou ainda não tem coordenada. */
    fun buscarCoordenada(id: Long): Coordenada? =
        jdbcClient
            .sql("select latitude, longitude from cidades where id = :id and latitude is not null")
            .param("id", id)
            .query { linha, _ -> Coordenada(linha.getDouble("latitude"), linha.getDouble("longitude")) }
            .optional()
            .orElse(null)

    /**
     * Autocompletar: cidades cujo nome contém o trecho, sem diferenciar acento, maiúscula,
     * hífen ou apóstrofo. Primeiro o nome exato, depois quem começa com o trecho, depois quem
     * tem uma palavra que começa com ele ("belo" acha Campo Belo) e por fim o resto.
     */
    fun buscarPorTrecho(
        trecho: String,
        limite: Int,
    ): List<CidadeResposta> {
        val busca = BuscaSemAcento.normalizar(trecho)
        val contem = "%" + escaparLike(busca) + "%"
        return jdbcClient
            .sql(
                """
                with normalizadas as (
                    select id, nome, uf, ${BuscaSemAcento.normalizarNoBanco("nome")} as nome_busca from cidades
                )
                select id, nome, uf
                from normalizadas
                where nome_busca like :contem
                order by
                    case
                        when nome_busca = :busca then 0
                        when nome_busca like :comeca then 1
                        when nome_busca like :palavraComeca then 2
                        else 3
                    end,
                    length(nome),
                    nome
                limit :limite
                """.trimIndent(),
            ).param("contem", contem)
            .param("busca", busca)
            .param("comeca", escaparLike(busca) + "%")
            .param("palavraComeca", "% " + escaparLike(busca) + "%")
            .param("limite", limite)
            .query { linha, _ -> CidadeResposta(linha.getLong("id"), linha.getString("nome"), linha.getString("uf")) }
            .list()
    }
}
