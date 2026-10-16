<script setup lang="ts">
import CabecalhoDaTela from '../componentes/CabecalhoDaTela.vue'

/** Provisória: o destino dos cartões da busca. A tela de detalhes de verdade vem com o RF06 (#11). */
defineProps<{
  id: string
}>()
</script>

<template>
  <div class="min-h-dvh bg-neblina">
    <CabecalhoDaTela titulo="Detalhes da viagem" :voltar-para="{ name: 'buscar' }" />
  </div>
</template>
