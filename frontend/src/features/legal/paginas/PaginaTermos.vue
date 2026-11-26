<script setup lang="ts">
import TextoLegal from '../componentes/TextoLegal.vue'
import TextoDosTermos from '../componentes/TextoDosTermos.vue'
import { TEXTOS_LEGAIS } from '../textos'

/**
 * Termos de uso, aceitos no cadastro. O texto está em `TextoDosTermos`, que a janela do cadastro
 * também usa.
 */
const texto = TEXTOS_LEGAIS.termos
</script>

<template>
  <TextoLegal :titulo="texto.titulo" :versao="texto.versao">
    <TextoDosTermos />
  </TextoLegal>
</template>
