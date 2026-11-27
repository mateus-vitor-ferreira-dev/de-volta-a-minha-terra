package br.com.devoltaaminhaterra.chat

import br.com.devoltaaminhaterra.reserva.TesteDeReserva
import jakarta.servlet.http.Cookie
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import kotlin.test.assertFalse

class ChatControllerTest : TesteDeReserva() {
    @Test
    fun `motorista e passageiros confirmados trocam mensagens na viagem com filtro aposId e sem vazar contatos`() {
        val ana = entrarComo("ana@email.com", whatsapp = "35999990000", nome = "Ana Souza")
        val bruno = entrarComo("bruno@email.com", whatsapp = "35988887777", nome = "Bruno Lima")
        val carla = entrarComo("carla@email.com", whatsapp = "35977776666", nome = "Carla Dias")

        val viagemId = anunciarViagem(motorista = ana)
        reservar(bruno, viagemId, vagas = 1).andExpect { status { isCreated() } }
        reservar(carla, viagemId, vagas = 1).andExpect { status { isCreated() } }

        val primeiraId =
            idDe(
                enviarMensagem(bruno, viagemId, "  Oi, Ana! Sai da portaria principal?  ").andExpect {
                    status { isCreated() }
                    jsonPath("$.autorNome") { value("Bruno Lima") }
                    jsonPath("$.papelAutor") { value("PASSAGEIRO") }
                    jsonPath("$.conteudo") { value("Oi, Ana! Sai da portaria principal?") }
                },
            )

        enviarMensagem(ana, viagemId, "Sim, saio às 17h em ponto!").andExpect {
            status { isCreated() }
            jsonPath("$.autorNome") { value("Ana Souza") }
            jsonPath("$.papelAutor") { value("MOTORISTA") }
            jsonPath("$.conteudo") { value("Sim, saio às 17h em ponto!") }
        }

        val corpo =
            mockMvc
                .get("/api/viagens/$viagemId/mensagens") { cookie(carla) }
                .andExpect {
                    status { isOk() }
                    jsonPath("$.viagemId") { value(viagemId.toInt()) }
                    jsonPath("$.podeEnviar") { value(true) }
                    jsonPath("$.mensagens.length()") { value(2) }
                    jsonPath("$.mensagens[0].conteudo") { value("Oi, Ana! Sai da portaria principal?") }
                    jsonPath("$.mensagens[1].conteudo") { value("Sim, saio às 17h em ponto!") }
                }.andReturn()
                .response.contentAsString

        assertFalse(corpo.contains("35999990000"))
        assertFalse(corpo.contains("chave-pix-ficticia"))
        assertFalse(corpo.contains("ana@email.com"))

        mockMvc
            .get("/api/viagens/$viagemId/mensagens") {
                cookie(carla)
                param("aposId", "$primeiraId")
            }.andExpect {
                status { isOk() }
                jsonPath("$.mensagens.length()") { value(1) }
                jsonPath("$.mensagens[0].conteudo") { value("Sim, saio às 17h em ponto!") }
            }
    }

    @Test
    fun `sem sessao devolve 401 e quem nao participa ou cancelou a reserva recebe 404`() {
        val ana = entrarComo("ana@email.com", nome = "Ana Souza")
        val bruno = entrarComo("bruno@email.com", nome = "Bruno Lima")
        val diego = entrarComo("diego@email.com", nome = "Diego Silva")

        val viagemId = anunciarViagem(motorista = ana)
        val reservaId = idDe(reservar(bruno, viagemId, vagas = 1).andExpect { status { isCreated() } })

        mockMvc.get("/api/viagens/$viagemId/mensagens").andExpect {
            status { isUnauthorized() }
            jsonPath("$.codigo") { value("NAO_AUTENTICADO") }
        }
        mockMvc
            .post("/api/viagens/$viagemId/mensagens") {
                comCsrf()
                contentType = MediaType.APPLICATION_JSON
                content = """{"conteudo":"Oi"}"""
            }.andExpect { status { isUnauthorized() } }

        mockMvc.get("/api/viagens/$viagemId/mensagens") { cookie(diego) }.andExpect {
            status { isNotFound() }
            jsonPath("$.codigo") { value("NAO_ENCONTRADO") }
        }
        enviarMensagem(diego, viagemId, "Posso entrar?").andExpect {
            status { isNotFound() }
            jsonPath("$.codigo") { value("NAO_ENCONTRADO") }
        }

        // Após cancelar a reserva, o passageiro deixa de ter acesso ao chat da viagem
        mockMvc
            .post("/api/reservas/$reservaId/cancelamento") {
                comCsrf()
                cookie(bruno)
            }.andExpect { status { isOk() } }

        mockMvc.get("/api/viagens/$viagemId/mensagens") { cookie(bruno) }.andExpect {
            status { isNotFound() }
        }
        enviarMensagem(bruno, viagemId, "Ainda consigo falar?").andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun `mensagem invalida devolve 400 e viagem cancelada encerra envio com 409`() {
        val ana = entrarComo("ana@email.com", nome = "Ana Souza")
        val viagemId = anunciarViagem(motorista = ana)

        enviarMensagem(ana, viagemId, "   ").andExpect {
            status { isBadRequest() }
            jsonPath("$.codigo") { value("DADOS_INVALIDOS") }
            jsonPath("$.campos.conteudo") { value("Escreva uma mensagem") }
        }
        enviarMensagem(ana, viagemId, "a".repeat(1001)).andExpect {
            status { isBadRequest() }
            jsonPath("$.codigo") { value("DADOS_INVALIDOS") }
            jsonPath("$.campos.conteudo") { exists() }
        }

        mockMvc
            .post("/api/viagens/$viagemId/cancelamento") {
                comCsrf()
                cookie(ana)
            }.andExpect { status { isOk() } }

        mockMvc.get("/api/viagens/$viagemId/mensagens") { cookie(ana) }.andExpect {
            status { isOk() }
            jsonPath("$.podeEnviar") { value(false) }
        }
        enviarMensagem(ana, viagemId, "Viagem cancelada").andExpect {
            status { isConflict() }
            jsonPath("$.codigo") { value("CHAT_ENCERRADO") }
        }
    }

    private fun enviarMensagem(
        sessao: Cookie,
        viagemId: Long,
        conteudo: String,
    ): ResultActionsDsl =
        mockMvc.post("/api/viagens/$viagemId/mensagens") {
            comCsrf()
            cookie(sessao)
            contentType = MediaType.APPLICATION_JSON
            content = """{"conteudo":"$conteudo"}"""
        }
}
