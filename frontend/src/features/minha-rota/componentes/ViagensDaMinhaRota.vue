<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'

import CartaoViagem from '@/features/viagens/componentes/CartaoViagem.vue'
import type { ViagemEncontrada } from '@/features/viagens/busca'
import type { CidadeResumo } from '@/lib/cidades'
import { formatarDia, hojeNoFuso } from '@/lib/utils/data'

import { buscarMinhaRota, type MinhaRota } from '../api'

/**
 * As caronas da rota da pessoa logo no início: "para casa" e "de volta", as próximas com vaga.
 * Sem as duas cidades no perfil, convida a cadastrar a rota em vez de mostrar uma lista vazia.
 */
const rota = ref<MinhaRota | null>(null)
const falhou = ref(false)

const rotaCompleta = computed(() => Boolean(rota.value?.cidadeNatal && rota.value?.cidadeEstudo))

const sentidos = computed(() => {
  const r = rota.value
  if (!r?.cidadeNatal || !r.cidadeEstudo) return []
  return [
    { titulo: 'Para casa', origem: r.cidadeEstudo, destino: r.cidadeNatal, viagens: r.paraCasa },
    { titulo: 'De volta', origem: r.cidadeNatal, destino: r.cidadeEstudo, viagens: r.deVolta },
  ]
})

/** A busca da mesma rota a partir de hoje: sem viagem no dia, ela mostra as datas próximas */
function buscaDaRota(origem: CidadeResumo, destino: CidadeResumo) {
  return {
    name: 'resultados-da-busca',
    query: { origem: String(origem.id), destino: String(destino.id), data: hojeNoFuso() },
  }
}

/** O dia aparece quando muda de uma viagem para a próxima, como nas datas próximas da busca */
function mostrarDia(viagens: ViagemEncontrada[], indice: number): boolean {
  return (
    indice === 0 ||
    formatarDia(viagens[indice]!.partidaEm) !== formatarDia(viagens[indice - 1]!.partidaEm)
  )
}

onMounted(async () => {
  try {
    rota.value = await buscarMinhaRota()
  } catch {
    falhou.value = true
  }
})
</script>

<template>
  <section class="grid gap-4" aria-labelledby="titulo-minha-rota">
    <h2 id="titulo-minha-rota" class="text-[1.25rem] leading-tight font-extrabold">Sua rota</h2>

    <p v-if="falhou" class="text-apoio" role="status">
      Não foi possível carregar as caronas da sua rota agora.
    </p>
    <p v-else-if="rota === null" class="text-apoio" role="status">Carregando a sua rota…</p>

    <div
      v-else-if="!rotaCompleta"
      class="grid gap-2 rounded-cartao border border-linha bg-superficie p-4"
    >
      <p>
        Diga no perfil de onde você é e onde estuda, e o início passa a mostrar as caronas entre as
        duas cidades, nos dois sentidos.
      </p>
      <RouterLink :to="{ name: 'perfil' }" class="link-de-texto">Cadastrar minha rota</RouterLink>
    </div>

    <template v-else>
      <div v-for="sentido in sentidos" :key="sentido.titulo" class="grid gap-3">
        <h3 class="text-[1.0625rem] font-extrabold">
          {{ sentido.titulo }}:
          <span class="font-semibold text-apoio">
            {{ sentido.origem.nome }}
            <span aria-hidden="true">→</span>
            <span class="sr-only">para</span>
            {{ sentido.destino.nome }}
          </span>
        </h3>

        <ul v-if="sentido.viagens.length" class="grid gap-3">
          <li v-for="(viagem, indice) in sentido.viagens" :key="viagem.id">
            <CartaoViagem :viagem="viagem" :mostrar-data="mostrarDia(sentido.viagens, indice)" />
          </li>
        </ul>
        <p v-else class="text-apoio">Nenhuma carona com vaga nos próximos 30 dias.</p>

        <RouterLink :to="buscaDaRota(sentido.origem, sentido.destino)" class="link-de-texto">
          <!-- Um só filho: o link é flex, e cada pedaço do texto viraria uma coluna -->
          <span>
            Buscar {{ sentido.origem.nome }}
            <span aria-hidden="true">→</span>
            <span class="sr-only">para</span>
            {{ sentido.destino.nome }} em outra data
          </span>
        </RouterLink>
      </div>
    </template>
  </section>
</template>
