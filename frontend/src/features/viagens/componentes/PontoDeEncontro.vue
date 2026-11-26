<script setup lang="ts">
/**
 * Onde o motorista pega os passageiros, com o alfinete de mapa. As viagens anunciadas antes do
 * campo não têm ponto: aí a tela manda combinar pelo WhatsApp, como era antes.
 */
defineProps<{
  ponto: string | null
}>()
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
    <div class="grid min-w-0 gap-0.5">
      <h3 id="titulo-ponto-de-encontro" class="text-[0.9375rem] text-apoio">Ponto de encontro</h3>
      <p v-if="ponto" class="text-[1.0625rem] leading-snug font-extrabold break-words">
        {{ ponto }}
      </p>
      <p v-else class="font-semibold">
        Ainda não informado. Combine com o motorista pelo WhatsApp.
      </p>
    </div>
  </section>
</template>
