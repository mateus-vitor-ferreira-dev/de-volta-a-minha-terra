package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.cidade.CidadeRepository
import br.com.devoltaaminhaterra.cidade.CidadeResposta
import br.com.devoltaaminhaterra.compartilhado.erro.ErroDeNegocio
import br.com.devoltaaminhaterra.compartilhado.tempo.HorarioDeBrasilia
import br.com.devoltaaminhaterra.verificacao.VerificacaoUniversitariaRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeParseException

@Service
class BuscaDeViagensService(
    private val buscaDeViagensRepository: BuscaDeViagensRepository,
    private val verificacaoUniversitariaRepository: VerificacaoUniversitariaRepository,
    private val cidadeRepository: CidadeRepository,
    private val relogio: Clock,
) {
    /**
     * RF05: viagens com vaga na rota e no dia pedidos (dia de Brasília), por horário. Sem nenhuma
     * no dia, as da mesma rota de até [DIAS_PROXIMOS] dias antes e depois, por data e horário.
     *
     * Os parâmetros chegam como texto para que, faltando ou fora do formato, a resposta seja o 400
     * de sempre, com a mensagem de cada campo.
     */
    @Transactional(readOnly = true)
    fun buscar(
        origem: String?,
        destino: String?,
        data: String?,
        soDaMinhaFaculdade: Boolean,
        usuarioId: Long?,
    ): ResultadoDaBusca {
        val erros = mutableMapOf<String, String>()
        val cidadeDeOrigem = lerCidade(origem, "origem", erros)
        val cidadeDeDestino = lerCidade(destino, "destino", erros)
        val dia = lerData(data, erros)
        if (cidadeDeOrigem != null && cidadeDeOrigem.id == cidadeDeDestino?.id) {
            erros["destino"] = "O destino precisa ser diferente da origem"
        }
        if (erros.isNotEmpty() || cidadeDeOrigem == null || cidadeDeDestino == null || dia == null) {
            throw ErroDeNegocio(HttpStatus.BAD_REQUEST, "DADOS_INVALIDOS", "Confira os campos destacados", erros)
        }

        val agora = Instant.now(relogio)
        val dominioInstitucional =
            if (soDaMinhaFaculdade) {
                val id =
                    usuarioId ?: throw ErroDeNegocio(
                        HttpStatus.UNAUTHORIZED,
                        "NAO_AUTENTICADO",
                        "Entre na sua conta para filtrar pela faculdade",
                    )
                verificacaoUniversitariaRepository.buscarDominioVerificado(id)
                    ?: throw ErroDeNegocio(
                        HttpStatus.FORBIDDEN,
                        "FACULDADE_NAO_VERIFICADA",
                        "Confirme seu e-mail universitário para usar este filtro",
                    )
            } else {
                null
            }
        val noDia =
            buscarEntre(
                cidadeDeOrigem.id,
                cidadeDeDestino.id,
                dia,
                dia,
                agora,
                dominioInstitucional = dominioInstitucional,
            )
        // Só procura nas datas próximas quando o dia está vazio; o repositório exclui o dia pedido.
        val datasProximas =
            if (noDia.isEmpty()) {
                buscarEntre(
                    cidadeDeOrigem.id,
                    cidadeDeDestino.id,
                    dia.minusDays(DIAS_PROXIMOS),
                    dia.plusDays(DIAS_PROXIMOS),
                    agora,
                    excluirDia = dia,
                    dominioInstitucional = dominioInstitucional,
                )
            } else {
                emptyList()
            }
        return ResultadoDaBusca(
            cidadeDeOrigem,
            cidadeDeDestino,
            dia.toString(),
            soDaMinhaFaculdade,
            noDia,
            datasProximas,
        )
    }

    /** Viagens com vaga do primeiro ao último dia, inclusive, no horário de Brasília. */
    private fun buscarEntre(
        origemCidadeId: Long,
        destinoCidadeId: Long,
        primeiroDia: LocalDate,
        ultimoDia: LocalDate,
        agora: Instant,
        excluirDia: LocalDate? = null,
        dominioInstitucional: String? = null,
    ): List<ViagemEncontrada> =
        buscaDeViagensRepository.buscarComVagas(
            origemCidadeId,
            destinoCidadeId,
            inicio = HorarioDeBrasilia.paraInstante(primeiroDia, LocalTime.MIDNIGHT),
            fim = HorarioDeBrasilia.paraInstante(ultimoDia.plusDays(1), LocalTime.MIDNIGHT),
            agora = agora,
            excluirDia = excluirDia,
            dominioInstitucional = dominioInstitucional,
        )

    /** `campo` é "origem" ou "destino", o nome do parâmetro e da chave em `campos`. */
    private fun lerCidade(
        texto: String?,
        campo: String,
        erros: MutableMap<String, String>,
    ): CidadeResposta? {
        if (texto.isNullOrBlank()) {
            erros[campo] = "Informe a cidade de $campo"
            return null
        }
        val cidade = texto.trim().toLongOrNull()?.let { cidadeRepository.buscarPorId(it) }
        if (cidade == null) erros[campo] = "Cidade de $campo não encontrada"
        return cidade
    }

    private fun lerData(
        texto: String?,
        erros: MutableMap<String, String>,
    ): LocalDate? {
        if (texto.isNullOrBlank()) {
            erros["data"] = "Informe a data"
            return null
        }
        return try {
            LocalDate.parse(texto.trim())
        } catch (_: DateTimeParseException) {
            erros["data"] = "Data inválida. Use o formato AAAA-MM-DD"
            null
        }
    }

    private companion object {
        /** Quantos dias antes e depois da data pedida entram nas datas próximas. */
        const val DIAS_PROXIMOS = 2L
    }
}
