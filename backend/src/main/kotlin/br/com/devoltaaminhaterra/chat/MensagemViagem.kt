package br.com.devoltaaminhaterra.chat

import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

/** Mensagem enviada no chat interno de uma viagem (RF17). */
@Entity
@Table(name = "mensagens_viagem")
class MensagemViagem(
    val viagemId: Long,
    val autorId: Long,
    val conteudo: String,
    val criadoEm: Instant,
    val atualizadoEm: Instant,
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
}
