package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.TesteDeApi
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.get
import java.security.MessageDigest
import java.sql.Timestamp
import java.time.Instant
import java.time.LocalDate
import kotlin.test.assertEquals

/**
 * O relógio dos testes começa em 2026-10-01T12:00:00Z: quinta-feira, 9h no horário de Brasília
 * (UTC-3). As viagens entram direto no banco para controlar status e horário de partida.
 */
class BuscaDeViagensControllerTest : TesteDeApi() {
    @Autowired
    private lateinit var jdbcTemplate: JdbcTemplate

    @Autowired
    private lateinit var buscaDeViagensRepository: BuscaDeViagensRepository

    private var motoristaId = 0L

    @BeforeEach
    fun cadastrarMotorista() {
        motoristaId = inserirMotorista("Ana Souza")
    }

    @Test
    fun `lista as viagens com vaga no dia de Brasilia ordenadas por horario`() {
        inserirViagem("2026-10-16T20:00:00Z", vagasTotal = 3, precoCentavos = 2500)
        inserirViagem("2026-10-16T11:00:00Z", vagasTotal = 2, precoCentavos = 0)
        // 23h do dia 16 em Brasília, já dia 17 em UTC: é do dia 16
        inserirViagem("2026-10-17T02:00:00Z")
        // 23h do dia 15 em Brasília, já dia 16 em UTC: não é do dia 16
        inserirViagem("2026-10-16T02:00:00Z")

        buscar(data = "2026-10-16").andExpect {
            status { isOk() }
            jsonPath("$.data") { value("2026-10-16") }
            jsonPath("$.origem.nome") { value("Lavras") }
            jsonPath("$.destino.nome") { value("Guapé") }
            jsonPath("$.noDia.length()") { value(3) }
            jsonPath("$.noDia[0].partidaEm") { value("2026-10-16T11:00:00Z") }
            jsonPath("$.noDia[0].vagasLivres") { value(2) }
            jsonPath("$.noDia[0].temDivisaoDeCustos") { value(false) }
            jsonPath("$.noDia[0].precoCentavos") { value(0) }
            jsonPath("$.noDia[0].nomeDoMotorista") { value("Ana Souza") }
            jsonPath("$.noDia[0].origem.uf") { value("MG") }
            jsonPath("$.noDia[1].partidaEm") { value("2026-10-16T20:00:00Z") }
            jsonPath("$.noDia[1].vagasLivres") { value(3) }
            jsonPath("$.noDia[1].precoCentavos") { value(2500) }
            jsonPath("$.noDia[2].partidaEm") { value("2026-10-17T02:00:00Z") }
            jsonPath("$.datasProximas.length()") { value(0) }
        }
    }

    @Test
    fun `nao traz viagem cancelada, concluida, ja partida ou de outra rota`() {
        val prevista = inserirViagem("2026-10-01T20:00:00Z")
        inserirViagem("2026-10-01T21:00:00Z", status = "CANCELADA")
        inserirViagem("2026-10-01T22:00:00Z", status = "CONCLUIDA")
        // Hoje às 8h em Brasília: partiu uma hora antes do relógio
        inserirViagem("2026-10-01T11:00:00Z")
        // Sentido contrário e outro destino
        inserirViagem("2026-10-01T20:00:00Z", origem = GUAPE, destino = LAVRAS)
        inserirViagem("2026-10-01T20:00:00Z", destino = PERDOES)

        buscar(data = "2026-10-01").andExpect {
            status { isOk() }
            jsonPath("$.noDia.length()") { value(1) }
            jsonPath("$.noDia[0].id") { value(prevista) }
            jsonPath("$.datasProximas.length()") { value(0) }
        }
    }

    @Test
    fun `sem viagem no dia traz as da mesma rota de ate 2 dias antes e depois`() {
        inserirViagem("2026-10-13T20:00:00Z")
        inserirViagem("2026-10-18T20:00:00Z")
        inserirViagem("2026-10-14T20:00:00Z")
        inserirViagem("2026-10-17T11:00:00Z")
        inserirViagem("2026-10-15T20:00:00Z")
        inserirViagem("2026-10-19T20:00:00Z")
        // Do dia, mas cancelada: o dia continua vazio
        inserirViagem("2026-10-16T20:00:00Z", status = "CANCELADA")
        inserirViagem("2026-10-16T20:00:00Z", origem = GUAPE, destino = LAVRAS)

        buscar(data = "2026-10-16").andExpect {
            status { isOk() }
            jsonPath("$.noDia.length()") { value(0) }
            jsonPath("$.datasProximas.length()") { value(4) }
            jsonPath("$.datasProximas[0].partidaEm") { value("2026-10-14T20:00:00Z") }
            jsonPath("$.datasProximas[1].partidaEm") { value("2026-10-15T20:00:00Z") }
            jsonPath("$.datasProximas[2].partidaEm") { value("2026-10-17T11:00:00Z") }
            jsonPath("$.datasProximas[3].partidaEm") { value("2026-10-18T20:00:00Z") }
        }
    }

    @Test
    fun `datas proximas nao incluem o que ja passou`() {
        inserirViagem("2026-09-30T20:00:00Z")
        inserirViagem("2026-10-01T11:00:00Z")
        inserirViagem("2026-10-01T20:00:00Z")
        inserirViagem("2026-10-03T20:00:00Z")

        buscar(data = "2026-10-02").andExpect {
            status { isOk() }
            jsonPath("$.noDia.length()") { value(0) }
            jsonPath("$.datasProximas.length()") { value(2) }
            jsonPath("$.datasProximas[0].partidaEm") { value("2026-10-01T20:00:00Z") }
            jsonPath("$.datasProximas[1].partidaEm") { value("2026-10-03T20:00:00Z") }
        }
    }

    @Test
    fun `sem viagem no dia nem nas datas proximas devolve as duas listas vazias`() {
        inserirViagem("2026-10-20T20:00:00Z")

        buscar(data = "2026-10-16").andExpect {
            status { isOk() }
            jsonPath("$.data") { value("2026-10-16") }
            jsonPath("$.origem.id") { value(LAVRAS) }
            jsonPath("$.destino.id") { value(GUAPE) }
            jsonPath("$.noDia.length()") { value(0) }
            jsonPath("$.datasProximas.length()") { value(0) }
        }
    }

    @Test
    fun `consulta de datas proximas exclui explicitamente o dia solicitado`() {
        val diaAnterior = inserirViagem("2026-10-15T20:00:00Z")
        inserirViagem("2026-10-16T20:00:00Z")
        val diaPosterior = inserirViagem("2026-10-17T20:00:00Z")

        val resultados =
            buscaDeViagensRepository.buscarComVagas(
                origemCidadeId = LAVRAS,
                destinoCidadeId = GUAPE,
                inicio = Instant.parse("2026-10-14T03:00:00Z"),
                fim = Instant.parse("2026-10-19T03:00:00Z"),
                agora = relogio.instant(),
                excluirDia = LocalDate.parse("2026-10-16"),
            )

        assertEquals(listOf(diaAnterior, diaPosterior), resultados.map { it.id })
    }

    @Test
    fun `traz o ponto de encontro e o curso e a cidade natal do motorista`() {
        jdbcTemplate.update(
            "update usuarios set curso = 'Agronomia', cidade_natal_id = ? where id = ?",
            GUAPE,
            motoristaId,
        )
        inserirViagem("2026-10-16T20:00:00Z", pontoDeEncontro = "Portaria principal da UFLA")

        buscar(data = "2026-10-16").andExpect {
            status { isOk() }
            jsonPath("$.noDia[0].pontoDeEncontro") { value("Portaria principal da UFLA") }
            jsonPath("$.noDia[0].cursoDoMotorista") { value("Agronomia") }
            jsonPath("$.noDia[0].cidadeNatalDoMotorista.nome") { value("Guapé") }
            jsonPath("$.noDia[0].cidadeNatalDoMotorista.uf") { value("MG") }
        }
    }

    @Test
    fun `sem curso, cidade natal e ponto de encontro esses campos vem nulos`() {
        inserirViagem("2026-10-16T20:00:00Z")

        buscar(data = "2026-10-16").andExpect {
            status { isOk() }
            jsonPath("$.noDia[0].pontoDeEncontro") { value(null) }
            jsonPath("$.noDia[0].cursoDoMotorista") { value(null) }
            jsonPath("$.noDia[0].cidadeNatalDoMotorista") { value(null) }
        }
    }

    @Test
    fun `traz politica do ponto de encontro, tipo de confirmacao e tempo de resposta do motorista`() {
        val motoristaExperiente = inserirMotorista("Carlos Silva", "carlos@email.com")
        // Duas viagens passadas não canceladas habilitam o indicador de SLA de resposta
        inserirViagem("2026-09-20T20:00:00Z", motoristaId = motoristaExperiente)
        inserirViagem("2026-09-25T20:00:00Z", motoristaId = motoristaExperiente)

        inserirViagem(
            "2026-10-16T19:00:00Z",
            pontoDeEncontro = "Portaria principal da UFLA",
            pontoDeEncontroFixo = false,
            motoristaId = motoristaId,
        )
        inserirViagem(
            "2026-10-16T20:00:00Z",
            pontoDeEncontro = "Posto da saída",
            pontoDeEncontroFixo = true,
            motoristaId = motoristaExperiente,
        )

        buscar(data = "2026-10-16").andExpect {
            status { isOk() }
            jsonPath("$.noDia.length()") { value(2) }
            jsonPath("$.noDia[0].pontoDeEncontroFixo") { value(false) }
            jsonPath("$.noDia[0].tipoConfirmacao") { value("IMEDIATA") }
            jsonPath("$.noDia[0].tempoMedioRespostaMinutos") { value(null) }
            jsonPath("$.noDia[1].pontoDeEncontroFixo") { value(true) }
            jsonPath("$.noDia[1].tipoConfirmacao") { value("IMEDIATA") }
            jsonPath("$.noDia[1].tempoMedioRespostaMinutos") { value(15) }
        }
    }

    @Test
    fun `filtro de faculdade mostra somente motoristas verificados no mesmo dominio`() {
        val sessaoPassageiro = cadastrar(email = "passageira@email.com").cookieDeSessao()
        val passageiroId =
            jdbcTemplate.queryForObject(
                "select id from usuarios where email = 'passageira@email.com'",
                Long::class.java,
            )!!
        val faculdadeUfla = faculdadeId("ufla.br")
        inserirVerificacao(passageiroId, "passageira@ufla.br", "ufla.br", faculdadeUfla, "b")

        val motoristaDaUsp = inserirMotorista("Bruna Souza", "bruna@usp-user.test")
        inserirVerificacao(motoristaId, "motorista@ufla.br", "ufla.br", faculdadeUfla, "c")
        inserirVerificacao(motoristaDaUsp, "motorista@usp.br", "usp.br", faculdadeId("usp.br"), "d")
        val viagemDaUfla = inserirViagem("2026-10-16T20:00:00Z")
        inserirViagem("2026-10-16T21:00:00Z", motoristaId = motoristaDaUsp)

        mockMvc
            .get("/api/viagens") {
                cookie(sessaoPassageiro)
                param("origem", "$LAVRAS")
                param("destino", "$GUAPE")
                param("data", "2026-10-16")
                param("soDaMinhaFaculdade", "true")
            }.andExpect {
                status { isOk() }
                jsonPath("$.soDaMinhaFaculdade") { value(true) }
                jsonPath("$.noDia.length()") { value(1) }
                jsonPath("$.noDia[0].id") { value(viagemDaUfla) }
                jsonPath("$.noDia[0].verificacaoUniversitariaDoMotorista.faculdadeNome") { exists() }
            }
    }

    @Test
    fun `filtro de faculdade tambem restringe as datas proximas`() {
        val sessao = cadastrar(email = "passageira@email.com").cookieDeSessao()
        val passageiroId =
            jdbcTemplate.queryForObject(
                "select id from usuarios where email = 'passageira@email.com'",
                Long::class.java,
            )!!
        inserirVerificacao(passageiroId, "passageira@ufla.br", "ufla.br", faculdadeId("ufla.br"), "e")

        val motoristaDaUfla = inserirMotorista("Bruna Souza", "bruna@ufla-user.test")
        val motoristaDaUsp = inserirMotorista("Caio Lima", "caio@usp-user.test")
        inserirVerificacao(motoristaDaUfla, "bruna@ufla.br", "ufla.br", faculdadeId("ufla.br"), "f")
        inserirVerificacao(motoristaDaUsp, "caio@usp.br", "usp.br", faculdadeId("usp.br"), "g")
        val viagemDaUfla = inserirViagem("2026-10-15T20:00:00Z", motoristaId = motoristaDaUfla)
        inserirViagem("2026-10-17T20:00:00Z", motoristaId = motoristaDaUsp)

        mockMvc
            .get("/api/viagens") {
                cookie(sessao)
                param("origem", "$LAVRAS")
                param("destino", "$GUAPE")
                param("data", "2026-10-16")
                param("soDaMinhaFaculdade", "true")
            }.andExpect {
                status { isOk() }
                jsonPath("$.noDia.length()") { value(0) }
                jsonPath("$.datasProximas.length()") { value(1) }
                jsonPath("$.datasProximas[0].id") { value(viagemDaUfla) }
            }
    }

    @Test
    fun `filtro de faculdade exige passageiro com selo confirmado`() {
        val sessao = cadastrar(email = "sem-selo@email.com").cookieDeSessao()

        mockMvc
            .get("/api/viagens") {
                cookie(sessao)
                param("origem", "$LAVRAS")
                param("destino", "$GUAPE")
                param("data", "2026-10-16")
                param("soDaMinhaFaculdade", "true")
            }.andExpect {
                status { isForbidden() }
                jsonPath("$.codigo") { value("FACULDADE_NAO_VERIFICADA") }
            }
    }

    @Test
    fun `filtro de faculdade sem sessao devolve 401`() {
        mockMvc
            .get("/api/viagens") {
                param("origem", "$LAVRAS")
                param("destino", "$GUAPE")
                param("data", "2026-10-16")
                param("soDaMinhaFaculdade", "true")
            }.andExpect {
                status { isUnauthorized() }
                jsonPath("$.codigo") { value("NAO_AUTENTICADO") }
            }
    }

    @Test
    fun `filtro de faculdade oculta motorista sem selo e inclui subdominio da mesma faculdade`() {
        val sessao = cadastrar(email = "passageira@email.com").cookieDeSessao()
        val passageiroId =
            jdbcTemplate.queryForObject(
                "select id from usuarios where email = 'passageira@email.com'",
                Long::class.java,
            )!!
        val faculdadeUfla = faculdadeId("ufla.br")
        inserirVerificacao(passageiroId, "passageira@ufla.br", "ufla.br", faculdadeUfla, "h")

        val motoristaSubdominio = inserirMotorista("Carla Lima", "carla@email.com")
        inserirVerificacao(motoristaSubdominio, "carla@estudante.ufla.br", "estudante.ufla.br", faculdadeUfla, "i")
        // motoristaId (Ana) não tem verificação universitária
        inserirViagem("2026-10-16T19:00:00Z", motoristaId = motoristaId)
        val viagemMesmaFaculdade = inserirViagem("2026-10-16T20:00:00Z", motoristaId = motoristaSubdominio)

        mockMvc
            .get("/api/viagens") {
                cookie(sessao)
                param("origem", "$LAVRAS")
                param("destino", "$GUAPE")
                param("data", "2026-10-16")
                param("soDaMinhaFaculdade", "true")
            }.andExpect {
                status { isOk() }
                jsonPath("$.noDia.length()") { value(1) }
                jsonPath("$.noDia[0].id") { value(viagemMesmaFaculdade) }
            }
    }

    @Test
    fun `busca e publica e nao expoe WhatsApp, Pix nem e-mail do motorista`() {
        jdbcTemplate.update(
            "update usuarios set whatsapp = '35999990000', chave_pix = 'ana-pix-ficticia' where id = ?",
            motoristaId,
        )
        inserirViagem("2026-10-16T20:00:00Z")

        val corpo =
            buscar(data = "2026-10-16")
                .andExpect {
                    status { isOk() }
                    jsonPath("$.noDia.length()") { value(1) }
                }.andReturn()
                .response.contentAsString
        assertEquals(false, corpo.contains("35999990000"))
        assertEquals(false, corpo.contains("ana-pix-ficticia"))
        assertEquals(false, corpo.contains("ana@email.com"))
    }

    @Test
    fun `sem origem, destino e data devolve 400 com cada campo`() {
        mockMvc.get("/api/viagens").andExpect {
            status { isBadRequest() }
            jsonPath("$.codigo") { value("DADOS_INVALIDOS") }
            jsonPath("$.campos.origem") { value("Informe a cidade de origem") }
            jsonPath("$.campos.destino") { value("Informe a cidade de destino") }
            jsonPath("$.campos.data") { value("Informe a data") }
        }
    }

    @Test
    fun `origem igual ao destino, cidade inexistente e data fora do formato devolvem 400`() {
        buscar(origem = "$LAVRAS", destino = "$LAVRAS").andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.destino") { value("O destino precisa ser diferente da origem") }
        }
        buscar(origem = "9999999").andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.origem") { value("Cidade de origem não encontrada") }
        }
        buscar(destino = "abc").andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.destino") { value("Cidade de destino não encontrada") }
        }
        buscar(data = "16/10/2026").andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.data") { value("Data inválida. Use o formato AAAA-MM-DD") }
        }
        buscar(data = "2026-02-30").andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.data") { exists() }
        }
    }

    private fun buscar(
        origem: String = "$LAVRAS",
        destino: String = "$GUAPE",
        data: String = "2026-10-16",
    ): ResultActionsDsl =
        mockMvc.get("/api/viagens") {
            param("origem", origem)
            param("destino", destino)
            param("data", data)
        }

    private fun inserirMotorista(
        nome: String,
        email: String = "ana@email.com",
    ): Long =
        jdbcTemplate.queryForObject(
            """
            insert into usuarios (nome, email, senha_hash, termos_aceitos_em)
            values (?, ?, 'hash-ficticio', now())
            returning id
            """.trimIndent(),
            Long::class.java,
            nome,
            email,
        )!!

    /** Devolve o id da viagem. Com preço, tem divisão de custos; sem preço, é gratuita. */
    private fun inserirViagem(
        partidaEm: String,
        origem: Long = LAVRAS,
        destino: Long = GUAPE,
        status: String = "PUBLICADA",
        vagasTotal: Int = 3,
        precoCentavos: Int = 2500,
        pontoDeEncontro: String? = null,
        pontoDeEncontroFixo: Boolean = true,
        motoristaId: Long = this.motoristaId,
    ): Long =
        jdbcTemplate.queryForObject(
            """
            insert into viagens (motorista_id, origem_cidade_id, destino_cidade_id, partida_em, vagas_total,
                                 tem_divisao_de_custos, preco_centavos, status, ponto_de_encontro,
                                 ponto_de_encontro_fixo)
            values (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            returning id
            """.trimIndent(),
            Long::class.java,
            motoristaId,
            origem,
            destino,
            Timestamp.from(Instant.parse(partidaEm)),
            vagasTotal,
            precoCentavos > 0,
            precoCentavos,
            status,
            pontoDeEncontro,
            pontoDeEncontroFixo,
        )!!

    private fun faculdadeId(dominio: String): Long =
        jdbcTemplate.queryForObject(
            "select faculdade_id from dominios_institucionais where dominio = ?",
            Long::class.java,
            dominio,
        )!!

    private fun inserirVerificacao(
        usuarioId: Long,
        email: String,
        dominio: String,
        faculdadeId: Long,
        sufixoHash: String,
    ) {
        jdbcTemplate.update(
            """
            insert into verificacoes_universitarias
                (usuario_id, email_institucional, dominio, faculdade_id, curso, token_hash,
                 status, token_expira_em, verificado_em, criado_em, atualizado_em)
            values (?, ?, ?, ?, 'Agronomia', ?, 'VERIFICADO', ?, ?, ?, ?)
            """.trimIndent(),
            usuarioId,
            email,
            dominio,
            faculdadeId,
            MessageDigest
                .getInstance(
                    "SHA-256",
                ).digest(sufixoHash.toByteArray())
                .joinToString("") { "%02x".format(it) },
            Timestamp.from(relogio.instant().plusSeconds(86_400)),
            Timestamp.from(relogio.instant()),
            Timestamp.from(relogio.instant()),
            Timestamp.from(relogio.instant()),
        )
    }

    private companion object {
        const val LAVRAS = 3138203L
        const val GUAPE = 3128105L
        const val PERDOES = 3149903L
    }
}
