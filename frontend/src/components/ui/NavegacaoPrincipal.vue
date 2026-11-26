<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink, useRoute, type RouteRecordNameGeneric } from 'vue-router'

import simbolo from '@/assets/marca/simbolo.svg'

/**
 * As cinco telas principais, sempre à mão: no celular, a barra embaixo, onde o polegar alcança;
 * a partir de 1024px, uma coluna à esquerda. Anunciar não entra: é um fluxo com começo e fim, e
 * fica no início e em "Minhas viagens".
 */
const route = useRoute()

const itens = [
  { rotulo: 'Início', rota: 'inicio', telas: ['inicio'], icone: 'inicio' },
  { rotulo: 'Buscar', rota: 'buscar', telas: ['buscar', 'resultados-da-busca'], icone: 'buscar' },
  { rotulo: 'Reservas', rota: 'minhas-reservas', telas: ['minhas-reservas'], icone: 'reservas' },
  { rotulo: 'Viagens', rota: 'minhas-viagens', telas: ['minhas-viagens'], icone: 'viagens' },
  { rotulo: 'Perfil', rota: 'perfil', telas: ['perfil'], icone: 'perfil' },
] as const

const telaAtual = computed<RouteRecordNameGeneric>(() => route.name)
</script>

<template>
  <nav
    class="fixed inset-x-0 bottom-0 z-30 border-t border-linha bg-superficie pb-[env(safe-area-inset-bottom)] lg:inset-y-0 lg:right-auto lg:w-24 lg:border-t-0 lg:border-r lg:pb-0"
    aria-label="Navegação principal"
  >
    <RouterLink
      :to="{ name: 'inicio' }"
      class="hidden justify-center pt-6 pb-8 lg:flex"
      aria-label="De volta à minha terra, início"
    >
      <img :src="simbolo" alt="" class="size-12" />
    </RouterLink>
    <ul class="mx-auto grid max-w-md grid-cols-5 lg:max-w-none lg:grid-cols-1 lg:gap-2 lg:px-2">
      <li v-for="item in itens" :key="item.rota">
        <RouterLink
          :to="{ name: item.rota }"
          class="item group flex min-h-16 flex-col items-center justify-center gap-1 text-[0.8125rem] font-bold text-apoio hover:text-tinta lg:min-h-18 lg:rounded-placa"
          :class="{ 'item-atual': (item.telas as readonly string[]).includes(String(telaAtual)) }"
          :aria-current="
            (item.telas as readonly string[]).includes(String(telaAtual)) ? 'page' : undefined
          "
        >
          <span
            class="grid h-8 w-14 place-items-center rounded-full transition-colors duration-150"
            aria-hidden="true"
          >
            <svg
              viewBox="0 0 24 24"
              class="size-6"
              fill="none"
              stroke="currentColor"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
            >
              <template v-if="item.icone === 'inicio'">
                <path d="M3 10.5 12 3l9 7.5" />
                <path d="M5 9.5V21h14V9.5" />
                <path d="M10 21v-6h4v6" />
              </template>
              <template v-else-if="item.icone === 'buscar'">
                <circle cx="11" cy="11" r="7" />
                <path d="m20 20-3.5-3.5" />
              </template>
              <template v-else-if="item.icone === 'reservas'">
                <path
                  d="M3 8a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2v2a2 2 0 0 0 0 4v2a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-2a2 2 0 0 0 0-4z"
                />
                <path d="M14 6v12" stroke-dasharray="2 2.5" />
              </template>
              <template v-else-if="item.icone === 'viagens'">
                <path d="M5 17h14v-4.5l-2-5.5H7l-2 5.5z" />
                <path d="M5 12.5h14" />
                <circle cx="8" cy="17" r="1.6" />
                <circle cx="16" cy="17" r="1.6" />
              </template>
              <template v-else>
                <circle cx="12" cy="8" r="4" />
                <path d="M4 21a8 8 0 0 1 16 0" />
              </template>
            </svg>
          </span>
          {{ item.rotulo }}
        </RouterLink>
      </li>
    </ul>
  </nav>
</template>

<style scoped>
/* A tela atual: o ícone ganha a pílula verde e o rótulo, a cor da marca. Não depende só da cor:
   a pílula muda a forma */
.item-atual {
  color: var(--placa-texto);
}
.item-atual > span {
  background-color: color-mix(in srgb, var(--placa-texto) 14%, transparent);
}
</style>
