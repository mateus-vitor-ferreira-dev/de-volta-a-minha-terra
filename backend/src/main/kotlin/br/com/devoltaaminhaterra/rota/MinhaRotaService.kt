package br.com.devoltaaminhaterra.rota

import br.com.devoltaaminhaterra.cidade.CidadeRepository
import br.com.devoltaaminhaterra.usuario.UsuarioService
import br.com.devoltaaminhaterra.viagem.BuscaDeViagensRepository
import br.com.devoltaaminhaterra.viagem.ViagemEncontrada
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Duration
import java.time.Instant

@Service
class MinhaRotaService(
    private val usuarioService: UsuarioService,
    private val cidadeRepository: CidadeRepository,
    private val buscaDeViagensRepository: BuscaDeViagensRepository,
    private val relogio: Clock,
) {
    /**
     * As próximas viagens com vaga entre a cidade onde a pessoa estuda e a natal, nos dois sentidos,
     * para ela abrir o app e já ver "sexta para casa, domingo de volta". As viagens dela mesma ficam
     * de fora: estão em "Minhas viagens".
     */
    @Transactional(readOnly = true)
    fun buscar(usuarioId: Long): MinhaRota {
        val usuario = usuarioService.buscarAtivoPorId(usuarioId)
        val natal = usuario.cidadeNatalId?.let { cidadeRepository.buscarPorId(it) }
        val estudo = usuario.cidadeEstudoId?.let { cidadeRepository.buscarPorId(it) }
        // Quem mora e estuda na mesma cidade não tem rota entre as duas: as caronas dele ficam na busca
        if (natal == null || estudo == null || natal.id == estudo.id) {
            return MinhaRota(natal, estudo, emptyList(), emptyList())
        }

        val agora = Instant.now(relogio)

        fun proximas(
            origem: Long,
            destino: Long,
        ): List<ViagemEncontrada> =
            buscaDeViagensRepository
                .buscarComVagas(origem, destino, agora, agora.plus(JANELA), agora)
                .filter { it.motoristaId != usuarioId }
                .take(VIAGENS_POR_SENTIDO)

        return MinhaRota(
            cidadeNatal = natal,
            cidadeEstudo = estudo,
            paraCasa = proximas(estudo.id, natal.id),
            deVolta = proximas(natal.id, estudo.id),
        )
    }

    private companion object {
        /** Quatro fins de semana à frente: o horizonte de quem planeja a volta para casa */
        val JANELA: Duration = Duration.ofDays(30)

        /** O início mostra as primeiras; o resto fica na busca */
        const val VIAGENS_POR_SENTIDO = 5
    }
}
