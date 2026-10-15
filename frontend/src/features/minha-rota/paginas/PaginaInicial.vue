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
  </main>
</template>
