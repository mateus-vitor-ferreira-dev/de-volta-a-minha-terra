<script setup lang="ts">
import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'

import ArtigoLegal from './ArtigoLegal.vue'

/** Moldura das páginas de termos e privacidade: a barra do topo e o texto. */
defineProps<{
  titulo: string
  versao: string
}>()

// Voltar leva à tela de onde a pessoa veio dentro do app; aberta direto pelo link, ao início
const anterior: unknown = window.history.state?.back
const voltarPara = typeof anterior === 'string' ? anterior : { name: 'inicio' }
</script>

<template>
  <div class="min-h-dvh bg-neblina">
    <CabecalhoDaTela :titulo="titulo" :voltar-para="voltarPara" />

    <main class="mx-auto w-full max-w-prose px-4 pt-6 pb-[max(3rem,env(safe-area-inset-bottom))]">
      <ArtigoLegal :versao="versao">
        <slot />
      </ArtigoLegal>
    </main>
  </div>
</template>
