package br.com.devoltaaminhaterra.rota

import br.com.devoltaaminhaterra.cidade.CidadeResposta
import br.com.devoltaaminhaterra.viagem.ViagemEncontrada

/**
 * A rota da pessoa e as próximas viagens com vaga nos dois sentidos. Sem as duas cidades no perfil,
 * as listas vêm vazias e o início convida a cadastrar a rota.
 */
data class MinhaRota(
    val cidadeNatal: CidadeResposta?,
    val cidadeEstudo: CidadeResposta?,
    /** Da cidade onde estuda para a natal */
    val paraCasa: List<ViagemEncontrada>,
    /** Da cidade natal para a cidade onde estuda */
    val deVolta: List<ViagemEncontrada>,
)
