<script setup lang="ts">
import {
  BUSCA_CIDADE_MINIMO,
  buscarCidades,
  formatarCidade,
  type CidadeResumo,
} from '@/lib/cidades'

import CampoCombobox from './CampoCombobox.vue'

/**
 * Autocompletar de cidades do IBGE no padrão combobox da WAI-ARIA: a partir de 2 letras, busca
 * em GET /api/cidades; escolhe com as setas e Enter ou com um toque. Mostra "Nome (UF)".
 *
 * Só uma cidade da lista vale: ao sair do campo sem escolher, o texto volta para a cidade atual.
 * Apagar o texto inteiro limpa a cidade.
 */
defineOptions({ inheritAttrs: false })

defineProps<{
  modelValue: CidadeResumo | null
  rotulo: string
  placeholder?: string
  erro?: string
  /** Texto de apoio embaixo do campo; o erro, quando há, aparece no lugar dele */
  dica?: string
  id?: string
}>()

const emit = defineEmits<{
  'update:modelValue': [cidade: CidadeResumo | null]
}>()

const MENSAGENS = {
  curto: `Digite pelo menos ${BUSCA_CIDADE_MINIMO} letras`,
  buscando: 'Buscando cidades…',
  vazio: 'Nenhuma cidade encontrada',
  falha: 'Não foi possível buscar as cidades. Tente de novo',
  encontrados: (total: number) =>
    `${total} ${total === 1 ? 'cidade encontrada' : 'cidades encontradas'}. Use as setas para escolher`,
}
</script>

<template>
  <CampoCombobox
    v-bind="$attrs"
    :id="id"
    :model-value="modelValue"
    :rotulo="rotulo"
    :placeholder="placeholder"
    :erro="erro"
    :dica="dica"
    :buscar="buscarCidades"
    :formatar="formatarCidade"
    :mensagens="MENSAGENS"
    :minimo-letras="BUSCA_CIDADE_MINIMO"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <template #opcao="{ item, ativo }">
      <span class="min-w-0 leading-snug break-words">
        {{ item.nome }}
        <span :class="ativo ? 'text-white/85' : 'text-apoio'">({{ item.uf }})</span>
      </span>
    </template>
  </CampoCombobox>
</template>
