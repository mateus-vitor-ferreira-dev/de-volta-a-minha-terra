<script setup lang="ts">
import { computed } from 'vue'

import { linkDoWhatsAppPara } from '@/lib/utils/telefone'

/** Abre a conversa com a pessoa no WhatsApp, com a primeira mensagem já escrita. */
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
    :class="principal ? 'botao-principal' : 'botao-secundario'"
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
