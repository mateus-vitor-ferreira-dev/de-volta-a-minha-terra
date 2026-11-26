package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.cidade.CidadeRepository
import br.com.devoltaaminhaterra.compartilhado.email.NotificacaoService
import br.com.devoltaaminhaterra.compartilhado.tempo.HorarioDeBrasilia
import br.com.devoltaaminhaterra.reserva.ReservaConsultaRepository
import br.com.devoltaaminhaterra.reserva.ReservaRepository
import br.com.devoltaaminhaterra.usuario.UsuarioRepository
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import kotlin.test.assertEquals

class ViagemRecorrenteTest {
    private val relogio =
        Clock.fixed(
            LocalDate.of(2026, 11, 6).atTime(12, 0).toInstant(ZoneOffset.ofHours(-3)),
            HorarioDeBrasilia.FUSO,
        ) // Sexta-feira, 06/11/2026, 12h em Brasília

    private val service =
        ViagemRecorrenteService(
            viagemRecorrenteRepository = mock(ViagemRecorrenteRepository::class.java),
            vagaCativaRepository = mock(VagaCativaRepository::class.java),
            viagemRepository = mock(ViagemRepository::class.java),
            viagemConsultaRepository = mock(ViagemConsultaRepository::class.java),
            reservaRepository = mock(ReservaRepository::class.java),
            reservaConsultaRepository = mock(ReservaConsultaRepository::class.java),
            usuarioRepository = mock(UsuarioRepository::class.java),
            cidadeRepository = mock(CidadeRepository::class.java),
            notificacaoService = mock(NotificacaoService::class.java),
            relogio = relogio,
        )

    @Test
    fun `calcula ocorrencias semanais para 4 semanas a frente`() {
        val agora = Instant.now(relogio)
        // Recorrência toda sexta-feira (dia 5) às 17h
        val datas =
            service.calcularProximasDatas(
                diaDaSemana = DayOfWeek.FRIDAY.value,
                horarioSaida = LocalTime.of(17, 0),
                frequencia = FrequenciaRecorrencia.SEMANAL,
                dataInicio = HorarioDeBrasilia.hoje(agora),
                agora = agora,
            )

        // Deve gerar 4 sextas-feiras: 06/11 (hoje às 17h ainda não passou), 13/11, 20/11 e 27/11
        assertEquals(4, datas.size)
        val primeiraData = HorarioDeBrasilia.hoje(datas[0])
        val segundaData = HorarioDeBrasilia.hoje(datas[1])
        val terceiraData = HorarioDeBrasilia.hoje(datas[2])
        val quartaData = HorarioDeBrasilia.hoje(datas[3])

        assertEquals(LocalDate.of(2026, 11, 6), primeiraData)
        assertEquals(LocalDate.of(2026, 11, 13), segundaData)
        assertEquals(LocalDate.of(2026, 11, 20), terceiraData)
        assertEquals(LocalDate.of(2026, 11, 27), quartaData)
    }

    @Test
    fun `ignora horario de hoje se ja tiver passado`() {
        val agora = Instant.now(relogio)
        // Sexta-feira às 10h (relogio está em 12h)
        val datas =
            service.calcularProximasDatas(
                diaDaSemana = DayOfWeek.FRIDAY.value,
                horarioSaida = LocalTime.of(10, 0),
                frequencia = FrequenciaRecorrencia.SEMANAL,
                dataInicio = HorarioDeBrasilia.hoje(agora),
                agora = agora,
            )

        // Não inclui o dia 06/11 pois 10h já passou de 12h
        assertEquals(3, datas.size)
        val primeiraData = HorarioDeBrasilia.hoje(datas[0])
        assertEquals(LocalDate.of(2026, 11, 13), primeiraData)
    }

    @Test
    fun `calcula ocorrencias quinzenais corretamente`() {
        val agora = Instant.now(relogio)
        // Sexta-feira quinzenal às 17h
        val datas =
            service.calcularProximasDatas(
                diaDaSemana = DayOfWeek.FRIDAY.value,
                horarioSaida = LocalTime.of(17, 0),
                frequencia = FrequenciaRecorrencia.QUINZENAL,
                dataInicio = HorarioDeBrasilia.hoje(agora),
                agora = agora,
            )

        // A cada 14 dias: dia 06/11 e dia 20/11
        assertEquals(2, datas.size)
        val primeiraData = HorarioDeBrasilia.hoje(datas[0])
        val segundaData = HorarioDeBrasilia.hoje(datas[1])

        assertEquals(LocalDate.of(2026, 11, 6), primeiraData)
        assertEquals(LocalDate.of(2026, 11, 20), segundaData)
    }

    @Test
    fun `comeca na data de inicio escolhida e conta a quinzena a partir dela`() {
        val agora = Instant.now(relogio)
        val semanal =
            service
                .calcularProximasDatas(
                    diaDaSemana = DayOfWeek.FRIDAY.value,
                    horarioSaida = LocalTime.of(17, 30),
                    frequencia = FrequenciaRecorrencia.SEMANAL,
                    dataInicio = LocalDate.of(2026, 11, 20),
                    agora = agora,
                ).map { HorarioDeBrasilia.hoje(it) }
        assertEquals(listOf(LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 27)), semanal)

        val quinzenal =
            service
                .calcularProximasDatas(
                    diaDaSemana = DayOfWeek.FRIDAY.value,
                    horarioSaida = LocalTime.of(17, 30),
                    frequencia = FrequenciaRecorrencia.QUINZENAL,
                    dataInicio = LocalDate.of(2026, 11, 13),
                    agora = agora,
                ).map { HorarioDeBrasilia.hoje(it) }
        assertEquals(listOf(LocalDate.of(2026, 11, 13), LocalDate.of(2026, 11, 27)), quinzenal)
    }
}
