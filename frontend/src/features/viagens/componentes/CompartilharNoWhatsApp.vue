<script setup lang="ts">
import { computed } from 'vue'
import { useRouter } from 'vue-router'

import type { Viagem } from '../api'
import { montarLinkDoWhatsApp, montarMensagemDaViagem } from '../compartilhar-no-whatsapp'

/**
 * Botão "Compartilhar no WhatsApp" (RF18): abre o WhatsApp com a mensagem pronta e o link dos
 * detalhes da viagem, que abrem sem login. Com `mostrarPrevia`, mostra antes o texto que vai sair.
 */
const props = defineProps<{
  viagem: Viagem
  /** Ação principal da tela (botão cheio) ou secundária (só a borda) */
  principal?: boolean
  mostrarPrevia?: boolean
}>()

const router = useRouter()

const mensagem = computed(() => {
  const caminho = router.resolve({ name: 'viagem', params: { id: props.viagem.id } }).href
  return montarMensagemDaViagem(props.viagem, new URL(caminho, window.location.origin).href)
})
const linkDoWhatsApp = computed(() => montarLinkDoWhatsApp(mensagem.value))
</script>

<template>
  <div class="grid gap-3">
    <figure v-if="mostrarPrevia" class="grid gap-2">
      <figcaption class="font-bold">Mande no grupo de carona:</figcaption>
      <blockquote
        class="rounded-cartao border border-dashed border-linha bg-superficie p-4 text-[0.9375rem] break-words whitespace-pre-line text-apoio"
      >
        {{ mensagem }}
      </blockquote>
    </figure>

    <a
      :href="linkDoWhatsApp"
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
      Compartilhar no WhatsApp
      <span class="sr-only">(abre em outra janela)</span>
    </a>
  </div>
</template>
