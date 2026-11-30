package br.com.devoltaaminhaterra.compartilhado.email

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

/**
 * Um e-mail na fila de saída. Quem gera o evento só grava aqui, na mesma transação; o
 * AgendadorDeEmails envia depois. Ao concluir o envio, marca `enviadoEm` e limpa o corpo
 * (que pode conter Pix, WhatsApp ou token de verificação — LGPD).
 */
@Entity
@Table(name = "emails_pendentes")
class EmailPendente(
    val destinatario: String,
    val assunto: String,
    var corpoHtml: String,
    var corpoTexto: String,
    var tentativas: Short = 0,
    var proximaTentativaEm: Instant,
    var criadoEm: Instant,
    var atualizadoEm: Instant,
    var ultimoErro: String? = null,
    var enviadoEm: Instant? = null,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @Enumerated(EnumType.STRING)
    var status: StatusEmail = StatusEmail.PENDENTE

    fun marcarComoEnviado(agora: Instant) {
        status = StatusEmail.ENVIADO
        enviadoEm = agora
        corpoHtml = ""
        corpoTexto = ""
        atualizadoEm = agora
    }
}

enum class StatusEmail {
    /** Na fila, esperando a próxima tentativa */
    PENDENTE,

    /** Enviado com sucesso (corpo limpo para LGPD e removido na limpeza periódica) */
    ENVIADO,

    /** Desistiu depois de todas as tentativas */
    FALHOU,

    /** Ficou velho demais na fila: um aviso de dias atrás confunde mais do que ajuda */
    DESCARTADO,
}
