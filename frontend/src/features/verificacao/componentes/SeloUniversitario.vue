<script setup lang="ts">
import type { SeloUniversitario } from '../api'

defineProps<{
  selo: SeloUniversitario | null
}>()
</script>

<template>
  <span
    v-if="selo"
    class="inline-flex w-fit items-center gap-1 rounded-full bg-placa/10 px-2.5 py-1 text-[0.8125rem] font-bold text-placa-texto"
    :aria-label="`Estudante verificado: ${selo.faculdadeNome}`"
    title="E-mail universitário confirmado"
  >
    <svg
      viewBox="0 0 20 20"
      class="size-4 shrink-0"
      fill="currentColor"
      aria-hidden="true"
    >
      <path
        fill-rule="evenodd"
        d="M10 1.5 12.2 3l2.7-.1.9 2.5 2.1 1.7-.8 2.6.8 2.6-2.1 1.7-.9 2.5-2.7-.1L10 18l-2.2-1.5-2.7.1-.9-2.5-2.1-1.7.8-2.6-.8-2.6 2.1-1.7.9-2.5 2.7.1L10 1.5Zm3.1 6.4a.75.75 0 0 0-1.1-1L9 10.3 7.9 9.2a.75.75 0 1 0-1.1 1.1l1.7 1.7a.75.75 0 0 0 1.1 0l3.5-4.1Z"
        clip-rule="evenodd"
      />
    </svg>
    Estudante · {{ selo.faculdadeNome }}
  </span>
</template>
