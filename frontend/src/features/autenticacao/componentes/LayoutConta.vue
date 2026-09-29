<script setup lang="ts">
import CenaAnoitecer from './CenaAnoitecer.vue'

/** Moldura das telas de conta (entrar e cadastro): a cena da rodovia e a folha com o formulário. */
defineProps<{
  titulo: string
  subtitulo: string
  sentidoDoCarro?: 'indo' | 'voltando'
}>()
</script>

<template>
  <!--
    Celular em pé: cena em cima e formulário numa folha que sobe por cima dela.
    Tablet em pé: a mesma coisa, com a cena mais alta e o formulário centralizado no que sobra.
    Celular deitado e telas a partir de 1024px: cena e formulário lado a lado.
  -->
  <div
    class="flex min-h-dvh flex-col deitado:grid deitado:grid-cols-[minmax(0,0.85fr)_minmax(0,1fr)] lg:grid lg:grid-cols-[minmax(0,1.15fr)_minmax(0,1fr)]"
  >
    <CenaAnoitecer
      :sentido="sentidoDoCarro"
      class="h-[36dvh] max-h-[26rem] min-h-52 shrink-0 tela-baixa:h-[32dvh] tela-baixa:min-h-44 md:h-[44dvh] md:max-h-[36rem] deitado:sticky deitado:top-0 deitado:h-dvh! deitado:max-h-none deitado:min-h-0! lg:sticky lg:top-0 lg:h-dvh lg:max-h-none"
    />

    <main
      class="relative -mt-6 flex flex-1 rounded-t-[1.75rem] bg-neblina px-5 pt-8 pb-[max(3rem,env(safe-area-inset-bottom))] sm:px-8 md:items-center deitado:mt-0 deitado:items-center deitado:rounded-none deitado:py-6 deitado:pr-[max(1.25rem,env(safe-area-inset-right))] tela-baixa:pt-7 lg:mt-0 lg:items-center lg:rounded-none lg:px-12"
    >
      <div
        class="mx-auto grid w-full max-w-sm content-start gap-8 deitado:gap-5 tela-baixa:gap-6 xl:max-w-md"
      >
        <header class="grid gap-2 deitado:gap-1">
          <h1
            class="text-[1.75rem] leading-tight font-extrabold tracking-[-0.015em] text-balance sm:text-[2rem] tela-baixa:text-[1.75rem]"
          >
            {{ titulo }}
          </h1>
          <p class="text-apoio">{{ subtitulo }}</p>
        </header>

        <slot />
      </div>
    </main>
  </div>
</template>
