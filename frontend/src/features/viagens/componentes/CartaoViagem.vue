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
    class="grid gap-1 rounded-cartao border border-linha bg-superficie p-4 transition-colors hover:border-placa-texto"
  >
    <p
      v-if="mostrarData"
      class="text-[0.9375rem] font-extrabold tracking-wide text-terra uppercase"
    >
      {{ formatarDia(viagem.partidaEm) }}
    </p>
    <div class="flex flex-wrap items-baseline justify-between gap-x-3">
      <p class="text-[1.5rem] leading-tight font-extrabold tabular-nums">
        <span class="sr-only">Saída às </span>{{ formatarHora(viagem.partidaEm) }}
      </p>
      <p class="text-[1.0625rem] font-bold text-placa-texto">
        {{ descreverValor(viagem.precoCentavos) }}
      </p>
    </div>
    <p class="text-apoio">
      {{ viagem.nomeDoMotorista }}, {{ descreverVagas(viagem.vagasLivres) }}
      {{ viagem.vagasLivres === 1 ? 'livre' : 'livres' }}
    </p>
  </RouterLink>
</template>
