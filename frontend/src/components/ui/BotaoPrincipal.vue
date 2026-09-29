<script setup lang="ts">
/** A ação principal da tela. Tem a mesma borda branca por dentro das placas de estrada. */
defineProps<{
  carregando?: boolean
  textoCarregando?: string
}>()
</script>

<template>
  <button
    class="botao-principal inline-flex min-h-12 cursor-pointer items-center justify-center gap-2 rounded-placa bg-placa px-5 pt-3 pb-2.5 text-[1.0625rem] font-bold text-white transition-[background-color,transform] duration-150 hover:bg-placa-escura active:scale-[0.98] disabled:cursor-wait disabled:opacity-80"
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

<style scoped>
.botao-principal {
  box-shadow:
    inset 0 0 0 2px var(--placa),
    inset 0 0 0 4px rgb(255 255 255 / 0.9);
}

.botao-principal:hover {
  box-shadow:
    inset 0 0 0 2px var(--placa-escura),
    inset 0 0 0 4px rgb(255 255 255 / 0.9);
}
</style>
