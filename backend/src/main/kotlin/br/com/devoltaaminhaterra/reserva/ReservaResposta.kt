package br.com.devoltaaminhaterra.reserva

import br.com.devoltaaminhaterra.verificacao.SeloUniversitario
import br.com.devoltaaminhaterra.viagem.ViagemResposta
import java.time.Instant

/**
 * Reserva como o passageiro e o motorista da viagem veem. `valorTotalCentavos` é
 * vagas × valor por passageiro, 0 na carona gratuita.
 *
 * Os contatos só saem enquanto a reserva está confirmada: é ela que faz das duas pessoas
 * participantes da mesma viagem. Quem cancelou ou foi removido não deve continuar com o telefone
 * e o Pix do outro.
 */
data class ReservaResposta(
    val id: Long,
    val vagas: Int,
    val status: StatusReserva,
    val valorTotalCentavos: Int,
    val criadoEm: Instant,
    /** Quem reservou, com o WhatsApp para o motorista chamar */
    val passageiro: PassageiroResposta,
    /** WhatsApp e Pix do motorista para o passageiro; `null` se a reserva não está confirmada */
    val contatoDoMotorista: ContatoDoMotorista?,
    val viagem: ViagemResposta,
)

/** Passageiro como o motorista vê. `whatsapp` é `null` se a reserva não está confirmada. */
data class PassageiroResposta(
    val id: Long,
    val nome: String,
    val fotoUrl: String?,
    val whatsapp: String?,
    val verificacaoUniversitaria: SeloUniversitario?,
)

/**
 * Como pagar e falar com o motorista, já que tudo isso acontece fora do app. `chavePix` é `null`
 * na carona gratuita, que não tem o que pagar; os dois
 * podem vir `null` se o motorista apagou o dado do perfil depois de anunciar.
 */
data class ContatoDoMotorista(
    val whatsapp: String?,
    val chavePix: String?,
)

/** Um passageiro confirmado na lista que o motorista vê da própria viagem. */
data class PassageiroDaViagem(
    val reservaId: Long,
    val vagas: Int,
    val passageiro: PassageiroResposta,
)
