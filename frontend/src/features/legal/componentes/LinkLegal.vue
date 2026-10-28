<script setup lang="ts">
import { inject } from 'vue'
import { RouterLink } from 'vue-router'

import { ABRIR_TEXTO_LEGAL, type TextoLegalId } from '../textos'

/** Link entre os textos legais: na página, navega; na janela do cadastro, troca o texto aberto. */
defineProps<{ para: TextoLegalId }>()

const abrirNaJanela = inject(ABRIR_TEXTO_LEGAL, null)
</script>

<template>
  <button
    v-if="abrirNaJanela"
    type="button"
    class="cursor-pointer font-bold text-placa-texto underline decoration-2 underline-offset-4"
    @click="abrirNaJanela(para)"
  >
    <slot />
  </button>
  <RouterLink v-else :to="{ name: para }"><slot /></RouterLink>
</template>
