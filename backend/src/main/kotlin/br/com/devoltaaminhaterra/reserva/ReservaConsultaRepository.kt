package br.com.devoltaaminhaterra.reserva

import br.com.devoltaaminhaterra.viagem.VagasLivres
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.time.Instant

/** O que a reserva precisa ler da viagem e do passageiro, com a trava da viagem (RF07). */
@Repository
class ReservaConsultaRepository(
    private val jdbcClient: JdbcClient,
) {
    /**
     * Trava a linha da viagem até o fim da transação (`for update`) e devolve o que a reserva confere.
     * Quem disputa a mesma viagem espera aqui, em fila, e lê as vagas livres já com a reserva de quem
     * passou antes: é isso que impede duas pessoas de ficarem com a última vaga (RN05).
     *
     * As vagas livres são lidas depois da trava, numa consulta à parte: num `select ... for update`,
     * a subconsulta enxerga as reservas como estavam antes da espera.
     */
    fun travarViagem(viagemId: Long): ViagemParaReservar? {
        val viagem =
            jdbcClient
                .sql(
                    """
                    select v.motorista_id, v.status, v.partida_em, v.preco_centavos,
                           m.removido_em is not null as motorista_removido
                    from viagens v
                    join usuarios m on m.id = v.motorista_id
                    where v.id = :id
                    for update of v
                    """.trimIndent(),
                ).param("id", viagemId)
                .query { linha, _ ->
                    ViagemParaReservar(
                        motoristaId = linha.getLong("motorista_id"),
                        status = linha.getString("status"),
                        partidaEm = linha.getTimestamp("partida_em").toInstant(),
                        precoCentavos = linha.getInt("preco_centavos"),
                        motoristaRemovido = linha.getBoolean("motorista_removido"),
                        vagasLivres = 0,
                    )
                }.optional()
                .orElse(null) ?: return null
        return viagem.copy(vagasLivres = contarVagasLivres(viagemId))
    }

    private fun contarVagasLivres(viagemId: Long): Int =
        jdbcClient
            .sql("select ${VagasLivres.SQL} from viagens v where v.id = :id")
            .param("id", viagemId)
            .query(Int::class.java)
            .single()

    /** A reserva confirmada do passageiro na viagem; há no máximo uma (`uq_reservas_viagem_id_passageiro_id`). */
    fun buscarIdDaReservaConfirmada(
        viagemId: Long,
        passageiroId: Long,
    ): Long? =
        jdbcClient
            .sql(
                """
                select id from reservas
                where viagem_id = :viagemId and passageiro_id = :passageiroId and status = 'CONFIRMADA'
                """.trimIndent(),
            ).param("viagemId", viagemId)
            .param("passageiroId", passageiroId)
            .query(Long::class.java)
            .optional()
            .orElse(null)

    /**
     * Se o passageiro tem WhatsApp no perfil: é por onde o motorista vai falar com ele (RF08). Lê
     * direto da tabela; o número não sai daqui.
     */
    fun passageiroTemWhatsapp(passageiroId: Long): Boolean =
        jdbcClient
            .sql(
                """
                select count(*) > 0 from usuarios
                where id = :id and removido_em is null and nullif(trim(whatsapp), '') is not null
                """.trimIndent(),
            ).param("id", passageiroId)
            .query(Boolean::class.java)
            .single()
}

/** A viagem travada, com o que decide se a reserva cabe. */
data class ViagemParaReservar(
    val motoristaId: Long,
    val status: String,
    val partidaEm: Instant,
    val precoCentavos: Int,
    val motoristaRemovido: Boolean,
    val vagasLivres: Int,
)
