package br.com.devoltaaminhaterra.usuario

import org.springframework.jdbc.core.simple.JdbcClient
import org.springframework.stereotype.Repository
import java.sql.Timestamp
import java.time.Instant

/**
 * O que a exclusão de conta muda no banco, num lugar só. A linha do usuário fica, anonimizada, para
 * as reservas e viagens antigas continuarem no histórico de quem viajou junto, sem dados pessoais.
 */
@Repository
class ExclusaoDeContaRepository(
    private val jdbcClient: JdbcClient,
) {
    /**
     * Cancela as viagens que a pessoa ainda ia dirigir e as reservas confirmadas delas: ninguém fica
     * esperando uma carona de uma conta que não existe mais.
     */
    fun cancelarViagensFuturasDoMotorista(
        usuarioId: Long,
        agora: Instant,
    ) {
        val parametros = mapOf("id" to usuarioId, "agora" to Timestamp.from(agora))
        jdbcClient
            .sql(
                """
                update reservas set status = 'CANCELADA', atualizado_em = :agora
                where status = 'CONFIRMADA' and viagem_id in (
                    select id from viagens
                    where motorista_id = :id and status = 'PUBLICADA' and partida_em > :agora
                )
                """.trimIndent(),
            ).params(parametros)
            .update()
        jdbcClient
            .sql(
                """
                update viagens set status = 'CANCELADA', atualizado_em = :agora
                where motorista_id = :id and status = 'PUBLICADA' and partida_em > :agora
                """.trimIndent(),
            ).params(parametros)
            .update()
    }

    /** Libera as vagas que a pessoa tinha reservado em viagens que ainda não partiram. */
    fun cancelarReservasFuturasDoPassageiro(
        usuarioId: Long,
        agora: Instant,
    ) {
        jdbcClient
            .sql(
                """
                update reservas set status = 'CANCELADA', atualizado_em = :agora
                where passageiro_id = :id and status = 'CONFIRMADA' and viagem_id in (
                    select id from viagens where partida_em > :agora
                )
                """.trimIndent(),
            ).params(mapOf("id" to usuarioId, "agora" to Timestamp.from(agora)))
            .update()
    }

    /**
     * Apaga os e-mails ainda na fila para a pessoa, tanto no e-mail da conta quanto no e-mail
     * institucional da verificação. Precisa vir antes de apagar a verificação e anonimizar a conta.
     */
    fun apagarEmailsDaFila(usuarioId: Long) {
        jdbcClient
            .sql(
                """
                delete from emails_pendentes
                where destinatario = (select email from usuarios where id = :id)
                   or destinatario in (
                       select email_institucional from verificacoes_universitarias where usuario_id = :id
                   )
                """.trimIndent(),
            ).param("id", usuarioId)
            .update()
    }

    /**
     * Remove a verificação universitária (e-mail institucional, token e selo), para não manter dados
     * pessoais após a exclusão (LGPD) e liberar o e-mail institucional para uma conta nova.
     */
    fun apagarVerificacaoUniversitaria(usuarioId: Long) {
        jdbcClient
            .sql("delete from verificacoes_universitarias where usuario_id = :id")
            .param("id", usuarioId)
            .update()
    }

    /**
     * Apaga tudo o que identifica a pessoa. O e-mail vira um endereço que não existe, para liberar o
     * original para uma conta nova, e a senha deixa de valer.
     */
    fun anonimizar(
        usuarioId: Long,
        agora: Instant,
    ) {
        jdbcClient
            .sql(
                """
                update usuarios set
                    nome = 'Conta excluída',
                    email = 'excluida-' || id || '@conta-excluida.invalid',
                    senha_hash = 'conta-excluida',
                    whatsapp = null, foto_url = null, chave_pix = null, tipo_chave_pix = null, curso = null,
                    consumo_km_por_litro = null, cidade_natal_id = null, cidade_estudo_id = null,
                    veiculo_modelo = null, veiculo_cor = null, veiculo_placa = null,
                    removido_em = :agora, atualizado_em = :agora
                where id = :id
                """.trimIndent(),
            ).params(mapOf("id" to usuarioId, "agora" to Timestamp.from(agora)))
            .update()
    }

    /** Encerra as sessões da pessoa em todos os aparelhos; os atributos saem junto (on delete cascade). */
    fun encerrarSessoes(usuarioId: Long) {
        jdbcClient
            .sql("delete from spring_session where principal_name = :id")
            .param("id", usuarioId.toString())
            .update()
    }
}
