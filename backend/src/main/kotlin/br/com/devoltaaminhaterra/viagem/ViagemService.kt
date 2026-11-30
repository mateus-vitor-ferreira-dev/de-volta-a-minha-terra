package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.compartilhado.erro.ErroDeNegocio
import br.com.devoltaaminhaterra.compartilhado.tempo.HorarioDeBrasilia
import br.com.devoltaaminhaterra.usuario.PlacaVeiculo
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Instant

@Service
class ViagemService(
    private val viagemRepository: ViagemRepository,
    private val viagemConsultaRepository: ViagemConsultaRepository,
    private val relogio: Clock,
) {
    /**
     * RF03, RN02 e RN04: publica a viagem única do motorista logado.
     *
     * Primeiro os campos (respondem 400 com a mensagem de cada um); depois a chave Pix e o WhatsApp,
     * que são do perfil e não do formulário (422 CHAVE_PIX_OBRIGATORIA e WHATSAPP_OBRIGATORIO, para o
     * front levar ao perfil).
     */
    @Transactional
    fun anunciar(
        motoristaId: Long,
        entrada: AnunciarViagemEntrada,
    ): ViagemResposta {
        val agora = Instant.now(relogio)
        val origemCidadeId = entrada.origemCidadeId!!
        val destinoCidadeId = entrada.destinoCidadeId!!
        val data = entrada.data!!
        val partidaEm = HorarioDeBrasilia.paraInstante(data, entrada.hora!!)
        val temDivisaoDeCustos = entrada.temDivisaoDeCustos!!
        val precoCentavos = if (temDivisaoDeCustos) entrada.precoCentavos else 0

        val erros = mutableMapOf<String, String>()
        val cidadesExistentes = viagemConsultaRepository.buscarCidadesExistentes(setOf(origemCidadeId, destinoCidadeId))
        if (origemCidadeId !in cidadesExistentes) erros["origemCidadeId"] = "Cidade de origem não encontrada"
        if (destinoCidadeId !in cidadesExistentes) erros["destinoCidadeId"] = "Cidade de destino não encontrada"
        if (origemCidadeId == destinoCidadeId) erros["destinoCidadeId"] = "O destino precisa ser diferente da origem"
        if (!partidaEm.isAfter(agora)) {
            // Data de outro dia já passou: o erro é da data. Hoje, com hora que já passou: é da hora
            if (data.isBefore(HorarioDeBrasilia.hoje(agora))) {
                erros["data"] = "Escolha uma data a partir de hoje"
            } else {
                erros["hora"] = "Escolha um horário que ainda não passou"
            }
        }
        // RN02: com divisão de custos, o valor por passageiro é obrigatório
        if (temDivisaoDeCustos && (precoCentavos == null || precoCentavos <= 0)) {
            erros["precoCentavos"] = "Informe o valor por passageiro"
        } else if (precoCentavos != null && precoCentavos > PRECO_MAXIMO_CENTAVOS) {
            erros["precoCentavos"] = "O valor por passageiro pode ser no máximo R$ 1.000,00"
        }
        val veiculoModelo = entrada.veiculoModelo?.trim()?.ifEmpty { null }
        val veiculoCor = entrada.veiculoCor?.trim()?.ifEmpty { null }
        val placaBruta = entrada.veiculoPlaca?.trim()?.ifEmpty { null }
        val veiculoPlaca =
            if (placaBruta != null) {
                PlacaVeiculo.normalizar(placaBruta).also {
                    if (it == null) erros["veiculoPlaca"] = PlacaVeiculo.MENSAGEM_DE_ERRO
                }
            } else {
                null
            }
        if (erros.isNotEmpty()) {
            throw ErroDeNegocio(HttpStatus.BAD_REQUEST, "DADOS_INVALIDOS", "Confira os campos destacados", erros)
        }

        if (temDivisaoDeCustos && !viagemConsultaRepository.motoristaTemChavePix(motoristaId)) {
            throw ErroDeNegocio(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "CHAVE_PIX_OBRIGATORIA",
                "Cadastre sua chave Pix no perfil para anunciar com divisão de custos",
            )
        }

        // Depois de reservar, o passageiro chama o motorista no WhatsApp: sem ele, não há com quem combinar
        if (!viagemConsultaRepository.motoristaTemWhatsapp(motoristaId)) {
            throw ErroDeNegocio(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "WHATSAPP_OBRIGATORIO",
                "Cadastre seu WhatsApp no perfil para os passageiros combinarem a viagem com você",
            )
        }

        if (entrada.salvarVeiculoNoPerfil &&
            (veiculoModelo != null || veiculoCor != null || veiculoPlaca != null)
        ) {
            viagemConsultaRepository.atualizarVeiculoPadraoDoMotorista(
                motoristaId = motoristaId,
                modelo = veiculoModelo,
                cor = veiculoCor,
                placa = veiculoPlaca,
                agora = agora,
            )
        }

        val viagem =
            viagemRepository.saveAndFlush(
                Viagem(
                    motoristaId = motoristaId,
                    origemCidadeId = origemCidadeId,
                    destinoCidadeId = destinoCidadeId,
                    partidaEm = partidaEm,
                    vagasTotal = entrada.vagasTotal!!.toShort(),
                    temDivisaoDeCustos = temDivisaoDeCustos,
                    precoCentavos = precoCentavos!!,
                    pontoDeEncontro = entrada.pontoDeEncontro!!.trim(),
                    criadoEm = agora,
                    atualizadoEm = agora,
                    pontoDeEncontroFixo = entrada.pontoDeEncontroFixo,
                    veiculoModelo = veiculoModelo,
                    veiculoCor = veiculoCor,
                    veiculoPlaca = veiculoPlaca,
                ),
            )
        return buscarPorId(viagem.id!!)
    }

    /** Detalhes públicos da viagem (RF06), sem WhatsApp nem Pix (RN07). */
    @Transactional(readOnly = true)
    fun buscarPorId(id: Long): ViagemResposta =
        viagemConsultaRepository.buscarPorId(id)
            ?: throw ErroDeNegocio(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", "Viagem não encontrada")

    @Transactional(readOnly = true)
    fun listarMinhasViagens(motoristaId: Long): List<ViagemResposta> =
        viagemConsultaRepository.listarFuturasDoMotorista(motoristaId, Instant.now(relogio))

    private companion object {
        /** Teto contra erro de digitação (R$ 1.000,00). A divisão justa de um trecho fica bem abaixo. */
        const val PRECO_MAXIMO_CENTAVOS = 100_000
    }
}
