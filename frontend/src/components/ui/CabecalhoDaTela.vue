<script setup lang="ts">
import { RouterLink, type RouteLocationRaw } from 'vue-router'

/**
 * Barra do topo das telas: voltar, o título no centro (como nos wireframes) e uma ação opcional.
 * As telas da navegação principal não têm "voltar": a barra de baixo já leva a qualquer lugar.
 */
defineProps<{
  titulo: string
  voltarPara?: RouteLocationRaw
}>()
</script>

<template>
  <header class="sticky top-0 z-20 border-b border-linha bg-superficie/95 backdrop-blur-sm">
    <div
      class="mx-auto grid min-h-14 w-full max-w-md grid-cols-[minmax(2.75rem,auto)_minmax(0,1fr)_minmax(2.75rem,auto)] items-center gap-1 px-2"
    >
      <RouterLink
        v-if="voltarPara"
        :to="voltarPara"
        class="grid size-11 shrink-0 place-items-center rounded-placa text-tinta hover:bg-neblina"
        aria-label="Voltar"
      >
        <svg
          viewBox="0 0 24 24"
          class="size-6"
          fill="none"
          stroke="currentColor"
          stroke-width="2.25"
          stroke-linecap="round"
          stroke-linejoin="round"
          aria-hidden="true"
        >
          <path d="m15 18-6-6 6-6" />
        </svg>
      </RouterLink>
      <span v-else aria-hidden="true"></span>
      <!-- Rotas com nomes longos quebram em duas linhas em vez de sumir com reticências -->
      <h1 class="px-1 py-2 text-center text-[1.125rem] leading-tight font-extrabold text-balance">
        {{ titulo }}
      </h1>
      <div class="flex justify-end">
        <slot name="acao" />
      </div>
    </div>
  </header>
</template>
