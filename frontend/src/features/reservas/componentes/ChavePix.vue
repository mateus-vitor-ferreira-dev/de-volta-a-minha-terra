<script setup lang="ts">
import { ref } from 'vue'

/**
 * Chave Pix do motorista com o botão "Copiar", para pagar no app do banco sem digitar. Sem acesso à
 * área de transferência (navegador antigo, página sem HTTPS), seleciona o texto para a pessoa copiar.
 */
const props = defineProps<{
  chave: string
}>()

const copiada = ref(false)
const campo = ref<HTMLElement | null>(null)

async function copiar() {
  try {
    await navigator.clipboard.writeText(props.chave)
    copiada.value = true
    setTimeout(() => (copiada.value = false), 3000)
  } catch {
    const selecao = window.getSelection()
    if (campo.value && selecao) {
      selecao.selectAllChildren(campo.value)
    }
  }
}
</script>

<template>
  <div class="grid gap-1.5">
    <p id="rotulo-chave-pix" class="text-[0.9375rem] font-bold">Chave Pix</p>
    <!--
      A chave ocupa a linha e o botão fica ao lado. Quando não cabem juntos (chave de e-mail em tela
      estreita), o botão desce inteiro para a linha de baixo, em vez de a chave quebrar no meio.
    -->
    <div class="flex flex-wrap items-stretch gap-2">
      <p
        ref="campo"
        class="flex min-h-12 min-w-0 grow-[999] basis-56 items-center rounded-placa border-2 border-linha bg-superficie px-3.5 py-2 font-semibold [overflow-wrap:anywhere] select-all"
        aria-labelledby="rotulo-chave-pix"
      >
        {{ chave }}
      </p>
      <button type="button" class="botao-secundario grow px-4" @click="copiar">
        {{ copiada ? 'Copiada' : 'Copiar' }}
      </button>
    </div>
    <p class="sr-only" aria-live="polite">{{ copiada ? 'Chave Pix copiada' : '' }}</p>
  </div>
</template>
