<script setup lang="ts">
import { RouterLink } from 'vue-router'

/** Depois de excluir a conta: confirma o que aconteceu, sem deixar a pessoa na dúvida. */
</script>

<template>
  <main
    class="mx-auto flex min-h-dvh max-w-md flex-col justify-center gap-4 px-4 pt-[max(2rem,env(safe-area-inset-top))] pb-[max(2rem,env(safe-area-inset-bottom))]"
  >
    <h1 class="text-[1.75rem] leading-tight font-extrabold text-balance">Sua conta foi excluída</h1>
    <p class="text-apoio">
      Seus dados pessoais foram apagados, suas sessões foram encerradas em todos os aparelhos e as
      viagens e reservas que ainda não tinham acontecido foram canceladas.
    </p>
    <p class="text-apoio">Se quiser voltar, é só criar uma conta nova com o mesmo e-mail.</p>
    <RouterLink :to="{ name: 'inicio' }" class="botao-secundario mt-2">Ir para o início</RouterLink>
  </main>
</template>
