<script setup lang="ts">
import TextoLegal from '../componentes/TextoLegal.vue'
import TextoDaPrivacidade from '../componentes/TextoDaPrivacidade.vue'
import { TEXTOS_LEGAIS } from '../textos'

/**
 * Política de privacidade, aceita no cadastro. O texto está em `TextoDaPrivacidade`, que a janela
 * do cadastro também usa.
 */
const texto = TEXTOS_LEGAIS.privacidade
</script>

<template>
  <TextoLegal :titulo="texto.titulo" :versao="texto.versao">
    <TextoDaPrivacidade />
  </TextoLegal>
</template>
