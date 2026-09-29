<script setup lang="ts">
import { ref } from 'vue'

import CampoTexto from '@/components/ui/CampoTexto.vue'

/** Campo de senha com o botão de mostrar e esconder. Os demais atributos vão para o input. */
defineOptions({ inheritAttrs: false })

defineProps<{
  rotulo: string
  erro?: string
  dica?: string
}>()

const valor = defineModel<string>({ required: true })
const mostrandoSenha = ref(false)
</script>

<template>
  <CampoTexto
    v-model="valor"
    v-bind="$attrs"
    :rotulo="rotulo"
    :erro="erro"
    :dica="dica"
    :type="mostrandoSenha ? 'text' : 'password'"
  >
    <template #acao>
      <button
        type="button"
        class="grid size-11 cursor-pointer place-items-center rounded-placa text-apoio hover:text-tinta"
        :aria-label="mostrandoSenha ? 'Esconder senha' : 'Mostrar senha'"
        :aria-pressed="mostrandoSenha"
        @click="mostrandoSenha = !mostrandoSenha"
      >
        <svg
          viewBox="0 0 24 24"
          class="size-5"
          fill="none"
          stroke="currentColor"
          stroke-width="2"
          stroke-linecap="round"
          stroke-linejoin="round"
          aria-hidden="true"
        >
          <path d="M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12Z" />
          <circle cx="12" cy="12" r="3" />
          <path v-if="mostrandoSenha" d="m3 3 18 18" />
        </svg>
      </button>
    </template>
  </CampoTexto>
</template>
