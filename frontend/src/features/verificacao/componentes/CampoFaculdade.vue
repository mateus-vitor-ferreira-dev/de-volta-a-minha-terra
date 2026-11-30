<script setup lang="ts">
import CampoCombobox from '@/components/ui/CampoCombobox.vue'

import {
  buscarFaculdades,
  formatarFaculdade,
  LIMITE_BUSCA_FACULDADE,
  type FaculdadeResumo,
} from '../api'

/**
 * Autocompletar de faculdades no padrão combobox da WAI-ARIA: busca pelo nome ou sigla em
 * GET /api/verificacoes-universitarias/faculdades?busca=. Sem busca, sugere as faculdades com
 * domínio cadastrado (como UFLA e USP). Mostra "Nome (SIGLA)".
 *
 * Só uma faculdade da lista vale: ao sair sem escolher, o texto volta para a faculdade atual.
 * Apagar o texto inteiro limpa a escolha.
 */
defineOptions({ inheritAttrs: false })

withDefaults(
  defineProps<{
    modelValue: FaculdadeResumo | null
    rotulo?: string
    placeholder?: string
    erro?: string
    dica?: string
    id?: string
  }>(),
  {
    rotulo: 'Faculdade',
    placeholder: 'Nome ou sigla, ex.: UFLA, Unifal',
    dica: 'Digite o nome ou a sigla para buscar entre todas as faculdades do Brasil.',
  },
)

const emit = defineEmits<{
  'update:modelValue': [faculdade: FaculdadeResumo | null]
}>()

const MENSAGENS = {
  buscando: 'Buscando faculdades…',
  vazio: (termo: string) =>
    termo
      ? `Nenhuma faculdade encontrada para "${termo}". Tente a sigla ou outra parte do nome.`
      : 'Nenhuma faculdade encontrada',
  falha: 'Não foi possível buscar as faculdades. Tente de novo',
  encontrados: (total: number, termo: string) => {
    if (termo && total >= LIMITE_BUSCA_FACULDADE) {
      return `Muitas faculdades encontradas para "${termo}". Digite mais do nome para achar a sua. Use as setas para escolher`
    }
    const quantas = total === 1 ? '1 faculdade encontrada' : `${total} faculdades encontradas`
    return termo
      ? `${quantas} para "${termo}". Use as setas para escolher`
      : `${quantas}. Use as setas para escolher`
  },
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
    :buscar="buscarFaculdades"
    :formatar="formatarFaculdade"
    :mensagens="MENSAGENS"
    :minimo-letras="0"
    sugerir-sem-busca
    :limite-de-resultados="LIMITE_BUSCA_FACULDADE"
    aviso-de-limite="Mostrando as 50 primeiras. Digite mais do nome ou a sigla para filtrar."
    maxlength="60"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <template #opcao="{ item, ativo }">
      <span class="min-w-0 leading-snug break-words">
        {{ item.nome }}
        <span v-if="item.sigla" :class="ativo ? 'text-white/85' : 'text-apoio'"
          >({{ item.sigla }})</span
        >
      </span>
    </template>
  </CampoCombobox>
</template>
