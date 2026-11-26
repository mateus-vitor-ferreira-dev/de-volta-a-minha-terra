<script setup lang="ts">
import { nextTick, provide, ref, useId, useTemplateRef } from 'vue'

import { ABRIR_TEXTO_LEGAL, TEXTOS_LEGAIS, type TextoLegalId } from '../textos'
import ArtigoLegal from './ArtigoLegal.vue'
import TextoDaPrivacidade from './TextoDaPrivacidade.vue'
import TextoDosTermos from './TextoDosTermos.vue'

/**
 * Termos e privacidade por cima do cadastro, para ler sem sair do formulário. Abrir em outra aba
 * não serve: no navegador de dentro do WhatsApp e do Instagram ela abre na mesma, e o que já foi
 * digitado se perde. O <dialog> modal prende o foco, fecha com Esc e devolve o foco ao link.
 */
const janela = useTemplateRef<HTMLDialogElement>('janela')
const rolagem = useTemplateRef<HTMLElement>('rolagem')
const aberto = ref<TextoLegalId>('termos')
const idDoTitulo = useId()

async function abrir(id: TextoLegalId) {
  aberto.value = id
  if (!janela.value?.open) janela.value?.showModal()
  // Ao trocar de um texto para o outro, o novo começa do topo
  await nextTick()
  rolagem.value?.scrollTo?.({ top: 0 })
}

provide(ABRIR_TEXTO_LEGAL, abrir)
defineExpose({ abrir })
</script>

<template>
  <dialog
    ref="janela"
    class="m-auto max-h-[calc(100dvh-2rem)] w-[min(calc(100vw-2rem),40rem)] flex-col rounded-cartao border border-linha bg-superficie p-0 text-tinta shadow-xl backdrop:bg-black/50 open:flex"
    :aria-labelledby="idDoTitulo"
  >
    <header class="flex items-center justify-between gap-3 border-b border-linha py-2 pr-2 pl-5">
      <h2 :id="idDoTitulo" class="text-[1.25rem] leading-tight font-extrabold">
        {{ TEXTOS_LEGAIS[aberto].titulo }}
      </h2>
      <button
        type="button"
        class="grid size-11 shrink-0 cursor-pointer place-items-center rounded-placa hover:bg-neblina"
        aria-label="Fechar"
        @click="janela?.close()"
      >
        <svg
          viewBox="0 0 24 24"
          class="size-6"
          fill="none"
          stroke="currentColor"
          stroke-width="2.25"
          stroke-linecap="round"
          aria-hidden="true"
        >
          <path d="M18 6 6 18M6 6l12 12" />
        </svg>
      </button>
    </header>

    <!-- Rolável pelo teclado também: o texto é longo e não tem nada focável no meio -->
    <div ref="rolagem" class="overflow-y-auto px-5 py-4" tabindex="0">
      <ArtigoLegal :versao="TEXTOS_LEGAIS[aberto].versao">
        <TextoDosTermos v-if="aberto === 'termos'" />
        <TextoDaPrivacidade v-else />
      </ArtigoLegal>
    </div>

    <footer class="border-t border-linha px-5 py-3">
      <button type="button" class="botao-principal w-full" @click="janela?.close()">
        Voltar ao cadastro
      </button>
    </footer>
  </dialog>
</template>
