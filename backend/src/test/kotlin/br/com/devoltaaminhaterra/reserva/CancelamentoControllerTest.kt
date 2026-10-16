package br.com.devoltaaminhaterra.reserva

import jakarta.servlet.http.Cookie
import org.junit.jupiter.api.Test
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.time.Duration
import kotlin.test.assertEquals

class CancelamentoControllerTest : TesteDeReserva() {
    @Test
    fun `passageiro cancela a reserva, as vagas voltam e os contatos somem`() {
        val viagemId = anunciarViagem(vagasTotal = 3)
        val bruno = entrarComo("bruno@email.com")
        val reservaId = idDe(reservar(bruno, viagemId, vagas = 2))

        cancelarReserva(bruno, reservaId).andExpect {
            status { isOk() }
            jsonPath("$.status") { value("CANCELADA") }
            jsonPath("$.contatoDoMotorista") { value(null) }
        }

        mockMvc.get("/api/viagens/$viagemId").andExpect { jsonPath("$.vagasLivres") { value(3) } }
        assertEquals(StatusReserva.CANCELADA, reservaRepository.findById(reservaId).get().status)
        // Quem cancelou pode mudar de ideia e reservar de novo
        reservar(bruno, viagemId, vagas = 1).andExpect { status { isCreated() } }
    }

    @Test
    fun `reserva ja cancelada, de outra pessoa ou de viagem que partiu nao se cancela`() {
        val viagemId = anunciarViagem(data = "2026-10-02")
        val bruno = entrarComo("bruno@email.com")
        val reservaId = idDe(reservar(bruno, viagemId, vagas = 1))

        cancelarReserva(entrarComo("carla@email.com"), reservaId).andExpect {
            status { isNotFound() }
            jsonPath("$.codigo") { value("NAO_ENCONTRADO") }
        }
        cancelarReserva(bruno, reservaId).andExpect { status { isOk() } }
        cancelarReserva(bruno, reservaId).andExpect {
            status { isConflict() }
            jsonPath("$.codigo") { value("RESERVA_INATIVA") }
        }

        val outraReserva = idDe(reservar(bruno, viagemId, vagas = 1))
        relogio.avancar(Duration.ofDays(2))
        cancelarReserva(bruno, outraReserva).andExpect {
            status { isConflict() }
            jsonPath("$.codigo") { value("VIAGEM_INDISPONIVEL") }
            jsonPath("$.mensagem") { value("Esta viagem já partiu") }
        }
    }

    @Test
    fun `motorista remove o passageiro, a vaga volta e ele nao reserva de novo`() {
        val ana = entrarComo("ana@email.com")
        val viagemId = anunciarViagem(motorista = ana, vagasTotal = 2)
        val bruno = entrarComo("bruno@email.com")
        val reservaId = idDe(reservar(bruno, viagemId, vagas = 2))

        removerPassageiro(ana, viagemId, reservaId).andExpect { status { isNoContent() } }

        assertEquals(StatusReserva.REMOVIDA, reservaRepository.findById(reservaId).get().status)
        mockMvc.get("/api/viagens/$viagemId").andExpect { jsonPath("$.vagasLivres") { value(2) } }
        mockMvc.get("/api/viagens/$viagemId/passageiros") { cookie(ana) }.andExpect {
            jsonPath("$.length()") { value(0) }
        }
        reservar(bruno, viagemId, vagas = 1).andExpect {
            status { isConflict() }
            jsonPath("$.codigo") { value("PASSAGEIRO_REMOVIDO") }
        }
        // Outra pessoa pega a vaga liberada
        reservar(entrarComo("carla@email.com"), viagemId, vagas = 2).andExpect { status { isCreated() } }
    }

    @Test
    fun `so o motorista da viagem remove passageiro, e so reserva da propria viagem`() {
        val ana = entrarComo("ana@email.com")
        val viagemId = anunciarViagem(motorista = ana)
        val outraViagem = anunciarViagem(motorista = ana, data = "2026-10-20")
        val bruno = entrarComo("bruno@email.com")
        val reservaId = idDe(reservar(bruno, viagemId, vagas = 1))

        removerPassageiro(bruno, viagemId, reservaId).andExpect { status { isNotFound() } }
        removerPassageiro(ana, outraViagem, reservaId).andExpect {
            status { isNotFound() }
            jsonPath("$.mensagem") { value("Reserva não encontrada") }
        }
        removerPassageiro(ana, viagemId, reservaId).andExpect { status { isNoContent() } }
        removerPassageiro(ana, viagemId, reservaId).andExpect {
            status { isConflict() }
            jsonPath("$.codigo") { value("RESERVA_INATIVA") }
        }
    }

    @Test
    fun `motorista cancela a viagem, ela sai da busca e as reservas dela sao canceladas`() {
        val ana = entrarComo("ana@email.com")
        val viagemId = anunciarViagem(motorista = ana, vagasTotal = 4)
        val bruno = entrarComo("bruno@email.com")
        val carla = entrarComo("carla@email.com")
        val reservaDoBruno = idDe(reservar(bruno, viagemId, vagas = 1))
        val reservaDaCarla = idDe(reservar(carla, viagemId, vagas = 2))
        cancelarReserva(carla, reservaDaCarla)

        cancelarViagem(ana, viagemId).andExpect {
            status { isOk() }
            jsonPath("$.status") { value("CANCELADA") }
        }

        assertEquals(StatusReserva.CANCELADA, reservaRepository.findById(reservaDoBruno).get().status)
        mockMvc.get("/api/viagens?origem=3138203&destino=3128105&data=2026-10-16").andExpect {
            jsonPath("$.noDia.length()") { value(0) }
        }
        mockMvc.get("/api/viagens/minhas") { cookie(ana) }.andExpect { jsonPath("$.length()") { value(0) } }
        reservar(entrarComo("davi@email.com"), viagemId, vagas = 1).andExpect {
            jsonPath("$.codigo") { value("VIAGEM_INDISPONIVEL") }
        }
        // O passageiro vê, na lista dele, que a viagem foi cancelada
        mockMvc.get("/api/usuarios/eu/reservas") { cookie(bruno) }.andExpect {
            jsonPath("$[0].status") { value("CANCELADA") }
            jsonPath("$[0].viagem.status") { value("CANCELADA") }
        }
    }

    @Test
    fun `viagem de outro motorista, ja cancelada ou que ja partiu nao se cancela`() {
        val ana = entrarComo("ana@email.com")
        val viagemId = anunciarViagem(motorista = ana, data = "2026-10-02")
        val outra = anunciarViagem(motorista = ana, data = "2026-10-20")

        cancelarViagem(entrarComo("bruno@email.com"), viagemId).andExpect { status { isNotFound() } }
        cancelarViagem(ana, 999).andExpect { status { isNotFound() } }
        cancelarViagem(ana, outra).andExpect { status { isOk() } }
        cancelarViagem(ana, outra).andExpect {
            status { isConflict() }
            jsonPath("$.mensagem") { value("Esta viagem já foi cancelada") }
        }
        relogio.avancar(Duration.ofDays(2))
        cancelarViagem(ana, viagemId).andExpect {
            status { isConflict() }
            jsonPath("$.mensagem") { value("Esta viagem já partiu") }
        }
    }

    @Test
    fun `minhas reservas lista as de viagens futuras, da mais proxima, inclusive as canceladas`() {
        val ana = entrarComo("ana@email.com")
        val depois = anunciarViagem(motorista = ana, data = "2026-10-20")
        val antes = anunciarViagem(motorista = ana, data = "2026-10-05")
        val jaPartiu = anunciarViagem(motorista = ana, data = "2026-10-02")
        val bruno = entrarComo("bruno@email.com")
        reservar(bruno, depois, vagas = 1)
        val cancelada = idDe(reservar(bruno, antes, vagas = 2))
        cancelarReserva(bruno, cancelada)
        reservar(bruno, jaPartiu, vagas = 1)
        reservar(entrarComo("carla@email.com"), depois, vagas = 1)
        relogio.avancar(Duration.ofDays(2))

        mockMvc.get("/api/usuarios/eu/reservas") { cookie(bruno) }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(2) }
            jsonPath("$[0].viagem.id") { value(antes.toInt()) }
            jsonPath("$[0].status") { value("CANCELADA") }
            jsonPath("$[1].viagem.id") { value(depois.toInt()) }
            jsonPath("$[1].status") { value("CONFIRMADA") }
        }
        mockMvc.get("/api/usuarios/eu/reservas").andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `cancelar sem CSRF devolve 403`() {
        val viagemId = anunciarViagem()
        val bruno = entrarComo("bruno@email.com")
        val reservaId = idDe(reservar(bruno, viagemId, vagas = 1))

        mockMvc.post("/api/reservas/$reservaId/cancelamento") { cookie(bruno) }.andExpect {
            status { isForbidden() }
        }
        assertEquals(StatusReserva.CONFIRMADA, reservaRepository.findById(reservaId).get().status)
    }

    private fun cancelarReserva(
        sessao: Cookie,
        reservaId: Long,
    ): ResultActionsDsl =
        mockMvc.post("/api/reservas/$reservaId/cancelamento") {
            comCsrf()
            cookie(sessao)
        }

    private fun removerPassageiro(
        sessao: Cookie,
        viagemId: Long,
        reservaId: Long,
    ): ResultActionsDsl =
        mockMvc.delete("/api/viagens/$viagemId/reservas/$reservaId") {
            comCsrf()
            cookie(sessao)
        }

    private fun cancelarViagem(
        sessao: Cookie,
        viagemId: Long,
    ): ResultActionsDsl =
        mockMvc.post("/api/viagens/$viagemId/cancelamento") {
            comCsrf()
            cookie(sessao)
        }
}
