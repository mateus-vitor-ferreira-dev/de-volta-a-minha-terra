package br.com.devoltaaminhaterra.reserva

import br.com.devoltaaminhaterra.verificacao.SeloUniversitario
import br.com.devoltaaminhaterra.viagem.VagasLivres
import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.Timestamp
import java.time.Instant

/** O que a reserva e os cancelamentos precisam ler e mudar na viagem e no passageiro, com a trava da viagem. */
@Repository
class ReservaConsultaRepository(
    private val jdbcClient: JdbcClient,
) {
    /**
     * Trava a linha da viagem até o fim da transação (`for update`) e devolve o que a reserva confere.
     * Quem disputa a mesma viagem espera aqui, em fila, e lê as vagas livres já com a reserva de quem
     * passou antes: é isso que impede duas pessoas de ficarem com a última vaga. O cancelamento da
     * viagem passa pela mesma trava, para nenhuma reserva entrar enquanto ela é cancelada.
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

    /** Se o motorista já removeu este passageiro da viagem: quem foi removido não volta sozinho. */
    fun passageiroFoiRemovido(
        viagemId: Long,
        passageiroId: Long,
    ): Boolean =
        jdbcClient
            .sql(
                """
                select count(*) > 0 from reservas
                where viagem_id = :viagemId and passageiro_id = :passageiroId and status = 'REMOVIDA'
                """.trimIndent(),
            ).param("viagemId", viagemId)
            .param("passageiroId", passageiroId)
            .query(Boolean::class.java)
            .single()

    /**
     * Reservas do passageiro em viagens que ainda não partiram, da mais próxima à mais distante.
     * Entram também as canceladas e removidas: é pela lista que a pessoa fica sabendo que a viagem
     * foi cancelada ou que o motorista a tirou dela.
     */
    fun listarIdsDasReservasFuturas(
        passageiroId: Long,
        agora: Instant,
    ): List<Long> =
        jdbcClient
            .sql(
                """
                select r.id from reservas r
                join viagens v on v.id = r.viagem_id
                where r.passageiro_id = :passageiroId and v.partida_em > :agora
                order by v.partida_em, r.id
                """.trimIndent(),
            ).param("passageiroId", passageiroId)
            .param("agora", Timestamp.from(agora))
            .query(Long::class.java)
            .list()
            .filterNotNull()

    /** Cancela a viagem e todas as reservas confirmadas dela, que deixam de ocupar vaga. */
    fun cancelarViagemEReservas(
        viagemId: Long,
        agora: Instant,
    ) {
        val quando = Timestamp.from(agora)
        jdbcClient
            .sql("update viagens set status = 'CANCELADA', atualizado_em = :agora where id = :id")
            .param("agora", quando)
            .param("id", viagemId)
            .update()
        jdbcClient
            .sql(
                """
                update reservas set status = 'CANCELADA', atualizado_em = :agora
                where viagem_id = :id and status = 'CONFIRMADA'
                """.trimIndent(),
            ).param("agora", quando)
            .param("id", viagemId)
            .update()
    }

    /**
     * Os dados de contato da reserva: quem reservou e como pagar e falar com o motorista, já que
     * pagamento e conversa acontecem fora do app. Quem chama decide se pode mostrar: contato só vai
     * para quem participa da viagem. Campo em branco do perfil sai como `null`.
     */
    fun buscarContatos(reservaId: Long): ContatosDaReserva =
        jdbcClient
            .sql(
                """
                select r.viagem_id, r.vagas, p.id as passageiro_id, p.nome as passageiro_nome,
                       p.email as passageiro_email,
                       nullif(trim(p.foto_url), '') as passageiro_foto_url,
                       nullif(trim(p.whatsapp), '') as passageiro_whatsapp,
                       pf.id as passageiro_faculdade_id, pf.nome as passageiro_faculdade_nome,
                       pf.sigla as passageiro_faculdade_sigla, pv.curso as passageiro_verificacao_curso,
                       m.nome as motorista_nome, m.email as motorista_email,
                       nullif(trim(m.whatsapp), '') as motorista_whatsapp,
                       case when v.tem_divisao_de_custos then nullif(trim(m.chave_pix), '') end as motorista_chave_pix
                from reservas r
                join viagens v on v.id = r.viagem_id
                join usuarios p on p.id = r.passageiro_id
                left join verificacoes_universitarias pv on pv.usuario_id = p.id and pv.status = 'VERIFICADO'
                left join faculdades pf on pf.id = pv.faculdade_id
                join usuarios m on m.id = v.motorista_id
                where r.id = :id
                """.trimIndent(),
            ).param("id", reservaId)
            .query { linha, _ ->
                ContatosDaReserva(
                    viagemId = linha.getLong("viagem_id"),
                    vagas = linha.getInt("vagas"),
                    passageiroId = linha.getLong("passageiro_id"),
                    passageiroNome = linha.getString("passageiro_nome"),
                    passageiroEmail = linha.getString("passageiro_email"),
                    passageiroFotoUrl = linha.getString("passageiro_foto_url"),
                    passageiroWhatsapp = linha.getString("passageiro_whatsapp"),
                    passageiroVerificacaoUniversitaria =
                        linha.getObject("passageiro_faculdade_id")?.let {
                            SeloUniversitario(
                                faculdadeId = linha.getLong("passageiro_faculdade_id"),
                                faculdadeNome = linha.getString("passageiro_faculdade_nome"),
                                faculdadeSigla = linha.getString("passageiro_faculdade_sigla"),
                                curso = linha.getString("passageiro_verificacao_curso"),
                            )
                        },
                    motoristaNome = linha.getString("motorista_nome"),
                    motoristaEmail = linha.getString("motorista_email"),
                    motoristaWhatsapp = linha.getString("motorista_whatsapp"),
                    motoristaChavePix = linha.getString("motorista_chave_pix"),
                )
            }.single()

    /** Passageiros confirmados da viagem, na ordem em que reservaram, para o motorista saber quem vai. */
    fun listarPassageirosConfirmados(viagemId: Long): List<PassageiroDaViagem> =
        jdbcClient
            .sql(
                """
                select r.id as reserva_id, r.vagas, p.id, p.nome,
                       nullif(trim(p.foto_url), '') as foto_url,
                       nullif(trim(p.whatsapp), '') as whatsapp,
                       f.id as faculdade_id, f.nome as faculdade_nome, f.sigla as faculdade_sigla,
                       v.curso as verificacao_curso
                from reservas r
                join usuarios p on p.id = r.passageiro_id
                left join verificacoes_universitarias v on v.usuario_id = p.id and v.status = 'VERIFICADO'
                left join faculdades f on f.id = v.faculdade_id
                where r.viagem_id = :viagemId and r.status = 'CONFIRMADA'
                order by r.criado_em, r.id
                """.trimIndent(),
            ).param("viagemId", viagemId)
            .query { linha, _ ->
                PassageiroDaViagem(
                    reservaId = linha.getLong("reserva_id"),
                    vagas = linha.getInt("vagas"),
                    passageiro =
                        PassageiroResposta(
                            id = linha.getLong("id"),
                            nome = linha.getString("nome"),
                            fotoUrl = linha.getString("foto_url"),
                            whatsapp = linha.getString("whatsapp"),
                            verificacaoUniversitaria =
                                linha.getObject("faculdade_id")?.let {
                                    SeloUniversitario(
                                        faculdadeId = linha.getLong("faculdade_id"),
                                        faculdadeNome = linha.getString("faculdade_nome"),
                                        faculdadeSigla = linha.getString("faculdade_sigla"),
                                        curso = linha.getString("verificacao_curso"),
                                    )
                                },
                        ),
                )
            }.list()

    /** Os passageiros confirmados com o e-mail, para avisar cada um quando a viagem é cancelada. */
    fun listarReservasConfirmadasParaNotificacao(viagemId: Long): List<ReservaParaNotificacao> =
        jdbcClient
            .sql(
                """
                select r.id, r.vagas, p.nome as passageiro_nome, p.email as passageiro_email
                from reservas r
                join usuarios p on p.id = r.passageiro_id
                where r.viagem_id = :viagemId and r.status = 'CONFIRMADA'
                order by r.id
                """.trimIndent(),
            ).param("viagemId", viagemId)
            .query { linha, _ ->
                ReservaParaNotificacao(
                    reservaId = linha.getLong("id"),
                    vagas = linha.getInt("vagas"),
                    passageiroNome = linha.getString("passageiro_nome"),
                    passageiroEmail = linha.getString("passageiro_email"),
                )
            }.list()
}

/** Contatos das duas pontas de uma reserva, antes de decidir o que mostrar. */
data class ContatosDaReserva(
    val viagemId: Long,
    val vagas: Int,
    val passageiroId: Long,
    val passageiroNome: String,
    val passageiroEmail: String,
    val passageiroFotoUrl: String?,
    val passageiroWhatsapp: String?,
    val passageiroVerificacaoUniversitaria: SeloUniversitario?,
    val motoristaNome: String,
    val motoristaEmail: String,
    val motoristaWhatsapp: String?,
    val motoristaChavePix: String?,
)

/** Dados de quem deve receber o aviso de viagem cancelada. */
data class ReservaParaNotificacao(
    val reservaId: Long,
    val vagas: Int,
    val passageiroNome: String,
    val passageiroEmail: String,
)

/** A viagem travada, com o que decide se a reserva cabe. */
data class ViagemParaReservar(
    val motoristaId: Long,
    val status: String,
    val partidaEm: Instant,
    val precoCentavos: Int,
    val motoristaRemovido: Boolean,
    val vagasLivres: Int,
)
