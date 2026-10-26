<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink } from 'vue-router'

import logo from '@/assets/marca/horizontal.svg'
import logoNegativo from '@/assets/marca/horizontal-negativo.svg'
import CenaAnoitecer from '@/features/autenticacao/componentes/CenaAnoitecer.vue'
import { useSessao } from '@/features/autenticacao/composables/useSessao'

import ProximaViagem from '../componentes/ProximaViagem.vue'
import ViagensDaMinhaRota from '../componentes/ViagensDaMinhaRota.vue'

/**
 * Início. O visitante vê o que o app faz e como funciona; quem entrou vê a próxima viagem marcada
 * e as caronas da sua rota logo de cara. A sessão é carregada pelo App, uma vez, ao abrir.
 */
const sessao = useSessao()

const primeiroNome = computed(() => sessao.usuario?.nome.trim().split(/\s+/)[0] ?? '')

/** A jornada da Entrega 3, do lado do passageiro, em três passos */
const passos = [
  { titulo: 'Busque a rota e a data', texto: 'Sem viagem no dia, aparecem as datas próximas.' },
  { titulo: 'Reserve a vaga', texto: 'A confirmação é na hora, sem esperar o motorista.' },
  { titulo: 'Combine no WhatsApp', texto: 'Você vê o Pix e o contato de quem leva.' },
]
</script>

<template>
  <!-- Quem entrou -->
  <div v-if="sessao.usuario" class="min-h-dvh bg-neblina">
    <header
      class="mx-auto flex w-full max-w-md items-center justify-between gap-3 px-4 pt-[max(1rem,env(safe-area-inset-top))] md:max-w-3xl"
    >
      <picture>
        <source :srcset="logoNegativo" media="(prefers-color-scheme: dark)" />
        <img :src="logo" alt="De volta à minha terra" class="h-10 w-auto" />
      </picture>
    </header>

    <main class="mx-auto grid w-full max-w-md gap-6 px-4 pt-6 pb-10 md:max-w-3xl">
      <div class="grid gap-1">
        <h1 class="text-[1.875rem] leading-tight font-extrabold tracking-[-0.015em]">
          Oi, {{ primeiroNome }}
        </h1>
        <p class="text-apoio">Quando você vai para casa?</p>
      </div>

      <ProximaViagem />

      <div class="grid gap-3 min-[400px]:grid-cols-2 md:max-w-md">
        <RouterLink :to="{ name: 'buscar' }" class="botao-principal">Buscar carona</RouterLink>
        <RouterLink :to="{ name: 'anunciar-viagem' }" class="botao-secundario">
          Anunciar viagem
        </RouterLink>
      </div>

      <ViagensDaMinhaRota class="mt-2" />

      <footer class="mt-4 flex flex-wrap gap-x-5 text-[0.9375rem]">
        <RouterLink :to="{ name: 'termos' }" class="link-de-texto">Termos de uso</RouterLink>
        <RouterLink :to="{ name: 'privacidade' }" class="link-de-texto">Privacidade</RouterLink>
      </footer>
    </main>
  </div>

  <!-- Ainda sem saber se há sessão: só o fundo, por um instante -->
  <div v-else-if="!sessao.verificada" class="min-h-dvh bg-neblina" aria-busy="true"></div>

  <!-- Visitante: a rodovia ao anoitecer em cima, a proposta e as duas ações embaixo -->
  <div
    v-else
    class="flex min-h-dvh flex-col bg-neblina lg:grid lg:grid-cols-[minmax(0,1.15fr)_minmax(0,1fr)]"
  >
    <CenaAnoitecer
      class="h-[38dvh] max-h-[26rem] min-h-56 shrink-0 tela-baixa:h-[30dvh] tela-baixa:min-h-44 lg:sticky lg:top-0 lg:h-dvh lg:max-h-none"
    />

    <main
      class="mx-auto grid w-full max-w-md content-start gap-8 px-5 pt-8 pb-[max(2.5rem,env(safe-area-inset-bottom))] lg:max-w-lg lg:content-center lg:px-12"
    >
      <div class="grid gap-3">
        <h1
          class="text-[2rem] leading-[1.1] font-extrabold tracking-[-0.02em] text-balance sm:text-[2.375rem]"
        >
          Ache a carona da sua rota na data que você precisa
        </h1>
        <p class="text-[1.125rem] text-apoio">
          Para quem estuda longe de casa: veja quem vai para a sua cidade e reserve a vaga, sem
          garimpar o grupo de WhatsApp.
        </p>
      </div>

      <div class="grid gap-3">
        <RouterLink :to="{ name: 'buscar' }" class="botao-principal">Buscar carona</RouterLink>
        <RouterLink :to="{ name: 'anunciar-viagem' }" class="botao-secundario">
          Vou dirigir: anunciar viagem
        </RouterLink>
        <p class="text-center text-apoio">
          Já tem conta?
          <RouterLink :to="{ name: 'entrar' }" class="link-de-texto">Entrar</RouterLink>
        </p>
      </div>

      <section class="grid gap-4" aria-labelledby="como-funciona">
        <h2 id="como-funciona" class="text-[1.25rem] font-extrabold">Como funciona</h2>
        <!-- É uma sequência de verdade (a jornada do passageiro), por isso os números -->
        <ol class="grid gap-4">
          <li v-for="(passo, indice) in passos" :key="passo.titulo" class="flex gap-4">
            <span
              class="grid size-9 shrink-0 place-items-center rounded-full bg-ipe font-extrabold text-sobre-ipe tabular-nums"
              aria-hidden="true"
            >
              {{ indice + 1 }}
            </span>
            <span class="grid gap-0.5 pt-1">
              <span class="font-extrabold">{{ passo.titulo }}</span>
              <span class="text-apoio">{{ passo.texto }}</span>
            </span>
          </li>
        </ol>
      </section>

      <footer class="flex flex-wrap gap-x-5 text-[0.9375rem]">
        <RouterLink :to="{ name: 'termos' }" class="link-de-texto">Termos de uso</RouterLink>
        <RouterLink :to="{ name: 'privacidade' }" class="link-de-texto">Privacidade</RouterLink>
      </footer>
    </main>
  </div>
</template>
