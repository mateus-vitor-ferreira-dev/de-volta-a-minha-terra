<script setup lang="ts">
/** A ação principal da tela, como <button>. Links com o mesmo papel usam a classe botao-principal. */
defineProps<{
  carregando?: boolean
  textoCarregando?: string
}>()
</script>

<template>
  <button
    class="botao-principal"
    :disabled="carregando"
    :aria-busy="carregando ? 'true' : undefined"
  >
    <span
      v-if="carregando"
      class="size-4 animate-spin rounded-full border-2 border-white/40 border-t-white motion-reduce:animate-none"
      aria-hidden="true"
    ></span>
    <span v-if="carregando && textoCarregando">{{ textoCarregando }}</span>
    <slot v-else />
  </button>
</template>
