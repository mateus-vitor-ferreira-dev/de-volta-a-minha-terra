<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { RouterView, useRoute } from 'vue-router'

import NavegacaoPrincipal from '@/components/ui/NavegacaoPrincipal.vue'
import { useSessao } from '@/features/autenticacao/composables/useSessao'

declare module 'vue-router' {
  interface RouteMeta {
    /** Tela principal: mostra a barra de navegação para quem entrou */
    navegacao?: boolean
  }
}

const route = useRoute()
const sessao = useSessao()

// Visitante não vê a barra: metade dos destinos dela pediria login
const comNavegacao = computed(() => Boolean(route.meta.navegacao && sessao.usuario))

onMounted(async () => {
  try {
    if (!sessao.usuario) await sessao.carregar()
  } catch {
    // Sem conexão: segue como visitante; as telas que exigem login tratam o erro
  }
})
</script>

<template>
  <!-- O espaço da barra fica reservado, para ela nunca cobrir o fim da tela -->
  <div :class="comNavegacao && 'pb-[calc(4rem+env(safe-area-inset-bottom))] lg:pb-0 lg:pl-24'">
    <RouterView />
  </div>
  <NavegacaoPrincipal v-if="comNavegacao" />
</template>
