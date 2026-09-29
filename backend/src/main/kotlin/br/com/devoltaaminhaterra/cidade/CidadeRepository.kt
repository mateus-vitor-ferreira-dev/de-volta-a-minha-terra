package br.com.devoltaaminhaterra.cidade

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.text.Normalizer

@Repository
class CidadeRepository(
    private val jdbcClient: JdbcClient,
) {
    /**
     * Autocompletar: cidades cujo nome contém o trecho, sem diferenciar acento, maiúscula,
     * hífen ou apóstrofo. Primeiro o nome exato, depois quem começa com o trecho, depois quem
     * tem uma palavra que começa com ele ("belo" acha Campo Belo) e por fim o resto.
     */
    fun buscarPorTrecho(
        trecho: String,
        limite: Int,
    ): List<CidadeResposta> {
        val busca = normalizarParaBusca(trecho)
        val contem = "%" + escaparLike(busca) + "%"
        return jdbcClient
            .sql(
                """
                with normalizadas as (
                    select id, nome, uf, $NOME_NORMALIZADO as nome_busca from cidades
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

    private companion object {
        // Mesma normalização de normalizarParaBusca, no banco. translate() apaga o apóstrofo (sem par).
        const val NOME_NORMALIZADO = "translate(lower(nome), 'áâãàçéêíóôõúü-''', 'aaaaceeiooouu ')"

        fun escaparLike(texto: String) = texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
    }
}

/** Minúsculas, sem acento, hífen vira espaço, sem apóstrofo e sem espaços repetidos. */
fun normalizarParaBusca(texto: String): String =
    Normalizer
        .normalize(texto.lowercase(), Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .replace('-', ' ')
        .replace("'", "")
        .replace(Regex("\\s+"), " ")
        .trim()
