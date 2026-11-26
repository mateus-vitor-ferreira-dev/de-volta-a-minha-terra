<script setup lang="ts">
import { formatarPartida } from '@/lib/utils/data'

import type { Viagem } from '../api'
import { descreverVagasEValor } from '../formatacao'

/** Rota, partida, vagas e valor de uma viagem, como no cartão da tela de viagem publicada. */
defineProps<{
  viagem: Viagem
}>()
</script>

<template>
  <div class="grid gap-1">
    <p class="text-[1.1875rem] leading-snug font-extrabold text-balance">
      {{ viagem.origem.nome }}
      <span aria-hidden="true">→</span>
      <span class="sr-only">para</span>
      {{ viagem.destino.nome }}
    </p>
    <p class="font-semibold text-terra">{{ formatarPartida(viagem.partidaEm) }}</p>
    <p class="text-apoio">{{ descreverVagasEValor(viagem) }}</p>
  </div>
</template>
