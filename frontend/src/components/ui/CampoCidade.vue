<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, ref, useId, watch } from 'vue'

import {
  BUSCA_CIDADE_MINIMO,
  buscarCidades,
  formatarCidade,
  type CidadeResumo,
} from '@/lib/cidades'

/**
 * Autocompletar de cidades do IBGE no padrão combobox da WAI-ARIA: a partir de 2 letras, busca
 * em GET /api/cidades; escolhe com as setas e Enter ou com um toque. Mostra "Nome (UF)".
 *
 * Só uma cidade da lista vale: ao sair do campo sem escolher, o texto volta para a cidade atual.
 * Apagar o texto inteiro limpa a cidade.
 */
defineOptions({ inheritAttrs: false })

const props = defineProps<{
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

const ESPERA_DA_BUSCA_MS = 250

type Situacao = 'parado' | 'curto' | 'buscando' | 'pronto' | 'vazio' | 'falha'

const idGerado = useId()
const idCampo = computed(() => props.id ?? idGerado)
const idLista = computed(() => `${idCampo.value}-lista`)
const idErro = computed(() => `${idCampo.value}-erro`)
const idDica = computed(() => `${idCampo.value}-dica`)

const texto = ref(props.modelValue ? formatarCidade(props.modelValue) : '')
const opcoes = ref<CidadeResumo[]>([])
const situacao = ref<Situacao>('parado')
const indiceAtivo = ref(-1)

let temporizador: ReturnType<typeof setTimeout> | undefined
// Respostas fora de ordem: só vale a da última busca disparada
let numeroDaBusca = 0

const listaAberta = computed(() => situacao.value === 'pronto' && opcoes.value.length > 0)
const mensagem = computed(() => {
  if (situacao.value === 'curto') return `Digite pelo menos ${BUSCA_CIDADE_MINIMO} letras`
  if (situacao.value === 'buscando') return 'Buscando cidades…'
  if (situacao.value === 'vazio') return 'Nenhuma cidade encontrada'
  if (situacao.value === 'falha') return 'Não foi possível buscar as cidades. Tente de novo'
  return ''
})
const anuncio = computed(() => {
  if (!listaAberta.value) return mensagem.value
  const total = opcoes.value.length
  return `${total} ${total === 1 ? 'cidade encontrada' : 'cidades encontradas'}. Use as setas para escolher`
})
const idOpcaoAtiva = computed(() => {
  const cidade = opcoes.value[indiceAtivo.value]
  return listaAberta.value && cidade ? idDaOpcao(cidade) : undefined
})

watch(
  () => props.modelValue,
  (cidade) => {
    texto.value = cidade ? formatarCidade(cidade) : ''
  },
)

onBeforeUnmount(() => clearTimeout(temporizador))

function idDaOpcao(cidade: CidadeResumo): string {
  return `${idLista.value}-${cidade.id}`
}

function fechar() {
  clearTimeout(temporizador)
  numeroDaBusca++
  situacao.value = 'parado'
  opcoes.value = []
  indiceAtivo.value = -1
}

function aoDigitar(evento: Event) {
  texto.value = (evento.target as HTMLInputElement).value
  const busca = texto.value.trim()
  fechar()

  if (!busca) {
    if (props.modelValue) emit('update:modelValue', null)
    return
  }
  if (busca.length < BUSCA_CIDADE_MINIMO) {
    situacao.value = 'curto'
    return
  }
  situacao.value = 'buscando'
  temporizador = setTimeout(() => buscar(busca), ESPERA_DA_BUSCA_MS)
}

async function buscar(busca: string) {
  const numero = ++numeroDaBusca
  try {
    const encontradas = await buscarCidades(busca)
    if (numero !== numeroDaBusca) return
    opcoes.value = encontradas
    indiceAtivo.value = encontradas.length ? 0 : -1
    situacao.value = encontradas.length ? 'pronto' : 'vazio'
  } catch {
    if (numero === numeroDaBusca) situacao.value = 'falha'
  }
}

function selecionar(cidade: CidadeResumo) {
  fechar()
  texto.value = formatarCidade(cidade)
  emit('update:modelValue', cidade)
}

async function moverDestaque(passo: number) {
  if (!listaAberta.value) return
  const total = opcoes.value.length
  indiceAtivo.value = (indiceAtivo.value + passo + total) % total
  await nextTick()
  const ativa = idOpcaoAtiva.value ? document.getElementById(idOpcaoAtiva.value) : null
  ativa?.scrollIntoView?.({ block: 'nearest' })
}

function aoTeclar(evento: KeyboardEvent) {
  if (evento.key === 'ArrowDown' || evento.key === 'ArrowUp') {
    if (!listaAberta.value) return
    evento.preventDefault()
    void moverDestaque(evento.key === 'ArrowDown' ? 1 : -1)
  } else if (evento.key === 'Enter') {
    const cidade = opcoes.value[indiceAtivo.value]
    if (!listaAberta.value || !cidade) return
    // Escolhe a cidade sem enviar o formulário
    evento.preventDefault()
    selecionar(cidade)
  } else if (evento.key === 'Escape' && situacao.value !== 'parado') {
    evento.preventDefault()
    fechar()
  }
}

/** Saiu sem escolher: volta para a cidade atual, para não ficar texto que não é cidade nenhuma. */
function aoSair() {
  fechar()
  texto.value = props.modelValue ? formatarCidade(props.modelValue) : ''
}
</script>

<template>
  <div class="grid gap-1.5">
    <label :for="idCampo" class="text-[0.9375rem] font-bold">{{ rotulo }}</label>
    <div class="relative">
      <input
        :id="idCampo"
        v-bind="$attrs"
        :value="texto"
        type="text"
        role="combobox"
        autocomplete="off"
        autocapitalize="words"
        spellcheck="false"
        aria-autocomplete="list"
        :aria-expanded="listaAberta ? 'true' : 'false'"
        :aria-controls="idLista"
        :aria-activedescendant="idOpcaoAtiva"
        :aria-invalid="erro ? 'true' : undefined"
        :aria-describedby="erro ? idErro : dica ? idDica : undefined"
        :placeholder="placeholder"
        class="min-h-12 w-full rounded-placa border-2 bg-neblina px-3.5 pt-3 pb-2.5 text-tinta transition-colors placeholder:text-apoio"
        :class="erro ? 'border-erro' : 'border-linha focus-visible:border-placa-texto'"
        @input="aoDigitar"
        @keydown="aoTeclar"
        @blur="aoSair"
      />

      <ul
        :id="idLista"
        role="listbox"
        :aria-label="rotulo"
        class="absolute inset-x-0 top-full z-20 mt-1 max-h-64 overflow-y-auto rounded-placa border-2 border-linha bg-superficie py-1 shadow-lg"
        :class="{ hidden: !listaAberta }"
      >
        <li
          v-for="(cidade, indice) in opcoes"
          :id="idDaOpcao(cidade)"
          :key="cidade.id"
          role="option"
          :aria-selected="indice === indiceAtivo ? 'true' : 'false'"
          class="flex min-h-11 cursor-pointer items-center px-3.5 pt-2.5 pb-2"
          :class="indice === indiceAtivo ? 'bg-placa text-white' : 'text-tinta'"
          @mousedown.prevent
          @mouseenter="indiceAtivo = indice"
          @click="selecionar(cidade)"
        >
          <span>
            {{ cidade.nome }}
            <span :class="indice === indiceAtivo ? 'text-white/85' : 'text-apoio'"
              >({{ cidade.uf }})</span
            >
          </span>
        </li>
      </ul>

      <p
        v-if="mensagem"
        class="absolute inset-x-0 top-full z-20 mt-1 rounded-placa border-2 border-linha bg-superficie px-3.5 pt-2.5 pb-2 text-[0.9375rem] text-apoio shadow-lg"
        aria-hidden="true"
      >
        {{ mensagem }}
      </p>
    </div>
    <p v-if="erro" :id="idErro" class="text-[0.9375rem] text-erro">{{ erro }}</p>
    <p v-else-if="dica" :id="idDica" class="text-[0.9375rem] text-apoio">{{ dica }}</p>
    <p class="sr-only" role="status" aria-live="polite">{{ anuncio }}</p>
  </div>
</template>
