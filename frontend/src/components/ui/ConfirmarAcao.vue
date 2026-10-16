<script setup lang="ts">
import { useId, useTemplateRef } from 'vue'

/**
 * Pede confirmação antes de uma ação que não se desfaz (cancelar, remover). Usa o <dialog> do
 * navegador em modo modal: ele prende o foco, fecha com Esc e devolve o foco a quem o abriu.
 */
defineProps<{
  titulo: string
  /** O que vai acontecer, em uma ou duas frases */
  texto: string
  rotuloConfirmar: string
  /** Enquanto a ação roda: o botão mostra que está trabalhando e o diálogo não fecha */
  executando?: boolean
}>()

const emit = defineEmits<{
  confirmar: []
}>()

const dialogo = useTemplateRef<HTMLDialogElement>('dialogo')
/** Único na página: pode haver mais de uma confirmação na mesma tela */
const idDoTitulo = useId()

defineExpose({
  abrir: () => dialogo.value?.showModal(),
  fechar: () => dialogo.value?.close(),
})
</script>

<template>
  <dialog
    ref="dialogo"
    class="m-auto w-[min(calc(100vw-2rem),26rem)] rounded-cartao border border-linha bg-superficie p-0 text-tinta shadow-xl backdrop:bg-black/50"
    :aria-labelledby="idDoTitulo"
    @cancel="executando && $event.preventDefault()"
  >
    <div class="grid gap-4 p-5">
      <h2
        id="titulo-da-confirmacao"
        class="text-[1.25rem] leading-tight font-extrabold text-balance"
      >
        {{ titulo }}
      </h2>
      <p class="text-apoio">{{ texto }}</p>
      <div class="grid gap-3 pt-1">
        <button
          type="button"
          class="botao-perigo"
          :disabled="executando"
          :aria-busy="executando ? 'true' : undefined"
          @click="emit('confirmar')"
        >
          {{ executando ? 'Um momento…' : rotuloConfirmar }}
        </button>
        <button
          type="button"
          class="botao-secundario"
          :disabled="executando"
          autofocus
          @click="dialogo?.close()"
        >
          Voltar
        </button>
      </div>
    </div>
  </dialog>
</template>
