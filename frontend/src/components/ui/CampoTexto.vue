<script setup lang="ts">
import { computed, useId } from 'vue'

/** Campo com rótulo sempre visível e erro logo abaixo, ligado ao input por aria-describedby. */
defineOptions({ inheritAttrs: false })

const props = defineProps<{
  rotulo: string
  erro?: string
  dica?: string
}>()

const valor = defineModel<string>({ required: true })

const id = useId()
const idDescricao = computed(() => (props.erro || props.dica ? `${id}-descricao` : undefined))
</script>

<template>
  <div class="grid gap-1.5">
    <label :for="id" class="text-[0.9375rem] font-bold">{{ rotulo }}</label>
    <div class="relative">
      <input
        :id="id"
        v-model="valor"
        v-bind="$attrs"
        :aria-invalid="erro ? 'true' : undefined"
        :aria-describedby="idDescricao"
        class="min-h-12 w-full min-w-0 rounded-placa border-2 bg-neblina px-3.5 pt-3 pb-2.5 text-tinta transition-colors placeholder:text-apoio"
        :class="[
          erro ? 'border-erro' : 'border-linha focus-visible:border-placa-texto',
          $slots.acao ? 'pr-14' : '',
        ]"
      />
      <div v-if="$slots.acao" class="absolute inset-y-0 right-1 flex items-center">
        <slot name="acao" />
      </div>
    </div>
    <p v-if="erro" :id="idDescricao" class="text-[0.9375rem] text-erro">{{ erro }}</p>
    <p v-else-if="dica" :id="idDescricao" class="text-[0.9375rem] text-apoio">{{ dica }}</p>
  </div>
</template>
