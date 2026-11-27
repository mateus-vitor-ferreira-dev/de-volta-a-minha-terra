package br.com.devoltaaminhaterra.usuario

import br.com.devoltaaminhaterra.reserva.StatusReserva
import br.com.devoltaaminhaterra.reserva.TesteDeReserva
import jakarta.servlet.http.Cookie
import org.junit.jupiter.api.Test
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.sql.Timestamp
import java.time.Duration
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class ExclusaoDeContaTest : TesteDeReserva() {
    @Test
    fun `excluir a conta apaga os dados pessoais, encerra as sessoes e o login deixa de funcionar`() {
        val sessao = entrarComo("bruno@email.com", whatsapp = "35988887777", nome = "Bruno Lima")
        val outroAparelho = entrar(email = "bruno@email.com").cookieDeSessao()
        jdbcTemplate.update(
            """
            update usuarios
            set foto_url = 'https://exemplo.com/b.jpg',
                curso = 'Agronomia',
                cidade_natal_id = 3128105,
                veiculo_modelo = 'Fiat Argo',
                veiculo_cor = 'Prata',
                veiculo_placa = 'ABC1D23'
            """.trimIndent(),
        )

        excluir(sessao).andExpect { status { isNoContent() } }

        mockMvc.get("/api/usuarios/eu") { cookie(sessao) }.andExpect { status { isUnauthorized() } }
        mockMvc.get("/api/usuarios/eu") { cookie(outroAparelho) }.andExpect { status { isUnauthorized() } }
        entrar(email = "bruno@email.com").andExpect { status { isUnauthorized() } }

        val linha = jdbcTemplate.queryForMap("select * from usuarios where id = 1")
        assertEquals("Conta excluída", linha["nome"])
        assertEquals("excluida-1@conta-excluida.invalid", linha["email"])
        val camposApagados =
            listOf(
                "whatsapp",
                "chave_pix",
                "foto_url",
                "curso",
                "cidade_natal_id",
                "veiculo_modelo",
                "veiculo_cor",
                "veiculo_placa",
            )
        for (campo in camposApagados) {
            assertNull(linha[campo], campo)
        }
        assertNotNull(linha["removido_em"])
        assertEquals(
            0,
            jdbcTemplate.queryForObject(
                "select count(*) from spring_session where principal_name = '1'",
                Int::class.java,
            ),
        )
    }

    @Test
    fun `senha errada ou faltando nao exclui nada`() {
        val sessao = entrarComo("bruno@email.com")

        excluir(sessao, senha = "outra-senha").andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.senha") { value("Senha incorreta") }
        }
        excluir(sessao, corpo = "{}").andExpect {
            status { isBadRequest() }
            jsonPath("$.campos.senha") { value("Digite sua senha para confirmar") }
        }
        mockMvc.get("/api/usuarios/eu") { cookie(sessao) }.andExpect { status { isOk() } }
    }

    @Test
    fun `o que ainda ia acontecer e cancelado, e o historico fica sem dados pessoais`() {
        val ana = entrarComo("ana@email.com")
        val bruno = entrarComo("bruno@email.com", nome = "Bruno Lima")
        // Viagem antiga em que o Bruno foi passageiro: fica no histórico
        val antiga = anunciarViagem(motorista = ana, data = "2026-10-02")
        val reservaAntiga = idDe(reservar(bruno, antiga, vagas = 1))
        relogio.avancar(Duration.ofDays(2))
        // Viagem futura da Ana com o Bruno, e viagem futura do Bruno com a Carla
        val daAna = anunciarViagem(motorista = ana, data = "2026-10-20")
        val reservaFutura = idDe(reservar(bruno, daAna, vagas = 2))
        val doBruno = anunciarViagem(motorista = bruno, data = "2026-10-21")
        val carla = entrarComo("carla@email.com")
        val reservaDaCarla = idDe(reservar(carla, doBruno, vagas = 1))

        excluir(bruno).andExpect { status { isNoContent() } }

        // A vaga que o Bruno ocupava na viagem da Ana volta
        mockMvc.get("/api/viagens/$daAna").andExpect { jsonPath("$.vagasLivres") { value(3) } }
        assertEquals(StatusReserva.CANCELADA, reservaRepository.findById(reservaFutura).get().status)
        // A viagem que o Bruno ia dirigir é cancelada, e a Carla vê isso na lista dela
        mockMvc.get("/api/viagens/$doBruno").andExpect { jsonPath("$.status") { value("CANCELADA") } }
        mockMvc.get("/api/usuarios/eu/reservas") { cookie(carla) }.andExpect {
            jsonPath("$[0].id") { value(reservaDaCarla.toInt()) }
            jsonPath("$[0].status") { value("CANCELADA") }
            jsonPath("$[0].viagem.motorista.nome") { value("Conta excluída") }
        }
        // A reserva antiga continua, sem nada que identifique o Bruno
        assertEquals(StatusReserva.CONFIRMADA, reservaRepository.findById(reservaAntiga).get().status)
        mockMvc.get("/api/viagens/$antiga/passageiros") { cookie(ana) }.andExpect {
            jsonPath("$[0].passageiro.nome") { value("Conta excluída") }
            jsonPath("$[0].passageiro.whatsapp") { value(null) }
        }
    }

    @Test
    fun `o e-mail fica livre para uma conta nova`() {
        val sessao = entrarComo("bruno@email.com")
        excluir(sessao)

        cadastrar(email = "bruno@email.com").andExpect { status { isCreated() } }
    }

    @Test
    fun `excluir a conta apaga o email institucional, limpa a fila e libera o email para nova conta`() {
        val ana = entrarComo("ana@email.com")
        val bruno = entrarComo("bruno@email.com", nome = "Bruno Lima")
        val brunoId =
            jdbcTemplate.queryForObject(
                "select id from usuarios where email = 'bruno@email.com'",
                Long::class.java,
            )!!
        val faculdadeUfla =
            jdbcTemplate.queryForObject(
                "select faculdade_id from dominios_institucionais where dominio = 'ufla.br'",
                Long::class.java,
            )!!
        val agora = Timestamp.from(relogio.instant())
        jdbcTemplate.update(
            """
            insert into verificacoes_universitarias
                (usuario_id, email_institucional, dominio, faculdade_id, curso, token_hash,
                 status, token_expira_em, verificado_em, criado_em, atualizado_em)
            values (?, 'bruno@ufla.br', 'ufla.br', ?, 'Agronomia', ?, 'VERIFICADO', ?, ?, ?, ?)
            """.trimIndent(),
            brunoId,
            faculdadeUfla,
            "a".repeat(64),
            Timestamp.from(relogio.instant().plusSeconds(86_400)),
            agora,
            agora,
            agora,
        )
        jdbcTemplate.update(
            """
            insert into emails_pendentes
                (destinatario, assunto, corpo_html, corpo_texto, proxima_tentativa_em, criado_em, atualizado_em)
            values ('bruno@ufla.br', 'Confirme', '<p>oi</p>', 'oi', ?, ?, ?),
                   ('outro@ufla.br', 'Confirme', '<p>oi</p>', 'oi', ?, ?, ?)
            """.trimIndent(),
            agora,
            agora,
            agora,
            agora,
            agora,
            agora,
        )
        val antiga = anunciarViagem(motorista = ana, data = "2026-10-02")
        reservar(bruno, antiga, vagas = 1).andExpect { status { isCreated() } }
        relogio.avancar(Duration.ofDays(2))

        excluir(bruno).andExpect { status { isNoContent() } }

        assertEquals(
            0,
            jdbcTemplate.queryForObject(
                "select count(*) from verificacoes_universitarias where usuario_id = ?",
                Int::class.java,
                brunoId,
            ),
        )
        assertEquals(
            0,
            jdbcTemplate.queryForObject(
                "select count(*) from emails_pendentes where destinatario = 'bruno@ufla.br'",
                Int::class.java,
            ),
        )
        assertEquals(
            1,
            jdbcTemplate.queryForObject(
                "select count(*) from emails_pendentes where destinatario = 'outro@ufla.br'",
                Int::class.java,
            ),
        )
        mockMvc.get("/api/viagens/$antiga/passageiros") { cookie(ana) }.andExpect {
            jsonPath("$[0].passageiro.nome") { value("Conta excluída") }
            jsonPath("$[0].passageiro.verificacaoUniversitaria") { value(null) }
        }

        val novaConta = cadastrar(email = "bruno.novo@email.com").cookieDeSessao()
        mockMvc
            .post("/api/verificacoes-universitarias") {
                comCsrf()
                cookie(novaConta)
                contentType = MediaType.APPLICATION_JSON
                content =
                    """{"emailInstitucional":"bruno@ufla.br","faculdadeId":$faculdadeUfla,"curso":"Agronomia"}"""
            }.andExpect { status { isAccepted() } }
    }

    @Test
    fun `sem sessao devolve 401`() {
        mockMvc
            .delete("/api/usuarios/eu") {
                comCsrf()
                contentType = MediaType.APPLICATION_JSON
                content = """{"senha":"senha-segura"}"""
            }.andExpect { status { isUnauthorized() } }
    }

    private fun excluir(
        sessao: Cookie,
        senha: String = "senha-segura",
        corpo: String = """{"senha":"$senha"}""",
    ): ResultActionsDsl =
        mockMvc.delete("/api/usuarios/eu") {
            comCsrf()
            cookie(sessao)
            contentType = MediaType.APPLICATION_JSON
            content = corpo
        }
}
