<script setup lang="ts">
import { RouterLink } from 'vue-router'

import { formatarDia, formatarHora } from '@/lib/utils/data'

import type { ViagemEncontrada } from '../busca'
import { descreverValor, descreverVagas } from '../formatacao'

/**
 * Viagem na lista de resultados (wireframe 04): hora, valor, motorista e vagas. Leva aos detalhes.
 * Nas datas próximas, `mostrarData` põe o dia em destaque no topo do cartão.
 */
defineProps<{
  viagem: ViagemEncontrada
  mostrarData?: boolean
}>()
</script>

<template>
  <RouterLink
    :to="{ name: 'viagem', params: { id: viagem.id } }"
    class="grid gap-1.5 rounded-cartao border border-linha bg-superficie p-4 transition-colors duration-150 hover:border-placa-texto"
  >
    <!-- O dia como selo, igual ao wireframe 04: separa as viagens de datas diferentes -->
    <p
      v-if="mostrarData"
      class="justify-self-start rounded-full bg-terra/12 px-3 py-0.5 text-[0.9375rem] font-bold whitespace-nowrap text-terra"
    >
      {{ formatarDia(viagem.partidaEm) }}
    </p>
    <div class="flex flex-wrap items-baseline justify-between gap-x-3">
      <p class="text-[1.625rem] leading-tight font-extrabold tabular-nums">
        <span class="sr-only">Saída às </span>{{ formatarHora(viagem.partidaEm) }}
      </p>
      <p class="text-[1.125rem] font-extrabold text-placa-texto">
        {{ descreverValor(viagem.precoCentavos) }}
      </p>
    </div>
    <div class="flex items-center justify-between gap-3">
      <p class="min-w-0 text-apoio">
        {{ viagem.nomeDoMotorista }}, {{ descreverVagas(viagem.vagasLivres) }}
        {{ viagem.vagasLivres === 1 ? 'livre' : 'livres' }}
      </p>
      <svg
        viewBox="0 0 24 24"
        class="size-5 shrink-0 text-apoio"
        fill="none"
        stroke="currentColor"
        stroke-width="2.25"
        stroke-linecap="round"
        stroke-linejoin="round"
        aria-hidden="true"
      >
        <path d="m9 18 6-6-6-6" />
      </svg>
    </div>
  </RouterLink>
</template>
