package br.com.devoltaaminhaterra.compartilhado.email

import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

@Entity
@Table(name = "emails_pendentes")
class EmailPendente(
    val destinatario: String,
    val assunto: String,
    val corpoHtml: String,
    var tentativas: Short = 0,
    var proximaTentativaEm: Instant,
    var criadoEm: Instant,
    var enviadoEm: Instant? = null,
    var ultimoErro: String? = null,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @Enumerated(EnumType.STRING)
    var status: StatusEmail = StatusEmail.PENDENTE
}

enum class StatusEmail {
    PENDENTE,
    ENVIADO,
    FALHOU,
}
