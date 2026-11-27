<script setup lang="ts" generic="T extends { id: number | string }">
import { computed, nextTick, onBeforeUnmount, ref, shallowRef, useId, watch } from 'vue'

/**
 * Combobox genérico no padrão WAI-ARIA: busca assíncrona com debounce, seleção por toque ou
 * teclado (setas, Enter, Esc), anúncio de resultados para leitor de tela e restauração do valor
 * anterior ao sair sem escolher. Apagar o texto inteiro limpa o valor selecionado.
 */
defineOptions({ inheritAttrs: false })

const props = withDefaults(
  defineProps<{
    modelValue: T | null
    rotulo: string
    buscar: (termo: string) => Promise<T[]>
    formatar: (item: T) => string
    mensagens: {
      curto?: string
      buscando: string
      vazio: string | ((termo: string) => string)
      falha: string
      encontrados: (total: number, termo: string) => string
    }
    placeholder?: string
    erro?: string
    /** Texto de apoio embaixo do campo; o erro, quando há, aparece no lugar dele */
    dica?: string
    id?: string
    /** Mínimo de letras para disparar a busca (padrão: 0) */
    minimoLetras?: number
    /** Se true, ao focar com o campo vazio ou limpar o texto, sugere resultados para busca "" */
    sugerirSemBusca?: boolean
    /** Espera após parar de digitar antes de chamar `buscar` (padrão: 250 ms) */
    esperaMs?: number
    /** Quando a busca atinge esse limite, mostra `avisoDeLimite` no rodapé da lista */
    limiteDeResultados?: number
    avisoDeLimite?: string
  }>(),
  {
    minimoLetras: 0,
    sugerirSemBusca: false,
    esperaMs: 250,
  },
)

const emit = defineEmits<{
  'update:modelValue': [item: T | null]
}>()

defineSlots<{
  opcao?: (props: { item: T; ativo: boolean }) => unknown
}>()

type Situacao = 'parado' | 'curto' | 'buscando' | 'pronto' | 'vazio' | 'falha'

const idGerado = useId()
const idCampo = computed(() => props.id ?? idGerado)
const idLista = computed(() => `${idCampo.value}-lista`)
const idErro = computed(() => `${idCampo.value}-erro`)
const idDica = computed(() => `${idCampo.value}-dica`)

const texto = ref(props.modelValue ? props.formatar(props.modelValue) : '')
const opcoes = shallowRef<T[]>([])
const situacao = ref<Situacao>('parado')
const indiceAtivo = ref(-1)
/** Último termo efetivamente respondido pela busca, para mensagens coerentes */
const termoBuscado = ref('')

let temporizador: ReturnType<typeof setTimeout> | undefined
// Respostas fora de ordem: só vale a da última busca disparada
let numeroDaBusca = 0

const listaAberta = computed(() => situacao.value === 'pronto' && opcoes.value.length > 0)
const atingiuLimite = computed(
  () =>
    props.limiteDeResultados !== undefined &&
    Boolean(props.avisoDeLimite && termoBuscado.value) &&
    opcoes.value.length >= props.limiteDeResultados,
)
const mensagem = computed(() => {
  if (situacao.value === 'curto') {
    return props.mensagens.curto ?? `Digite pelo menos ${props.minimoLetras} letras`
  }
  if (situacao.value === 'buscando') return props.mensagens.buscando
  if (situacao.value === 'vazio') {
    return typeof props.mensagens.vazio === 'function'
      ? props.mensagens.vazio(termoBuscado.value)
      : props.mensagens.vazio
  }
  if (situacao.value === 'falha') return props.mensagens.falha
  return ''
})
const anuncio = computed(() => {
  if (!listaAberta.value) return mensagem.value
  return props.mensagens.encontrados(opcoes.value.length, termoBuscado.value)
})
const idOpcaoAtiva = computed(() => {
  const item = opcoes.value[indiceAtivo.value]
  return listaAberta.value && item ? idDaOpcao(item) : undefined
})

watch(
  () => props.modelValue,
  (item) => {
    texto.value = item ? props.formatar(item) : ''
  },
)

onBeforeUnmount(() => clearTimeout(temporizador))

function idDaOpcao(item: T): string {
  return `${idLista.value}-${item.id}`
}

function fechar() {
  clearTimeout(temporizador)
  numeroDaBusca++
  situacao.value = 'parado'
  opcoes.value = []
  indiceAtivo.value = -1
}

function aoFocar() {
  if (!props.sugerirSemBusca || listaAberta.value || situacao.value === 'buscando') return
  if (!texto.value.trim()) {
    situacao.value = 'buscando'
    void executarBusca('')
  }
}

function aoDigitar(evento: Event) {
  texto.value = (evento.target as HTMLInputElement).value
  const busca = texto.value.trim()
  fechar()

  if (!busca) {
    if (props.modelValue) emit('update:modelValue', null)
    if (props.sugerirSemBusca) {
      situacao.value = 'buscando'
      void executarBusca('')
    }
    return
  }
  if (busca.length < props.minimoLetras) {
    situacao.value = 'curto'
    return
  }
  situacao.value = 'buscando'
  temporizador = setTimeout(() => {
    void executarBusca(busca)
  }, props.esperaMs)
}

async function executarBusca(busca: string) {
  const numero = ++numeroDaBusca
  try {
    const encontradas = await props.buscar(busca)
    if (numero !== numeroDaBusca) return
    termoBuscado.value = busca
    opcoes.value = encontradas
    indiceAtivo.value = encontradas.length ? 0 : -1
    situacao.value = encontradas.length ? 'pronto' : 'vazio'
  } catch {
    if (numero === numeroDaBusca) situacao.value = 'falha'
  }
}

function selecionar(item: T) {
  fechar()
  texto.value = props.formatar(item)
  emit('update:modelValue', item)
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
    if (!listaAberta.value) {
      if (evento.key === 'ArrowDown' && props.sugerirSemBusca && situacao.value !== 'buscando') {
        evento.preventDefault()
        const valorAtual = props.modelValue ? props.formatar(props.modelValue) : ''
        const busca = texto.value.trim() === valorAtual ? '' : texto.value.trim()
        situacao.value = 'buscando'
        void executarBusca(busca)
      }
      return
    }
    evento.preventDefault()
    void moverDestaque(evento.key === 'ArrowDown' ? 1 : -1)
  } else if (evento.key === 'Enter') {
    const item = opcoes.value[indiceAtivo.value]
    if (!listaAberta.value || !item) return
    // Escolhe a opção sem enviar o formulário
    evento.preventDefault()
    selecionar(item)
  } else if (evento.key === 'Escape' && situacao.value !== 'parado') {
    evento.preventDefault()
    fechar()
  }
}

/** Saiu sem escolher: volta para o valor atual, para não ficar texto que não é opção nenhuma. */
function aoSair() {
  fechar()
  texto.value = props.modelValue ? props.formatar(props.modelValue) : ''
}
</script>

<template>
  <div class="grid min-w-0 gap-1.5">
    <label :for="idCampo" class="text-[0.9375rem] font-bold">{{ rotulo }}</label>
    <div class="relative min-w-0">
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
        class="min-h-12 w-full min-w-0 rounded-placa border-2 bg-neblina px-3.5 pt-3 pb-2.5 text-tinta transition-colors placeholder:text-apoio"
        :class="erro ? 'border-erro' : 'border-linha focus-visible:border-placa-texto'"
        @focus="aoFocar"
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
          v-for="(item, indice) in opcoes"
          :id="idDaOpcao(item)"
          :key="item.id"
          role="option"
          :aria-selected="indice === indiceAtivo ? 'true' : 'false'"
          class="flex min-h-11 cursor-pointer items-center px-3.5 pt-2.5 pb-2"
          :class="indice === indiceAtivo ? 'bg-placa text-white' : 'text-tinta'"
          @mousedown.prevent
          @mouseenter="indiceAtivo = indice"
          @click="selecionar(item)"
        >
          <slot name="opcao" :item="item" :ativo="indice === indiceAtivo">
            <span class="min-w-0 leading-snug break-words">{{ formatar(item) }}</span>
          </slot>
        </li>
        <li
          v-if="atingiuLimite"
          role="presentation"
          class="border-t border-linha px-3.5 py-2 text-[0.8125rem] leading-snug break-words text-apoio"
        >
          {{ avisoDeLimite }}
        </li>
      </ul>

      <p
        v-if="mensagem"
        class="absolute inset-x-0 top-full z-20 mt-1 rounded-placa border-2 border-linha bg-superficie px-3.5 pt-2.5 pb-2 text-[0.9375rem] leading-snug break-words text-apoio shadow-lg"
        aria-hidden="true"
      >
        {{ mensagem }}
      </p>
    </div>
    <p v-if="erro" :id="idErro" class="text-[0.9375rem] break-words text-erro">{{ erro }}</p>
    <p v-else-if="dica" :id="idDica" class="text-[0.9375rem] break-words text-apoio">{{ dica }}</p>
    <p class="sr-only" role="status" aria-live="polite">{{ anuncio }}</p>
  </div>
</template>
