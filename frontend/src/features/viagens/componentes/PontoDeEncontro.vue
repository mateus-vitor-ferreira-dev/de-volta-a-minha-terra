<script setup lang="ts">
import { computed } from 'vue'

/**
 * Onde o motorista pega os passageiros, com o alfinete de mapa e a política de embarque
 * (fixo vs. combinável). Viagens antigas sem ponto mandam combinar pelo WhatsApp.
 */
const props = defineProps<{
  ponto: string | null
  /** true = ponto fixo; false = combinável com o motorista */
  fixo?: boolean
}>()

const ehFixo = computed(() => props.fixo !== false)
</script>

<template>
  <section
    class="flex items-start gap-3 rounded-cartao border border-linha bg-superficie p-4"
    aria-labelledby="titulo-ponto-de-encontro"
  >
    <span
      class="grid size-10 shrink-0 place-items-center rounded-full bg-ipe text-sobre-ipe"
      aria-hidden="true"
    >
      <svg
        viewBox="0 0 24 24"
        class="size-5"
        fill="none"
        stroke="currentColor"
        stroke-width="2.25"
        stroke-linecap="round"
        stroke-linejoin="round"
      >
        <path d="M12 21s-7-6.2-7-11.5a7 7 0 0 1 14 0C19 14.8 12 21 12 21z" />
        <circle cx="12" cy="9.5" r="2.5" />
      </svg>
    </span>
    <div class="grid min-w-0 gap-1">
      <div class="flex flex-wrap items-center gap-2">
        <h3 id="titulo-ponto-de-encontro" class="text-[0.9375rem] text-apoio">Ponto de encontro</h3>
        <span
          v-if="ponto"
          class="inline-flex items-center rounded-full px-2.5 py-0.5 text-[0.75rem] font-bold"
          :class="
            ehFixo
              ? 'border border-placa-texto/30 bg-placa/10 text-placa-texto'
              : 'border border-ipe bg-ipe/20 text-tinta'
          "
        >
          {{ ehFixo ? 'Ponto fixo' : 'Combinável com o motorista' }}
        </span>
      </div>
      <p v-if="ponto" class="text-[1.0625rem] leading-snug font-extrabold break-words">
        {{ ponto }}
      </p>
      <p v-if="ponto" class="text-[0.875rem] text-apoio">
        {{
          ehFixo
            ? 'Embarque exatamente neste local.'
            : 'Local de referência — pode ser ajustado com o motorista pelo WhatsApp.'
        }}
      </p>
      <p v-else class="font-semibold">
        Ainda não informado. Combine com o motorista pelo WhatsApp.
      </p>
    </div>
  </section>
</template>
