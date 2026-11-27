<script setup lang="ts">
/**
 * Seletor ou exibição de nota de 1 a 5 estrelas (RF16). No modo interativo, usa botões com alvo de
 * toque de 44px e `aria-pressed` para funcionar bem no celular (320px) e em leitores de tela.
 */
withDefaults(
  defineProps<{
    modelValue: number
    somenteLeitura?: boolean
    rotulo?: string
  }>(),
  {
    somenteLeitura: false,
    rotulo: 'Nota de 1 a 5 estrelas',
  },
)

const emit = defineEmits<{
  'update:modelValue': [nota: number]
}>()

const NOTAS = [1, 2, 3, 4, 5] as const
</script>

<template>
  <div
    v-if="somenteLeitura"
    class="inline-flex items-center gap-0.5"
    :aria-label="`${modelValue} de 5 estrelas`"
  >
    <span
      v-for="estrela in NOTAS"
      :key="estrela"
      aria-hidden="true"
      class="text-[1rem] leading-none"
      :class="estrela <= modelValue ? 'text-ipe-escuro' : 'text-linha'"
    >
      ★
    </span>
  </div>
  <div v-else class="flex flex-wrap items-center gap-1" role="group" :aria-label="rotulo">
    <button
      v-for="estrela in NOTAS"
      :key="estrela"
      type="button"
      class="grid size-11 cursor-pointer place-items-center rounded-placa border-2 text-2xl transition-colors"
      :class="
        estrela <= modelValue
          ? 'border-ipe bg-ipe/20 text-ipe-escuro'
          : 'border-linha bg-neblina text-apoio hover:border-placa-texto'
      "
      :aria-label="`${estrela} ${estrela === 1 ? 'estrela' : 'estrelas'}`"
      :aria-pressed="estrela === modelValue ? 'true' : 'false'"
      @click="emit('update:modelValue', estrela)"
    >
      ★
    </button>
  </div>
</template>
