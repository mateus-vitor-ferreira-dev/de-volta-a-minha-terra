package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.TesteDeApi
import jakarta.servlet.http.Cookie
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.http.MediaType
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.time.Duration
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** O relógio dos testes começa em 2026-10-01T12:00:00Z, 9h no horário de Brasília. */
class ViagemControllerTest : TesteDeApi() {
    @Autowired
    private lateinit var viagemRepository: ViagemRepository

    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Test
    fun `motorista logado anuncia viagem com divisao de custos e ela aparece em minhas viagens`() {
        val sessao = entrarComo(email = "ana@email.com", chavePix = "ana-pix-ficticia")

        val id =
            anunciar(sessao, anuncio(data = "2026-10-16", hora = "17:00", vagasTotal = 3, precoCentavos = 2500))
                .andExpect {
                    status { isCreated() }
                    jsonPath("$.id") { isNumber() }
                    jsonPath("$.origem.nome") { value("Lavras") }
                    jsonPath("$.origem.uf") { value("MG") }
                    jsonPath("$.destino.nome") { value("Guapé") }
                    // 17h em Brasília (UTC-3) é 20h em UTC
                    jsonPath("$.partidaEm") { value("2026-10-16T20:00:00Z") }
                    jsonPath("$.vagasTotal") { value(3) }
                    jsonPath("$.temDivisaoDeCustos") { value(true) }
                    jsonPath("$.precoCentavos") { value(2500) }
                    jsonPath("$.pontoDeEncontro") { value("Portaria da UFLA") }
                }.andReturn()
                .response.contentAsString
                .let { Regex("\"id\":(\\d+)").find(it)!!.groupValues[1] }

        mockMvc.get("/api/viagens/minhas") { cookie(sessao) }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(1) }
            jsonPath("$[0].id") { value(id.toInt()) }
        }
        val viagem = viagemRepository.findAll().single()
        assertEquals(StatusViagem.PUBLICADA, viagem.status)
        assertEquals(relogio.instant(), viagem.criadoEm)
    }

    @Test
    fun `com divisao de custos e sem chave Pix devolve 422 e nao publica`() {
        val sessao = entrarComo(chavePix = null)

        anunciar(sessao, anuncio(temDivisaoDeCustos = true, precoCentavos = 2500)).andExpect {
            status { isUnprocessableContent() }
            jsonPath("$.codigo") { value("CHAVE_PIX_OBRIGATORIA") }
        }
        assertEquals(0, viagemRepository.count())
    }

    @Test
    fun `chave Pix em branco conta como sem chave`() {
        val sessao = entrarComo(chavePix = "   ")

        anunciar(sessao, anuncio(temDivisaoDeCustos = true, precoCentavos = 2500)).andExpect {
            status { isUnprocessableContent() }
            jsonPath("$.codigo") { value("CHAVE_PIX_OBRIGATORIA") }
        }
    }

    @Test
    fun `motorista sem WhatsApp no perfil devolve 422 e nao publica, mesmo na carona gratuita`() {
        val sessao = entrarComo(whatsapp = null)

        anunciar(sessao, anuncio()).andExpect {
            status { isUnprocessableContent() }
            jsonPath("$.codigo") { value("WHATSAPP_OBRIGATORIO") }
        }
        anunciar(sessao, anuncio(temDivisaoDeCustos = false, precoCentavos = null)).andExpect {
            jsonPath("$.codigo") { value("WHATSAPP_OBRIGATORIO") }
        }
        assertEquals(0, viagemRepository.count())
    }

    @Test
    fun `viagem gratuita nao exige chave Pix e ignora o valor enviado`() {
        val sessao = entrarComo(chavePix = null)

        anunciar(sessao, anuncio(temDivisaoDeCustos = false, precoCentavos = 2500)).andExpect {
            status { isCreated() }
            jsonPath("$.temDivisaoDeCustos") { value(false) }
            jsonPath("$.precoCentavos") { value(0) }
        }
    }

    @Test
    fun `com divisao de custos exige o valor por passageiro`() {
        val sessao = entrarComo()

        anunciar(sessao, anuncio(temDivisaoDeCustos = true, precoCentavos = null)).andExpect {
            status { isBadRequest() }
            jsonPath("$.codigo") { value("DADOS_INVALIDOS") }
            jsonPath("$.campos.precoCentavos") { value("Informe o valor por passageiro") }
        }
        anunciar(sessao, anuncio(temDivisaoDeCustos = true, precoCentavos = 0)).andExpect {
            jsonPath("$.campos.precoCentavos") { value("Informe o valor por passageiro") }
        }
        anunciar(sessao, anuncio(temDivisaoDeCustos = true, precoCentavos = 100_001)).andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.precoCentavos") { exists() }
        }
        assertEquals(0, viagemRepository.count())
    }

    @Test
    fun `partida que ja passou devolve 400 na data ou na hora`() {
        val sessao = entrarComo()

        anunciar(sessao, anuncio(data = "2026-09-30", hora = "17:00")).andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.data") { value("Escolha uma data a partir de hoje") }
        }
        // Hoje às 8h30 em Brasília: meia hora antes do relógio (9h)
        anunciar(sessao, anuncio(data = "2026-10-01", hora = "08:30")).andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.hora") { value("Escolha um horário que ainda não passou") }
        }
        assertEquals(0, viagemRepository.count())
    }

    @Test
    fun `hoje mais tarde no horario de Brasilia e aceito`() {
        val sessao = entrarComo()

        anunciar(sessao, anuncio(data = "2026-10-01", hora = "09:30")).andExpect {
            status { isCreated() }
            jsonPath("$.partidaEm") { value("2026-10-01T12:30:00Z") }
        }
    }

    @Test
    fun `origem igual ao destino devolve 400`() {
        val sessao = entrarComo()

        anunciar(sessao, anuncio(origemCidadeId = LAVRAS, destinoCidadeId = LAVRAS)).andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.destinoCidadeId") { value("O destino precisa ser diferente da origem") }
        }
        assertEquals(0, viagemRepository.count())
    }

    @Test
    fun `cidade inexistente devolve 400`() {
        val sessao = entrarComo()

        anunciar(sessao, anuncio(origemCidadeId = 9_999_999)).andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.origemCidadeId") { value("Cidade de origem não encontrada") }
        }
    }

    @Test
    fun `vagas fora de 1 a 6 e campos faltando devolvem 400`() {
        val sessao = entrarComo()

        anunciar(sessao, anuncio(vagasTotal = 7)).andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.vagasTotal") { value("As vagas vão de 1 a 6") }
        }
        anunciar(sessao, "{}").andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.origemCidadeId") { value("Informe a cidade de origem") }
            jsonPath("$.campos.destinoCidadeId") { value("Informe a cidade de destino") }
            jsonPath("$.campos.data") { value("Informe a data") }
            jsonPath("$.campos.hora") { value("Informe a hora") }
            jsonPath("$.campos.vagasTotal") { value("Informe as vagas") }
            jsonPath("$.campos.temDivisaoDeCustos") { exists() }
            jsonPath("$.campos.pontoDeEncontro") { value("Informe o ponto de encontro") }
        }
        assertEquals(0, viagemRepository.count())
    }

    @Test
    fun `ponto de encontro em branco ou longo demais devolve 400, e o aceito sai sem espacos em volta`() {
        val sessao = entrarComo(chavePix = "ana-pix-ficticia")

        anunciar(sessao, anuncio(pontoDeEncontro = "   ")).andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.pontoDeEncontro") { value("Informe o ponto de encontro") }
        }
        anunciar(sessao, anuncio(pontoDeEncontro = "a".repeat(201))).andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.pontoDeEncontro") {
                value("O ponto de encontro pode ter no máximo 200 caracteres")
            }
        }
        assertEquals(0, viagemRepository.count())

        anunciar(sessao, anuncio(pontoDeEncontro = "  Posto da saída para Ijaci  ")).andExpect {
            status { isCreated() }
            jsonPath("$.pontoDeEncontro") { value("Posto da saída para Ijaci") }
        }
    }

    @Test
    fun `viagem anunciada antes do ponto de encontro abre com o campo nulo`() {
        val sessao = entrarComo()
        anunciar(sessao, anuncio(data = "2026-10-16", hora = "17:00"))
        val viagem = viagemRepository.findAll().single()
        jdbcTemplate.update("update viagens set ponto_de_encontro = null")

        mockMvc.get("/api/viagens/${viagem.id}").andExpect {
            status { isOk() }
            jsonPath("$.pontoDeEncontro") { value(null) }
        }
    }

    @Test
    fun `anunciar sem sessao devolve 401`() {
        mockMvc
            .post("/api/viagens") {
                comCsrf()
                contentType = MediaType.APPLICATION_JSON
                content = anuncio()
            }.andExpect {
                status { isUnauthorized() }
                jsonPath("$.codigo") { value("NAO_AUTENTICADO") }
            }
        mockMvc.get("/api/viagens/minhas").andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `anunciar sem token CSRF devolve 403`() {
        val sessao = entrarComo()

        mockMvc
            .post("/api/viagens") {
                cookie(sessao)
                contentType = MediaType.APPLICATION_JSON
                content = anuncio()
            }.andExpect {
                status { isForbidden() }
                jsonPath("$.codigo") { value("CSRF_INVALIDO") }
            }
        assertEquals(0, viagemRepository.count())
    }

    @Test
    fun `minhas viagens mostra so as do motorista logado que ainda nao partiram`() {
        val ana = entrarComo(email = "ana@email.com")
        val bruno = entrarComo(email = "bruno@email.com")
        anunciar(ana, anuncio(data = "2026-10-02", hora = "17:00"))
        anunciar(ana, anuncio(data = "2026-10-09", hora = "17:00"))
        anunciar(bruno, anuncio(data = "2026-10-03", hora = "17:00"))

        relogio.avancar(Duration.ofDays(2))

        mockMvc.get("/api/viagens/minhas") { cookie(ana) }.andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(1) }
            jsonPath("$[0].partidaEm") { value("2026-10-09T20:00:00Z") }
        }
    }

    @Test
    fun `detalhes da viagem abrem sem login e trazem o motorista`() {
        val sessao = entrarComo()
        jdbcTemplate.update(
            "update usuarios set foto_url = ?, curso = ?, cidade_natal_id = ?",
            "https://exemplo.com/ana.jpg",
            "Engenharia Agrícola",
            GUAPE,
        )
        anunciar(sessao, anuncio(data = "2026-10-16", hora = "17:00", vagasTotal = 3, precoCentavos = 2500))
        val viagem = viagemRepository.findAll().single()

        mockMvc.get("/api/viagens/${viagem.id}").andExpect {
            status { isOk() }
            jsonPath("$.id") { value(viagem.id!!.toInt()) }
            jsonPath("$.origem.nome") { value("Lavras") }
            jsonPath("$.destino.nome") { value("Guapé") }
            jsonPath("$.partidaEm") { value("2026-10-16T20:00:00Z") }
            jsonPath("$.vagasTotal") { value(3) }
            // Sem reservas, todas as vagas estão livres
            jsonPath("$.vagasLivres") { value(3) }
            jsonPath("$.temDivisaoDeCustos") { value(true) }
            jsonPath("$.precoCentavos") { value(2500) }
            jsonPath("$.pontoDeEncontro") { value("Portaria da UFLA") }
            jsonPath("$.status") { value("PUBLICADA") }
            jsonPath("$.motorista.id") { value(viagem.motoristaId.toInt()) }
            jsonPath("$.motorista.nome") { value("Ana Souza") }
            jsonPath("$.motorista.fotoUrl") { value("https://exemplo.com/ana.jpg") }
            jsonPath("$.motorista.curso") { value("Engenharia Agrícola") }
            jsonPath("$.motorista.cidadeNatal.id") { value(GUAPE) }
            jsonPath("$.motorista.cidadeNatal.nome") { value("Guapé") }
            jsonPath("$.motorista.cidadeNatal.uf") { value("MG") }
        }
    }

    @Test
    fun `curso cidade natal e foto que o motorista nao preencheu vem nulos`() {
        val sessao = entrarComo()
        jdbcTemplate.update("update usuarios set curso = '   ', foto_url = null, cidade_natal_id = null")
        anunciar(sessao, anuncio())
        val id = viagemRepository.findAll().single().id

        mockMvc.get("/api/viagens/$id").andExpect {
            status { isOk() }
            jsonPath("$.motorista.nome") { value("Ana Souza") }
            jsonPath("$.motorista.fotoUrl") { value(null) }
            jsonPath("$.motorista.curso") { value(null) }
            jsonPath("$.motorista.cidadeNatal") { value(null) }
        }
    }

    @Test
    fun `detalhes da viagem nunca trazem WhatsApp nem Pix do motorista`() {
        val sessao = entrarComo(chavePix = "ana-pix-ficticia")
        jdbcTemplate.update("update usuarios set whatsapp = '35999990000'")
        anunciar(sessao, anuncio())
        val id = viagemRepository.findAll().single().id

        val corpo =
            mockMvc
                .get("/api/viagens/$id")
                .andExpect {
                    status { isOk() }
                    jsonPath("$.motorista.whatsapp") { doesNotExist() }
                    jsonPath("$.motorista.chavePix") { doesNotExist() }
                    jsonPath("$.motorista.email") { doesNotExist() }
                }.andReturn()
                .response.contentAsString
        // RN07: nem a chave, nem o valor, em lugar nenhum da resposta
        assertFalse(corpo.contains("whatsapp", ignoreCase = true))
        assertFalse(corpo.contains("pix", ignoreCase = true))
        assertFalse(corpo.contains("35999990000"))
        assertFalse(corpo.contains("ana@email.com"))
    }

    @Test
    fun `anuncio grava politica de ponto combinavel e veiculo, salva no perfil e recusa placa invalida`() {
        val sessao = entrarComo(email = "ana@email.com", chavePix = "ana-pix-ficticia")

        anunciar(
            sessao,
            anuncio(
                pontoDeEncontroFixo = false,
                veiculoModelo = "Fiat Argo 1.0",
                veiculoCor = "Prata",
                veiculoPlaca = "abc-1d23",
                salvarVeiculoNoPerfil = true,
            ),
        ).andExpect {
            status { isCreated() }
            jsonPath("$.pontoDeEncontroFixo") { value(false) }
            jsonPath("$.tipoConfirmacao") { value("IMEDIATA") }
            jsonPath("$.veiculoModelo") { value("Fiat Argo 1.0") }
            jsonPath("$.veiculoCor") { value("Prata") }
            jsonPath("$.veiculoPlaca") { value("ABC1D23") }
            jsonPath("$.motorista.tempoMedioRespostaMinutos") { value(null) }
        }

        mockMvc.get("/api/usuarios/eu") { cookie(sessao) }.andExpect {
            status { isOk() }
            jsonPath("$.veiculoModelo") { value("Fiat Argo 1.0") }
            jsonPath("$.veiculoCor") { value("Prata") }
            jsonPath("$.veiculoPlaca") { value("ABC1D23") }
        }

        anunciar(sessao, anuncio(veiculoPlaca = "1234")).andExpect {
            status { isBadRequest() }
            jsonPath("$.codigo") { value("DADOS_INVALIDOS") }
            jsonPath("$.campos.veiculoPlaca") { exists() }
        }
    }

    @Test
    fun `viagem inexistente devolve 404`() {
        mockMvc.get("/api/viagens/999").andExpect {
            status { isNotFound() }
            jsonPath("$.codigo") { value("NAO_ENCONTRADO") }
        }
        mockMvc.get("/api/viagens/abc").andExpect {
            status { isBadRequest() }
            jsonPath("$.codigo") { value("DADOS_INVALIDOS") }
        }
    }

    private fun entrarComo(
        email: String = "ana@email.com",
        chavePix: String? = "chave-pix-ficticia",
        whatsapp: String? = "35900000000",
    ): Cookie {
        val sessao = cadastrar(email = email).cookieDeSessao()
        jdbcTemplate.update(
            "update usuarios set chave_pix = ?, whatsapp = ? where email = ?",
            chavePix,
            whatsapp,
            email,
        )
        return sessao
    }

    private fun anunciar(
        sessao: Cookie,
        corpo: String,
    ): ResultActionsDsl =
        mockMvc.post("/api/viagens") {
            comCsrf()
            cookie(sessao)
            contentType = MediaType.APPLICATION_JSON
            content = corpo
        }

    private fun anuncio(
        origemCidadeId: Long = LAVRAS,
        destinoCidadeId: Long = GUAPE,
        data: String = "2026-10-16",
        hora: String = "17:00",
        vagasTotal: Int = 3,
        temDivisaoDeCustos: Boolean = true,
        precoCentavos: Int? = 2500,
        pontoDeEncontro: String? = "Portaria da UFLA",
        pontoDeEncontroFixo: Boolean = true,
        veiculoModelo: String? = null,
        veiculoCor: String? = null,
        veiculoPlaca: String? = null,
        salvarVeiculoNoPerfil: Boolean = false,
    ): String =
        """
        {
          "origemCidadeId": $origemCidadeId,
          "destinoCidadeId": $destinoCidadeId,
          "data": "$data",
          "hora": "$hora",
          "vagasTotal": $vagasTotal,
          "temDivisaoDeCustos": $temDivisaoDeCustos,
          "precoCentavos": $precoCentavos,
          "pontoDeEncontro": ${pontoDeEncontro?.let { "\"$it\"" }},
          "pontoDeEncontroFixo": $pontoDeEncontroFixo,
          "veiculoModelo": ${veiculoModelo?.let { "\"$it\"" }},
          "veiculoCor": ${veiculoCor?.let { "\"$it\"" }},
          "veiculoPlaca": ${veiculoPlaca?.let { "\"$it\"" }},
          "salvarVeiculoNoPerfil": $salvarVeiculoNoPerfil
        }
        """.trimIndent()

    private companion object {
        const val LAVRAS = 3138203L
        const val GUAPE = 3128105L
    }
}
