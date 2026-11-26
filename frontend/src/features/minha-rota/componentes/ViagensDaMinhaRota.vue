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
/** Mora e estuda na mesma cidade: não há rota entre as duas, as caronas dela ficam na busca */
const mesmaCidade = computed(
  () => rotaCompleta.value && rota.value?.cidadeNatal?.id === rota.value?.cidadeEstudo?.id,
)

const sentidos = computed(() => {
  const r = rota.value
  if (!r?.cidadeNatal || !r.cidadeEstudo) return []
  return [
    {
      titulo: 'Para casa',
      ancora: 'para-casa',
      origem: r.cidadeEstudo,
      destino: r.cidadeNatal,
      viagens: r.paraCasa,
    },
    {
      titulo: 'De volta',
      ancora: 'de-volta',
      origem: r.cidadeNatal,
      destino: r.cidadeEstudo,
      viagens: r.deVolta,
    },
  ]
})

/** A busca da mesma rota a partir de hoje: sem viagem no dia, ela mostra as datas próximas */
function buscaDaRota(origem: CidadeResumo, destino: CidadeResumo) {
  return {
    name: 'resultados-da-busca',
    query: { origem: String(origem.id), destino: String(destino.id), data: hojeNoFuso() },
  }
}

/** A API manda até 5 por sentido; com 5, pode haver mais */
const LIMITE_POR_SENTIDO = 5

function contarCaronas(quantidade: number): string {
  if (quantidade === 0) return 'Sem carona'
  if (quantidade >= LIMITE_POR_SENTIDO) return `${LIMITE_POR_SENTIDO} ou mais`
  return quantidade === 1 ? '1 carona' : `${quantidade} caronas`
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
  <section class="grid gap-5" aria-labelledby="titulo-minha-rota">
    <h2 id="titulo-minha-rota" class="sr-only">Sua rota</h2>

    <p v-if="falhou" class="text-apoio" role="status">
      Não foi possível carregar as caronas da sua rota agora.
    </p>
    <p v-else-if="rota === null" class="text-apoio" role="status">Carregando a sua rota…</p>

    <div
      v-else-if="!rotaCompleta"
      class="grid gap-2 rounded-cartao border-2 border-dashed border-linha bg-superficie p-5"
    >
      <p class="font-extrabold">Sua rota aparece aqui</p>
      <p class="text-apoio">
        Diga no perfil de onde você é e onde estuda, e o início passa a mostrar as caronas entre as
        duas cidades, nos dois sentidos.
      </p>
      <RouterLink :to="{ name: 'perfil' }" class="link-de-texto">Cadastrar minha rota</RouterLink>
    </div>

    <div
      v-else-if="mesmaCidade"
      class="grid gap-2 rounded-cartao border-2 border-dashed border-linha bg-superficie p-5"
    >
      <p class="font-extrabold">Você mora e estuda em {{ rota.cidadeNatal?.nome }}</p>
      <p class="text-apoio">Para achar carona para outra cidade, use a busca.</p>
      <RouterLink :to="{ name: 'buscar' }" class="link-de-texto">Buscar carona</RouterLink>
    </div>

    <template v-else>
      <!--
        A placa de saída da cidade: os dois destinos da pessoa, cada um com quantas caronas tem.
        Tocar num destino desce até a lista dele.
      -->
      <nav class="placa-de-saida rounded-cartao bg-placa p-2 text-white" aria-label="Sua rota">
        <ul class="grid">
          <li
            v-for="(sentido, indice) in sentidos"
            :key="sentido.titulo"
            :class="indice > 0 && 'border-t-2 border-white/25'"
          >
            <a
              :href="`#${sentido.ancora}`"
              class="flex min-h-16 items-center gap-3 rounded-placa px-3 py-2 hover:bg-white/10"
            >
              <svg
                viewBox="0 0 24 24"
                class="size-7 shrink-0"
                :class="indice > 0 && '-scale-x-100'"
                fill="none"
                stroke="currentColor"
                stroke-width="2.75"
                stroke-linecap="round"
                stroke-linejoin="round"
                aria-hidden="true"
              >
                <path d="M6 21V12a5 5 0 0 1 5-5h8" />
                <path d="m15 3 4 4-4 4" />
              </svg>
              <span class="grid min-w-0 flex-1">
                <span class="text-[1.375rem] leading-tight font-extrabold break-words">
                  {{ sentido.destino.nome }}
                </span>
                <span class="text-[0.9375rem] font-semibold text-white/80">
                  {{ sentido.titulo }}
                </span>
              </span>
              <span class="shrink-0 text-right text-[0.9375rem] font-bold text-ipe-na-placa">
                {{ contarCaronas(sentido.viagens.length) }}
              </span>
            </a>
          </li>
        </ul>
      </nav>

      <div class="grid gap-8 md:grid-cols-2 md:gap-6">
        <div
          v-for="sentido in sentidos"
          :id="sentido.ancora"
          :key="sentido.titulo"
          class="grid scroll-mt-6 content-start gap-3"
        >
          <h3 class="text-[1.1875rem] leading-tight font-extrabold">
            {{ sentido.titulo }}:
            <span class="block text-[1rem] font-semibold text-apoio">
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
          <p v-else class="rounded-cartao border border-linha bg-superficie p-4 text-apoio">
            Nenhuma carona com vaga nos próximos 30 dias.
          </p>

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
      </div>
    </template>
  </section>
</template>

<style scoped>
.placa-de-saida {
  box-shadow:
    inset 0 0 0 3px var(--placa),
    inset 0 0 0 5px rgb(255 255 255 / 0.9);
}
</style>
