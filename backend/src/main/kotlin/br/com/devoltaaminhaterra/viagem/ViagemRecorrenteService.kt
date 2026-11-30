package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.cidade.CidadeRepository
import br.com.devoltaaminhaterra.cidade.CidadeResposta
import br.com.devoltaaminhaterra.compartilhado.email.NotificacaoService
import br.com.devoltaaminhaterra.compartilhado.erro.ErroDeNegocio
import br.com.devoltaaminhaterra.compartilhado.tempo.HorarioDeBrasilia
import br.com.devoltaaminhaterra.reserva.Reserva
import br.com.devoltaaminhaterra.reserva.ReservaConsultaRepository
import br.com.devoltaaminhaterra.reserva.ReservaRepository
import br.com.devoltaaminhaterra.reserva.StatusReserva
import br.com.devoltaaminhaterra.usuario.PlacaVeiculo
import br.com.devoltaaminhaterra.usuario.UsuarioRepository
import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

/**
 * Gerencia viagens recorrentes (RF04) e vagas cativas (RF14).
 * Mantém 4 semanas de ocorrências geradas em `viagens` e aloca automaticamente as vagas cativas
 * ativas em cada nova ocorrência gerada.
 */
@Service
class ViagemRecorrenteService(
    private val viagemRecorrenteRepository: ViagemRecorrenteRepository,
    private val vagaCativaRepository: VagaCativaRepository,
    private val viagemRepository: ViagemRepository,
    private val viagemConsultaRepository: ViagemConsultaRepository,
    private val reservaRepository: ReservaRepository,
    private val reservaConsultaRepository: ReservaConsultaRepository,
    private val usuarioRepository: UsuarioRepository,
    private val cidadeRepository: CidadeRepository,
    private val notificacaoService: NotificacaoService,
    private val relogio: Clock,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    /**
     * RF04: Anuncia uma viagem recorrente e já gera as ocorrências das próximas 4 semanas.
     */
    @Transactional
    fun anunciar(
        motoristaId: Long,
        entrada: AnunciarViagemRecorrenteEntrada,
    ): ViagemRecorrenteResposta {
        val agora = Instant.now(relogio)
        val origemCidadeId = entrada.origemCidadeId!!
        val destinoCidadeId = entrada.destinoCidadeId!!
        val temDivisaoDeCustos = entrada.temDivisaoDeCustos!!
        val precoCentavos = if (temDivisaoDeCustos) (entrada.precoCentavos ?: 0) else 0

        val erros = mutableMapOf<String, String>()
        val cidadesExistentes = viagemConsultaRepository.buscarCidadesExistentes(setOf(origemCidadeId, destinoCidadeId))
        if (origemCidadeId !in cidadesExistentes) erros["origemCidadeId"] = "Cidade de origem não encontrada"
        if (destinoCidadeId !in cidadesExistentes) erros["destinoCidadeId"] = "Cidade de destino não encontrada"
        if (origemCidadeId == destinoCidadeId) erros["destinoCidadeId"] = "O destino precisa ser diferente da origem"

        val hoje = HorarioDeBrasilia.hoje(agora)
        val dataInicio = entrada.dataInicio ?: hoje
        if (dataInicio.isBefore(hoje)) erros["dataInicio"] = "A primeira viagem não pode ser no passado"
        val diaDaSemana = entrada.dataInicio?.dayOfWeek?.value ?: entrada.diaDaSemana!!

        if (temDivisaoDeCustos && precoCentavos <= 0) {
            erros["precoCentavos"] = "Informe o valor por passageiro"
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
            throw ErroDeNegocio(HttpStatus.BAD_REQUEST, "DADOS_INVALIDOS", "Dados inválidos", erros)
        }

        val motorista =
            usuarioRepository.buscarAtivoPorId(motoristaId)
                ?: throw ErroDeNegocio(HttpStatus.UNAUTHORIZED, "NAO_AUTENTICADO", "Faça login para continuar")

        if (motorista.whatsapp.isNullOrBlank()) {
            throw ErroDeNegocio(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "WHATSAPP_OBRIGATORIO",
                "Cadastre seu WhatsApp no perfil antes de anunciar",
            )
        }
        if (temDivisaoDeCustos && motorista.chavePix.isNullOrBlank()) {
            throw ErroDeNegocio(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "CHAVE_PIX_OBRIGATORIA",
                "Cadastre sua chave Pix no perfil para anunciar com divisão de custos",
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

        val recorrente =
            viagemRecorrenteRepository.save(
                ViagemRecorrente(
                    motoristaId = motoristaId,
                    origemCidadeId = origemCidadeId,
                    destinoCidadeId = destinoCidadeId,
                    diaDaSemana = diaDaSemana,
                    dataInicio = dataInicio,
                    horarioSaida = entrada.horarioSaida!!,
                    frequencia = entrada.frequencia!!,
                    vagasTotal = entrada.vagasTotal!!.toShort(),
                    temDivisaoDeCustos = temDivisaoDeCustos,
                    precoCentavos = precoCentavos,
                    pontoDeEncontro = entrada.pontoDeEncontro!!.trim(),
                    criadoEm = agora,
                    atualizadoEm = agora,
                    pontoDeEncontroFixo = entrada.pontoDeEncontroFixo,
                    veiculoModelo = veiculoModelo,
                    veiculoCor = veiculoCor,
                    veiculoPlaca = veiculoPlaca,
                ),
            )

        gerarOcorrenciasEVagasCativas(recorrente)
        return paraResposta(recorrente)
    }

    @Transactional(readOnly = true)
    fun listarMinhasViagensRecorrentes(motoristaId: Long): List<ViagemRecorrenteResposta> =
        viagemRecorrenteRepository.findByMotoristaIdOrderByCriadoEmDesc(motoristaId).map { paraResposta(it) }

    @Transactional(readOnly = true)
    fun buscarPorId(id: Long): ViagemRecorrenteResposta {
        val recorrente =
            viagemRecorrenteRepository
                .findById(id)
                .orElseThrow {
                    ErroDeNegocio(
                        HttpStatus.NOT_FOUND,
                        "NAO_ENCONTRADO",
                        "Viagem recorrente não encontrada",
                    )
                }
        return paraResposta(recorrente)
    }

    @Transactional
    fun encerrar(
        id: Long,
        motoristaId: Long,
    ): ViagemRecorrenteResposta {
        val recorrente =
            viagemRecorrenteRepository
                .findById(id)
                .orElseThrow {
                    ErroDeNegocio(
                        HttpStatus.NOT_FOUND,
                        "NAO_ENCONTRADO",
                        "Viagem recorrente não encontrada",
                    )
                }

        if (recorrente.motoristaId != motoristaId) {
            throw ErroDeNegocio(
                HttpStatus.FORBIDDEN,
                "ACESSO_NEGADO",
                "Você não pode encerrar a viagem recorrente de outro usuário",
            )
        }

        recorrente.status = StatusViagemRecorrente.ENCERRADA
        recorrente.atualizadoEm = Instant.now(relogio)
        return paraResposta(recorrente)
    }

    /**
     * RF14: Fixa uma vaga cativa para o passageiro logado na viagem recorrente.
     * Aloca a reserva nas ocorrências futuras já publicadas e agenda para as próximas.
     */
    @Transactional
    fun fixarVagaCativa(
        viagemRecorrenteId: Long,
        passageiroId: Long,
        entrada: FixarVagaCativaEntrada,
    ): VagaCativaResposta {
        val agora = Instant.now(relogio)
        val recorrente =
            viagemRecorrenteRepository
                .findById(viagemRecorrenteId)
                .orElseThrow {
                    ErroDeNegocio(
                        HttpStatus.NOT_FOUND,
                        "NAO_ENCONTRADO",
                        "Viagem recorrente não encontrada",
                    )
                }

        if (recorrente.motoristaId == passageiroId) {
            throw ErroDeNegocio(HttpStatus.CONFLICT, "VIAGEM_PROPRIA", "Você é o motorista desta viagem")
        }
        if (recorrente.status != StatusViagemRecorrente.ATIVA) {
            throw ErroDeNegocio(HttpStatus.CONFLICT, "VIAGEM_ENCERRADA", "Esta viagem recorrente já foi encerrada")
        }

        val passageiro =
            usuarioRepository.buscarAtivoPorId(passageiroId)
                ?: throw ErroDeNegocio(HttpStatus.UNAUTHORIZED, "NAO_AUTENTICADO", "Faça login para continuar")

        if (passageiro.whatsapp.isNullOrBlank()) {
            throw ErroDeNegocio(
                HttpStatus.UNPROCESSABLE_ENTITY,
                "WHATSAPP_OBRIGATORIO",
                "Cadastre seu WhatsApp no perfil antes de fixar uma vaga cativa",
            )
        }

        if (vagaCativaRepository.existsByViagemRecorrenteIdAndPassageiroIdAndStatus(
                viagemRecorrenteId,
                passageiroId,
                StatusVagaCativa.ATIVA,
            )
        ) {
            throw ErroDeNegocio(
                HttpStatus.CONFLICT,
                "VAGA_CATIVA_EXISTENTE",
                "Você já possui uma vaga cativa nesta viagem recorrente",
            )
        }

        val vagas = entrada.vagas ?: 1
        if (vagas > recorrente.vagasTotal) {
            throw ErroDeNegocio(
                HttpStatus.BAD_REQUEST,
                "VAGAS_INVALIDAS",
                "Quantidade de vagas excede o total da viagem",
            )
        }

        val cativa =
            vagaCativaRepository.save(
                VagaCativa(
                    viagemRecorrenteId = viagemRecorrenteId,
                    passageiroId = passageiroId,
                    vagas = vagas,
                    criadoEm = agora,
                    atualizadoEm = agora,
                ),
            )

        // Aloca nas viagens futuras já publicadas
        val ocorrencias =
            viagemRepository.findByViagemRecorrenteIdAndPartidaEmAfterAndStatus(
                viagemRecorrenteId,
                agora,
                StatusViagem.PUBLICADA,
            )

        for (viagem in ocorrencias) {
            alocarReservaSePossivel(viagem, passageiroId, vagas, agora)
        }

        return paraResposta(cativa, recorrente)
    }

    @Transactional
    fun cancelarVagaCativa(
        id: Long,
        passageiroId: Long,
    ): VagaCativaResposta {
        val cativa =
            vagaCativaRepository
                .findById(id)
                .orElseThrow { ErroDeNegocio(HttpStatus.NOT_FOUND, "NAO_ENCONTRADO", "Vaga cativa não encontrada") }

        if (cativa.passageiroId != passageiroId) {
            throw ErroDeNegocio(
                HttpStatus.FORBIDDEN,
                "ACESSO_NEGADO",
                "Você não pode cancelar a vaga cativa de outro passageiro",
            )
        }

        cativa.status = StatusVagaCativa.CANCELADA
        cativa.atualizadoEm = Instant.now(relogio)
        val recorrente = viagemRecorrenteRepository.findById(cativa.viagemRecorrenteId).orElse(null)
        return paraResposta(cativa, recorrente)
    }

    @Transactional(readOnly = true)
    fun listarMinhasVagasCativas(passageiroId: Long): List<VagaCativaResposta> =
        vagaCativaRepository.findByPassageiroIdOrderByCriadoEmDesc(passageiroId).map { cativa ->
            val recorrente = viagemRecorrenteRepository.findById(cativa.viagemRecorrenteId).orElse(null)
            paraResposta(cativa, recorrente)
        }

    /**
     * Job diário (RN04): mantém 4 semanas de ocorrências à frente para cada viagem recorrente ativa,
     * e já efetiva as vagas cativas das viagens geradas.
     */
    @Scheduled(cron = "\${app.recorrencia.cron:0 0 3 * * *}", zone = "America/Sao_Paulo")
    @Transactional
    fun sincronizarOcorrencias() {
        val ativas = viagemRecorrenteRepository.findByStatus(StatusViagemRecorrente.ATIVA)
        for (recorrente in ativas) {
            try {
                gerarOcorrenciasEVagasCativas(recorrente)
            } catch (ex: Exception) {
                log.error("Erro ao sincronizar ocorrências da viagem recorrente ${recorrente.id}", ex)
            }
        }
    }

    @Transactional
    fun gerarOcorrenciasEVagasCativas(recorrente: ViagemRecorrente) {
        if (recorrente.status != StatusViagemRecorrente.ATIVA) return
        val agora = Instant.now(relogio)
        val datas =
            calcularProximasDatas(
                diaDaSemana = recorrente.diaDaSemana,
                horarioSaida = recorrente.horarioSaida,
                frequencia = recorrente.frequencia,
                dataInicio = recorrente.dataInicio,
                agora = agora,
            )

        val cativas =
            vagaCativaRepository.findByViagemRecorrenteIdAndStatus(
                recorrente.id!!,
                StatusVagaCativa.ATIVA,
            )

        for (partidaEm in datas) {
            val viagem =
                if (!viagemRepository.existsByViagemRecorrenteIdAndPartidaEm(recorrente.id!!, partidaEm)) {
                    viagemRepository.save(
                        Viagem(
                            motoristaId = recorrente.motoristaId,
                            origemCidadeId = recorrente.origemCidadeId,
                            destinoCidadeId = recorrente.destinoCidadeId,
                            partidaEm = partidaEm,
                            vagasTotal = recorrente.vagasTotal,
                            temDivisaoDeCustos = recorrente.temDivisaoDeCustos,
                            precoCentavos = recorrente.precoCentavos,
                            pontoDeEncontro = recorrente.pontoDeEncontro,
                            criadoEm = agora,
                            atualizadoEm = agora,
                            viagemRecorrenteId = recorrente.id,
                            pontoDeEncontroFixo = recorrente.pontoDeEncontroFixo,
                            veiculoModelo = recorrente.veiculoModelo,
                            veiculoCor = recorrente.veiculoCor,
                            veiculoPlaca = recorrente.veiculoPlaca,
                        ),
                    )
                } else {
                    viagemRepository
                        .findByViagemRecorrenteIdAndPartidaEmAfterAndStatus(
                            recorrente.id!!,
                            partidaEm.minusSeconds(1),
                            StatusViagem.PUBLICADA,
                        ).firstOrNull { it.partidaEm == partidaEm }
                }

            if (viagem != null && viagem.status == StatusViagem.PUBLICADA) {
                for (cativa in cativas) {
                    alocarReservaSePossivel(viagem, cativa.passageiroId, cativa.vagas, agora)
                }
            }
        }
    }

    fun calcularProximasDatas(
        diaDaSemana: Int,
        horarioSaida: LocalTime,
        frequencia: FrequenciaRecorrencia,
        dataInicio: LocalDate,
        agora: Instant,
    ): List<Instant> {
        val hojeBrasilia = HorarioDeBrasilia.hoje(agora)
        val horaBrasilia = agora.atZone(HorarioDeBrasilia.FUSO).toLocalTime()

        val datas = mutableListOf<Instant>()
        for (offset in 0L..27L) {
            val dataCandidata = hojeBrasilia.plusDays(offset)
            if (dataCandidata.dayOfWeek.value != diaDaSemana) continue
            if (dataCandidata.isBefore(dataInicio)) continue
            if (dataCandidata.isEqual(hojeBrasilia) && !horarioSaida.isAfter(horaBrasilia)) continue

            if (frequencia == FrequenciaRecorrencia.QUINZENAL) {
                val semanas = ChronoUnit.WEEKS.between(dataInicio, dataCandidata)
                if (semanas % 2 != 0L) continue
            }

            datas.add(HorarioDeBrasilia.paraInstante(dataCandidata, horarioSaida))
        }
        return datas
    }

    private fun alocarReservaSePossivel(
        viagem: Viagem,
        passageiroId: Long,
        vagas: Short,
        agora: Instant,
    ) {
        val jaReservado =
            reservaRepository.existsByViagemIdAndPassageiroIdAndStatus(
                viagem.id!!,
                passageiroId,
                StatusReserva.CONFIRMADA,
            )
        if (!jaReservado) {
            val viagemTravada = reservaConsultaRepository.travarViagem(viagem.id!!)
            if (viagemTravada != null && viagemTravada.vagasLivres >= vagas) {
                val reserva =
                    reservaRepository.save(
                        Reserva(
                            viagemId = viagem.id!!,
                            passageiroId = passageiroId,
                            vagas = vagas,
                            criadoEm = agora,
                            atualizadoEm = agora,
                        ),
                    )
                notificacaoService.reservaConfirmada(reserva.id!!)
            }
        }
    }

    private fun paraResposta(recorrente: ViagemRecorrente): ViagemRecorrenteResposta {
        val origem =
            cidadeRepository.buscarPorId(recorrente.origemCidadeId) ?: CidadeResposta(recorrente.origemCidadeId, "", "")
        val destino =
            cidadeRepository.buscarPorId(recorrente.destinoCidadeId)
                ?: CidadeResposta(recorrente.destinoCidadeId, "", "")
        val ocorrencias = viagemRepository.countByViagemRecorrenteId(recorrente.id!!)
        val cativas =
            vagaCativaRepository
                .findByViagemRecorrenteIdAndStatus(
                    recorrente.id!!,
                    StatusVagaCativa.ATIVA,
                ).size

        return ViagemRecorrenteResposta(
            id = recorrente.id!!,
            motoristaId = recorrente.motoristaId,
            origem = origem,
            destino = destino,
            diaDaSemana = recorrente.diaDaSemana,
            dataInicio = recorrente.dataInicio,
            horarioSaida = recorrente.horarioSaida,
            frequencia = recorrente.frequencia,
            vagasTotal = recorrente.vagasTotal,
            temDivisaoDeCustos = recorrente.temDivisaoDeCustos,
            precoCentavos = recorrente.precoCentavos,
            pontoDeEncontro = recorrente.pontoDeEncontro,
            pontoDeEncontroFixo = recorrente.pontoDeEncontroFixo,
            veiculoModelo = recorrente.veiculoModelo,
            veiculoCor = recorrente.veiculoCor,
            veiculoPlaca = recorrente.veiculoPlaca,
            status = recorrente.status,
            criadoEm = recorrente.criadoEm,
            ocorrenciasPublicadas = ocorrencias,
            vagasCativasAtivas = cativas,
        )
    }

    private fun paraResposta(
        cativa: VagaCativa,
        recorrente: ViagemRecorrente?,
    ): VagaCativaResposta =
        VagaCativaResposta(
            id = cativa.id!!,
            viagemRecorrenteId = cativa.viagemRecorrenteId,
            passageiroId = cativa.passageiroId,
            vagas = cativa.vagas,
            status = cativa.status,
            criadoEm = cativa.criadoEm,
            viagemRecorrente = recorrente?.let { paraResposta(it) },
        )
}
