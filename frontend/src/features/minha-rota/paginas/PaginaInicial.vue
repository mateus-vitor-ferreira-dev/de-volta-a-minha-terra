<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink } from 'vue-router'

import logo from '@/assets/marca/horizontal.svg'
import logoNegativo from '@/assets/marca/horizontal-negativo.svg'
import CenaAnoitecer from '@/features/autenticacao/componentes/CenaAnoitecer.vue'
import { useSessao } from '@/features/autenticacao/composables/useSessao'

import ComoFunciona from '../componentes/ComoFunciona.vue'
import ProximaViagem from '../componentes/ProximaViagem.vue'
import ViagensDaMinhaRota from '../componentes/ViagensDaMinhaRota.vue'

/**
 * Início. O visitante vê o que o app faz, como funciona dos dois lados e onde entrar ou criar a
 * conta; quem entrou vê a próxima viagem marcada e as caronas da sua rota logo de cara. A sessão é
 * carregada pelo App, uma vez, ao abrir.
 */
const sessao = useSessao()

const primeiroNome = computed(() => sessao.usuario?.nome.trim().split(/\s+/)[0] ?? '')

// Quem vai dirigir quase nunca tem conta ainda: vai direto ao cadastro e cai no anúncio depois
const anunciarSemConta = { name: 'cadastro', query: { voltarPara: '/viagens/nova' } }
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
    class="relative flex min-h-dvh flex-col bg-neblina lg:grid lg:grid-cols-[minmax(0,1.15fr)_minmax(0,1fr)]"
  >
    <!--
      Entrar e criar conta no canto de cima, onde todo mundo procura. No celular ficam sobre o céu
      da cena, por isso em branco; a partir de 1024px ficam sobre a coluna clara, em verde.
    -->
    <header
      class="absolute inset-x-0 top-0 z-10 flex items-center justify-end gap-2 px-4 pt-[max(0.75rem,env(safe-area-inset-top))] lg:px-12 lg:pt-6"
    >
      <RouterLink
        :to="{ name: 'entrar' }"
        class="inline-flex min-h-11 items-center rounded-placa px-3 font-bold text-white underline-offset-4 hover:underline lg:text-placa-texto"
      >
        Entrar
      </RouterLink>
      <RouterLink
        :to="{ name: 'cadastro' }"
        class="inline-flex min-h-11 items-center rounded-placa border-2 border-white/80 px-4 font-bold text-white transition-colors duration-150 hover:bg-white/10 lg:border-placa-texto lg:text-placa-texto lg:hover:bg-superficie"
      >
        Criar conta
      </RouterLink>
    </header>

    <CenaAnoitecer
      class="h-[38dvh] max-h-[26rem] min-h-56 shrink-0 tela-baixa:h-[30dvh] tela-baixa:min-h-44 lg:sticky lg:top-0 lg:h-dvh lg:max-h-none"
    />

    <main
      class="mx-auto grid w-full max-w-md content-start gap-8 px-5 pt-8 pb-[max(2.5rem,env(safe-area-inset-bottom))] lg:max-w-lg lg:content-center lg:px-12 lg:pt-24"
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
        <RouterLink :to="anunciarSemConta" class="botao-secundario">
          Vou dirigir: anunciar viagem
        </RouterLink>
        <!-- Cada pergunta fica junto do seu link: no celular estreito, uma por linha -->
        <p class="flex flex-wrap justify-center gap-x-5 text-center text-apoio">
          <span class="whitespace-nowrap">
            Novo por aqui?
            <RouterLink :to="{ name: 'cadastro' }" class="link-de-texto">Criar conta</RouterLink>
          </span>
          <span class="whitespace-nowrap">
            Já tem conta?
            <RouterLink :to="{ name: 'entrar' }" class="link-de-texto">Entrar</RouterLink>
          </span>
        </p>
      </div>

      <ComoFunciona />

      <footer class="flex flex-wrap gap-x-5 text-[0.9375rem]">
        <RouterLink :to="{ name: 'termos' }" class="link-de-texto">Termos de uso</RouterLink>
        <RouterLink :to="{ name: 'privacidade' }" class="link-de-texto">Privacidade</RouterLink>
      </footer>
    </main>
  </div>
</template>
