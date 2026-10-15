<script setup lang="ts">
import { RouterLink } from 'vue-router'
</script>

<template>
  <main class="mx-auto flex min-h-screen max-w-md flex-col justify-center gap-3 px-4">
    <h1 class="text-3xl font-bold text-tinta">De volta à minha terra</h1>
    <p class="text-apoio">Caronas entre a cidade onde você estuda e a sua cidade natal.</p>
    <RouterLink
      :to="{ name: 'perfil' }"
      class="inline-flex min-h-11 items-center self-start font-bold text-placa-texto underline decoration-2 underline-offset-4 hover:decoration-ipe"
    >
      Meu perfil
    </RouterLink>

    <nav class="mt-4 grid gap-3" aria-label="Viagens">
      <RouterLink
        :to="{ name: 'buscar' }"
        class="inline-flex min-h-12 items-center justify-center rounded-placa bg-placa px-5 pt-3 pb-2.5 font-bold text-white hover:bg-placa-escura"
      >
        Buscar carona
      </RouterLink>
      <RouterLink
        :to="{ name: 'anunciar-viagem' }"
        class="inline-flex min-h-12 items-center justify-center rounded-placa border-2 border-placa-texto px-5 pt-3 pb-2.5 font-bold text-placa-texto hover:bg-superficie"
      >
        Anunciar viagem
      </RouterLink>
      <RouterLink
        :to="{ name: 'minhas-viagens' }"
        class="inline-flex min-h-12 items-center justify-center rounded-placa border-2 border-placa-texto px-5 pt-3 pb-2.5 font-bold text-placa-texto hover:bg-superficie"
      >
        Minhas viagens
      </RouterLink>
    </nav>
  </main>
</template>
