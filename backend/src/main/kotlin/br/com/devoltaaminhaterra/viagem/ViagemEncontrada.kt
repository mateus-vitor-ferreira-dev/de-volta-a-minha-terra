package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.cidade.CidadeResposta
import br.com.devoltaaminhaterra.verificacao.SeloUniversitario
import java.time.Instant

/**
 * Viagem na lista de resultados da busca (RF05). Só o que o cartão mostra: o motorista aparece
 * pelo nome, curso e cidade natal, os mesmos dados públicos dos detalhes; WhatsApp e Pix nunca
 * saem aqui (RN07).
 */
data class ViagemEncontrada(
    val id: Long,
    val origem: CidadeResposta,
    val destino: CidadeResposta,
    val partidaEm: Instant,
    val vagasLivres: Int,
    val temDivisaoDeCustos: Boolean,
    val precoCentavos: Int,
    /** Nulo nas viagens anunciadas antes de o campo existir */
    val pontoDeEncontro: String?,
    /** true = ponto fixo; false = combinável com o motorista */
    val pontoDeEncontroFixo: Boolean = true,
    val tipoConfirmacao: TipoConfirmacao = TipoConfirmacao.IMEDIATA,
    val nomeDoMotorista: String,
    /** Curso e cidade natal ajudam a escolher por afinidade sem abrir cada viagem */
    val cursoDoMotorista: String?,
    val cidadeNatalDoMotorista: CidadeResposta?,
    val verificacaoUniversitariaDoMotorista: SeloUniversitario?,
    /** Tempo médio estimado de resposta em minutos; `null` quando motorista novo sem histórico */
    val tempoMedioRespostaMinutos: Int? = null,
    /** Para a pessoa não ver a própria viagem entre as que pode reservar */
    val motoristaId: Long,
)
