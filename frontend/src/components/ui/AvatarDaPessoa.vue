<script setup lang="ts">
import { computed, ref, watch } from 'vue'

/**
 * Foto redonda de uma pessoa ou, sem foto (ou com link quebrado), as iniciais do nome. É decorativa:
 * o nome sempre aparece ao lado, então o leitor de tela pula. O tamanho vem da classe (ex.: size-14).
 */
const props = defineProps<{
  nome: string
  fotoUrl?: string | null
}>()

const fotoQuebrada = ref(false)
watch(
  () => props.fotoUrl,
  () => (fotoQuebrada.value = false),
)

const iniciais = computed(
  () =>
    props.nome
      .trim()
      .split(/\s+/)
      .filter(Boolean)
      .slice(0, 2)
      .map((parte) => parte[0]?.toUpperCase())
      .join('') || '?',
)
</script>

<template>
  <img
    v-if="fotoUrl && !fotoQuebrada"
    :src="fotoUrl"
    alt=""
    class="shrink-0 rounded-full border-2 border-linha object-cover"
    referrerpolicy="no-referrer"
    @error="fotoQuebrada = true"
  />
  <span
    v-else
    class="flex shrink-0 items-center justify-center rounded-full border-2 border-linha bg-neblina text-xl font-extrabold text-placa-texto"
    aria-hidden="true"
  >
    {{ iniciais }}
  </span>
</template>
