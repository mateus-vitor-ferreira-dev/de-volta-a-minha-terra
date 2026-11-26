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
 * AgendadorDeEmails envia depois. Enviado, ele sai da tabela: o corpo tem Pix e WhatsApp.
 */
@Entity
@Table(name = "emails_pendentes")
class EmailPendente(
    val destinatario: String,
    val assunto: String,
    val corpoHtml: String,
    val corpoTexto: String,
    var tentativas: Short = 0,
    var proximaTentativaEm: Instant,
    var criadoEm: Instant,
    var atualizadoEm: Instant,
    var ultimoErro: String? = null,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @Enumerated(EnumType.STRING)
    var status: StatusEmail = StatusEmail.PENDENTE
}

enum class StatusEmail {
    /** Na fila, esperando a próxima tentativa */
    PENDENTE,

    /** Desistiu depois de todas as tentativas */
    FALHOU,

    /** Ficou velho demais na fila: um aviso de dias atrás confunde mais do que ajuda */
    DESCARTADO,
}
