<script setup lang="ts">
import { onMounted } from 'vue'
import { RouterLink } from 'vue-router'

import { useSessao } from '@/features/autenticacao/composables/useSessao'

import ViagensDaMinhaRota from '../componentes/ViagensDaMinhaRota.vue'

/**
 * Início: as ações do app e, para quem entrou, as caronas da sua rota. Quem ainda não entrou vê
 * "Entrar" no lugar de "Meu perfil", para não ser mandado ao login por um link que prometia o perfil.
 */
const sessao = useSessao()

onMounted(async () => {
  try {
    if (!sessao.usuario) await sessao.carregar()
  } catch {
    // Sem conexão: segue como visitante; as telas que exigem login tratam o erro
  }
})
</script>

<template>
  <!-- Visitante: tudo centralizado na tela. Logado, a rota deixa a página longa: começa no topo -->
  <main
    class="mx-auto flex min-h-dvh max-w-md flex-col gap-3 px-4 pt-[max(2rem,env(safe-area-inset-top))] pb-[max(2rem,env(safe-area-inset-bottom))]"
    :class="sessao.usuario ? 'justify-start' : 'justify-center'"
  >
    <h1 class="text-3xl font-bold text-balance text-tinta">De volta à minha terra</h1>
    <p class="text-apoio">Caronas entre a cidade onde você estuda e a sua cidade natal.</p>
    <RouterLink v-if="sessao.usuario" :to="{ name: 'perfil' }" class="link-de-texto self-start">
      Meu perfil
    </RouterLink>
    <RouterLink v-else :to="{ name: 'entrar' }" class="link-de-texto self-start">
      Entrar
    </RouterLink>

    <nav class="mt-4 grid gap-3" aria-label="Viagens">
      <RouterLink :to="{ name: 'buscar' }" class="botao-principal">Buscar carona</RouterLink>
      <RouterLink :to="{ name: 'anunciar-viagem' }" class="botao-secundario">
        Anunciar viagem
      </RouterLink>
      <RouterLink :to="{ name: 'minhas-reservas' }" class="botao-secundario">
        Minhas reservas
      </RouterLink>
      <RouterLink :to="{ name: 'minhas-viagens' }" class="botao-secundario">
        Minhas viagens
      </RouterLink>
    </nav>

    <ViagensDaMinhaRota v-if="sessao.usuario" class="mt-8" />

    <footer class="mt-6 flex flex-wrap gap-x-5 text-[0.9375rem]">
      <RouterLink :to="{ name: 'termos' }" class="link-de-texto">Termos de uso</RouterLink>
      <RouterLink :to="{ name: 'privacidade' }" class="link-de-texto">Privacidade</RouterLink>
    </footer>
  </main>
</template>
