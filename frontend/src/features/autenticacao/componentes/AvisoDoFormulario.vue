<script setup lang="ts">
import { useTemplateRef } from 'vue'

/** Erro que vale para o formulário inteiro (ex.: e-mail ou senha incorretos). Recebe o foco para ser anunciado. */
defineProps<{
  mensagem: string
}>()

const caixa = useTemplateRef<HTMLElement>('caixa')

defineExpose({ focar: () => caixa.value?.focus() })
</script>

<template>
  <div
    ref="caixa"
    role="alert"
    tabindex="-1"
    class="rounded-placa border-2 border-erro/40 bg-erro/8 px-4 py-3 text-[0.9375rem] font-semibold text-erro"
  >
    {{ mensagem }}
  </div>
</template>
