package br.com.devoltaaminhaterra.compartilhado.email

import br.com.devoltaaminhaterra.compartilhado.tempo.HorarioDeBrasilia
import br.com.devoltaaminhaterra.reserva.ContatosDaReserva
import br.com.devoltaaminhaterra.reserva.ReservaConsultaRepository
import br.com.devoltaaminhaterra.viagem.ViagemConsultaRepository
import br.com.devoltaaminhaterra.viagem.ViagemResposta
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.Clock
import java.time.Instant
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Grava na fila os e-mails dos eventos de reserva e de viagem. Cada método roda na transação de quem
 * o chama: se a reserva ou o cancelamento não for gravado, o e-mail também não é.
 */
@Service
class NotificacaoService(
    private val emailPendenteRepository: EmailPendenteRepository,
    private val modelosDeEmail: ModelosDeEmail,
    private val reservaConsultaRepository: ReservaConsultaRepository,
    private val viagemConsultaRepository: ViagemConsultaRepository,
    private val relogio: Clock,
    @Value("\${app.url-publica}") private val urlPublica: String,
) {
    @Transactional
    fun reservaConfirmada(reservaId: Long) {
        val contatos = reservaConsultaRepository.buscarContatos(reservaId)
        val viagem = viagemConsultaRepository.buscarPorId(contatos.viagemId) ?: return
        val comuns = dadosDaViagem(viagem)

        enfileirar(
            destinatario = contatos.motoristaEmail,
            assunto =
                "Nova reserva: ${contatos.passageiroNome} reservou ${textoDasVagas(contatos.vagas)} " +
                    "na sua viagem ${viagem.origem.nome} → ${viagem.destino.nome}",
            modelo = ModeloDeEmail.NOVA_RESERVA,
            variaveis =
                comuns +
                    mapOf(
                        "motorista_nome" to contatos.motoristaNome,
                        "passageiro_nome" to contatos.passageiroNome,
                        "vagas" to textoDasVagas(contatos.vagas),
                    ),
        )

        val valorTotalCentavos = contatos.vagas * viagem.precoCentavos
        enfileirar(
            destinatario = contatos.passageiroEmail,
            assunto = "Reserva confirmada: ${viagem.origem.nome} → ${viagem.destino.nome} em ${comuns.getValue(
                "partida",
            )}",
            modelo = ModeloDeEmail.RESERVA_CONFIRMADA,
            variaveis =
                comuns +
                    mapOf(
                        "passageiro_nome" to contatos.passageiroNome,
                        "motorista_nome" to contatos.motoristaNome,
                        "valor_total" to
                            if (valorTotalCentavos > 0) formatarValor(valorTotalCentavos) else "Carona gratuita",
                        "chave_pix" to chavePix(viagem, contatos),
                        "whatsapp" to formatarWhatsapp(contatos.motoristaWhatsapp),
                        "whatsapp_link" to linkDoWhatsapp(contatos.motoristaWhatsapp),
                    ),
        )
    }

    @Transactional
    fun reservaCanceladaPeloPassageiro(reservaId: Long) {
        val contatos = reservaConsultaRepository.buscarContatos(reservaId)
        val viagem = viagemConsultaRepository.buscarPorId(contatos.viagemId) ?: return

        enfileirar(
            destinatario = contatos.motoristaEmail,
            assunto =
                "Reserva cancelada: ${contatos.passageiroNome} desistiu da viagem " +
                    "${viagem.origem.nome} → ${viagem.destino.nome}",
            modelo = ModeloDeEmail.CANCELAMENTO,
            variaveis =
                dadosDaViagem(viagem) +
                    mapOf(
                        "destinatario_nome" to contatos.motoristaNome,
                        "mensagem" to
                            "${contatos.passageiroNome} cancelou a reserva de ${textoDasVagas(contatos.vagas)} " +
                            "na sua viagem.",
                    ),
        )
    }

    @Transactional
    fun passageiroRemovido(reservaId: Long) {
        val contatos = reservaConsultaRepository.buscarContatos(reservaId)
        val viagem = viagemConsultaRepository.buscarPorId(contatos.viagemId) ?: return

        enfileirar(
            destinatario = contatos.passageiroEmail,
            assunto = "Você foi removido da viagem ${viagem.origem.nome} → ${viagem.destino.nome}",
            modelo = ModeloDeEmail.CANCELAMENTO,
            variaveis =
                dadosDaViagem(viagem) +
                    mapOf(
                        "destinatario_nome" to contatos.passageiroNome,
                        "mensagem" to "O motorista ${contatos.motoristaNome} removeu você desta viagem.",
                    ),
        )
    }

    @Transactional
    fun viagemCancelada(viagemId: Long) {
        val viagem = viagemConsultaRepository.buscarPorId(viagemId) ?: return
        val comuns = dadosDaViagem(viagem)

        reservaConsultaRepository.listarReservasConfirmadasParaNotificacao(viagemId).forEach { reserva ->
            enfileirar(
                destinatario = reserva.passageiroEmail,
                assunto = "Viagem cancelada: ${viagem.origem.nome} → ${viagem.destino.nome} em ${comuns.getValue(
                    "partida",
                )}",
                modelo = ModeloDeEmail.CANCELAMENTO,
                variaveis =
                    comuns +
                        mapOf(
                            "destinatario_nome" to reserva.passageiroNome,
                            "mensagem" to "O motorista ${viagem.motorista.nome} cancelou a viagem.",
                        ),
            )
        }
    }

    private fun enfileirar(
        destinatario: String,
        assunto: String,
        modelo: ModeloDeEmail,
        variaveis: Map<String, String>,
    ) {
        val agora = Instant.now(relogio)
        emailPendenteRepository.save(
            EmailPendente(
                destinatario = destinatario,
                assunto = assunto.take(TAMANHO_MAXIMO_ASSUNTO),
                corpoHtml = modelosDeEmail.renderizar(modelo, variaveis),
                corpoTexto = modelosDeEmail.renderizarTexto(modelo, variaveis),
                proximaTentativaEm = agora,
                criadoEm = agora,
                atualizadoEm = agora,
            ),
        )
    }

    private fun dadosDaViagem(viagem: ViagemResposta): Map<String, String> =
        mapOf(
            "origem" to viagem.origem.nome,
            "destino" to viagem.destino.nome,
            "partida" to FORMATO_DA_PARTIDA.format(viagem.partidaEm.atZone(HorarioDeBrasilia.FUSO)),
            "link" to "${urlPublica.trimEnd('/')}/viagens/${viagem.id}",
            // Viagem anunciada antes do campo não tem ponto de encontro
            "ponto_de_encontro" to (viagem.pontoDeEncontro ?: "a combinar pelo WhatsApp"),
        )

    private fun chavePix(
        viagem: ViagemResposta,
        contatos: ContatosDaReserva,
    ): String =
        when {
            !viagem.temDivisaoDeCustos -> "não se aplica (carona gratuita)"
            contatos.motoristaChavePix == null -> "não cadastrada no perfil do motorista"
            else -> contatos.motoristaChavePix
        }

    private fun formatarValor(centavos: Int): String =
        NumberFormat
            .getCurrencyInstance(Locale.forLanguageTag("pt-BR"))
            .format(BigDecimal.valueOf(centavos.toLong(), 2))

    private fun formatarWhatsapp(numero: String?): String {
        if (numero == null) return "não informado"
        val digitos = numero.filter(Char::isDigit)
        return when (digitos.length) {
            11 -> "(${digitos.substring(0, 2)}) ${digitos.substring(2, 7)}-${digitos.substring(7)}"
            10 -> "(${digitos.substring(0, 2)}) ${digitos.substring(2, 6)}-${digitos.substring(6)}"
            else -> numero
        }
    }

    private fun linkDoWhatsapp(numero: String?): String {
        val digitos = numero.orEmpty().filter(Char::isDigit)
        if (digitos.isEmpty()) return urlPublica
        val comPais = if (digitos.length <= 11) "55$digitos" else digitos
        return "https://wa.me/$comPais"
    }

    private fun textoDasVagas(vagas: Int): String = if (vagas == 1) "1 vaga" else "$vagas vagas"

    private companion object {
        const val TAMANHO_MAXIMO_ASSUNTO = 200
        val FORMATO_DA_PARTIDA: DateTimeFormatter =
            DateTimeFormatter.ofPattern("dd/MM/yyyy 'às' HH:mm", Locale.forLanguageTag("pt-BR"))
    }
}
