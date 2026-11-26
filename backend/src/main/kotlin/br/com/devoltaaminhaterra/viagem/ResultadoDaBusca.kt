package br.com.devoltaaminhaterra.viagem

import br.com.devoltaaminhaterra.cidade.CidadeResposta

/**
 * Resultado de `GET /api/viagens` (RF05). `noDia` traz as viagens com vaga na data pedida. Só
 * quando ela está vazia é que `datasProximas` traz as da mesma rota de até 2 dias antes e depois;
 * senão, vem vazia. As duas vazias: nenhuma viagem encontrada.
 *
 * Origem e destino vêm junto para a tela mostrar a rota mesmo sem nenhuma viagem.
 */
data class ResultadoDaBusca(
    val origem: CidadeResposta,
    val destino: CidadeResposta,
    /** A data pedida, no horário de Brasília (`AAAA-MM-DD`). */
    val data: String,
    val soDaMinhaFaculdade: Boolean,
    val noDia: List<ViagemEncontrada>,
    val datasProximas: List<ViagemEncontrada>,
)
