<script setup lang="ts">
import { RouterLink, type RouteLocationRaw } from 'vue-router'

/** Barra do topo das telas de viagem: voltar e o título da tela. */
defineProps<{
  titulo: string
  voltarPara: RouteLocationRaw
}>()
</script>

<template>
  <header class="sticky top-0 z-10 border-b border-linha bg-superficie">
    <div class="mx-auto flex min-h-14 w-full max-w-md items-center gap-1 px-2">
      <RouterLink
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
      <h1 class="text-[1.1875rem] leading-tight font-extrabold">{{ titulo }}</h1>
      <div class="ml-auto">
        <slot name="acao" />
      </div>
    </div>
  </header>
</template>
