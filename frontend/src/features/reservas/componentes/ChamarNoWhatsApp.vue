<script setup lang="ts">
import { computed } from 'vue'

import { linkDoWhatsAppPara } from '@/lib/utils/telefone'

/** Abre a conversa com a pessoa no WhatsApp, com a primeira mensagem já escrita (RF08). */
const props = defineProps<{
  numero: string
  mensagem: string
  /** Ação principal da tela (botão cheio) ou secundária (só a borda) */
  principal?: boolean
}>()

const link = computed(() => linkDoWhatsAppPara(props.numero, props.mensagem))
</script>

<template>
  <a
    :href="link"
    target="_blank"
    rel="noopener noreferrer"
    class="inline-flex min-h-12 items-center justify-center gap-2 rounded-placa px-5 pt-3 pb-2.5 text-[1.0625rem] font-bold transition-colors"
    :class="
      principal
        ? 'bg-placa text-white hover:bg-placa-escura'
        : 'border-2 border-placa-texto text-placa-texto hover:bg-superficie'
    "
  >
    <svg
      viewBox="0 0 24 24"
      class="size-5 shrink-0"
      fill="none"
      stroke="currentColor"
      stroke-width="2.25"
      stroke-linecap="round"
      stroke-linejoin="round"
      aria-hidden="true"
    >
      <path d="M3.5 20.5 5 16a8.5 8.5 0 1 1 3.2 3.2Z" />
    </svg>
    <slot>Chamar no WhatsApp</slot>
    <span class="sr-only">(abre em outra janela)</span>
  </a>
</template>
