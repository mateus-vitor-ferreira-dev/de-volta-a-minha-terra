<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'

import CampoTexto from '@/components/ui/CampoTexto.vue'
import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import { ErroDaApi } from '@/lib/api'

import {
  buscarFaculdades,
  solicitarVerificacao,
  type FaculdadeResumo,
  type SeloUniversitario,
} from '../api'
import SeloUniversitarioBadge from './SeloUniversitario.vue'

const props = defineProps<{
  selo: SeloUniversitario | null
  curso: string | null
}>()

const ESPERA_DA_BUSCA_MS = 300

const faculdades = ref<FaculdadeResumo[]>([])
const buscaDeFaculdade = ref('')
/** O termo da última busca respondida, para o resultado não mudar enquanto a pessoa ainda digita */
const termoBuscado = ref('')
const emailInstitucional = ref('')
const faculdadeId = ref('')
const curso = ref(props.curso ?? '')
const erro = ref('')
const mensagem = ref('')
const carregando = ref(false)
const enviando = ref(false)

watch(
  () => props.curso,
  (novoCurso) => {
    curso.value = novoCurso ?? ''
  },
)

/** A API devolve no máximo 50: com 50, pode haver mais */
const LIMITE_DA_BUSCA = 50

/** Diz se a busca achou: sem isso, quem digita não sabe se a faculdade dele está na lista */
const resultadoDaBusca = computed(() => {
  if (carregando.value) return 'Buscando faculdades…'
  const termo = termoBuscado.value
  const total = faculdades.value.length
  if (!termo) return 'Digite o nome ou a sigla da sua faculdade para buscar entre todas do Brasil.'
  if (total === 0)
    return `Nenhuma faculdade encontrada para "${termo}". Tente a sigla ou outra parte do nome.`
  if (total >= LIMITE_DA_BUSCA)
    return `Muitas faculdades com "${termo}". Digite mais do nome para achar a sua.`
  const quantas = total === 1 ? '1 faculdade encontrada' : `${total} faculdades encontradas`
  return `${quantas} para "${termo}". Confira a escolhida no campo Faculdade.`
})

let temporizador: ReturnType<typeof setTimeout> | undefined
// Respostas fora de ordem: só vale a da última busca disparada
let numeroDaBusca = 0

async function carregarFaculdades(busca: string) {
  const numero = ++numeroDaBusca
  carregando.value = true
  try {
    const encontradas = await buscarFaculdades(busca)
    if (numero !== numeroDaBusca) return
    faculdades.value = encontradas
    termoBuscado.value = busca.trim()
    // A faculdade escolhida some da lista quando a busca muda: escolhe a primeira encontrada
    if (!encontradas.some((faculdade) => String(faculdade.id) === faculdadeId.value)) {
      faculdadeId.value = encontradas[0] ? String(encontradas[0].id) : ''
    }
  } catch {
    if (numero !== numeroDaBusca) return
    erro.value = 'Não foi possível carregar as faculdades. Tente novamente mais tarde.'
  } finally {
    if (numero === numeroDaBusca) carregando.value = false
  }
}

watch(buscaDeFaculdade, (busca) => {
  clearTimeout(temporizador)
  temporizador = setTimeout(() => carregarFaculdades(busca), ESPERA_DA_BUSCA_MS)
})

onMounted(async () => {
  if (props.selo) faculdadeId.value = String(props.selo.faculdadeId)
  await carregarFaculdades('')
})

onBeforeUnmount(() => clearTimeout(temporizador))

async function solicitar() {
  erro.value = ''
  mensagem.value = ''
  enviando.value = true
  try {
    const resposta = await solicitarVerificacao({
      emailInstitucional: emailInstitucional.value.trim(),
      faculdadeId: Number(faculdadeId.value),
      curso: curso.value.trim(),
    })
    mensagem.value = resposta.mensagem
  } catch (falha) {
    erro.value =
      falha instanceof ErroDaApi
        ? falha.codigo === 'DOMINIO_INSTITUCIONAL_NAO_ACEITO'
          ? 'Use o e-mail da sua instituição, terminado em .br. E-mails pessoais, como Gmail, Hotmail ou BOL, não valem.'
          : falha.message
        : 'Não foi possível enviar o pedido agora. Confira sua conexão e tente novamente.'
  } finally {
    enviando.value = false
  }
}
</script>

<template>
  <section class="grid gap-4 border-t-2 border-linha pt-5" aria-labelledby="titulo-verificacao">
    <div class="grid gap-2">
      <h2 id="titulo-verificacao" class="text-[1.0625rem] font-extrabold">
        Verificação universitária
      </h2>
      <SeloUniversitarioBadge :selo="selo" />
      <p v-if="selo" class="text-[0.9375rem] text-apoio">
        Seu e-mail foi confirmado. O selo aparece no seu perfil e nas viagens e reservas.
      </p>
      <p v-else class="text-[0.9375rem] text-apoio">
        Opcional. Confirme seu e-mail institucional para exibir um selo de estudante.
      </p>
    </div>

    <template v-if="!selo">
      <AvisoDoFormulario v-if="erro" :mensagem="erro" />
      <p v-if="mensagem" role="status" class="rounded-placa bg-placa/10 px-4 py-3 text-sm">
        {{ mensagem }}
      </p>

      <form class="grid gap-4" @submit.prevent="solicitar">
        <CampoTexto
          v-model="emailInstitucional"
          rotulo="E-mail institucional"
          type="email"
          autocomplete="email"
          placeholder="voce@estudante.ufla.br"
          maxlength="254"
          required
        />
        <CampoTexto
          v-model="buscaDeFaculdade"
          rotulo="Buscar faculdade"
          type="search"
          placeholder="Nome ou sigla, ex.: UFLA, Unifal"
          maxlength="60"
          autocomplete="off"
        />
        <p
          class="-mt-2 text-[0.875rem]"
          :class="
            !carregando && termoBuscado && faculdades.length === 0 ? 'text-erro' : 'text-apoio'
          "
          role="status"
          aria-live="polite"
        >
          {{ resultadoDaBusca }}
        </p>
        <label class="grid gap-1.5 text-[0.9375rem] font-bold" for="faculdade-verificacao">
          Faculdade
          <select
            id="faculdade-verificacao"
            v-model="faculdadeId"
            class="min-h-12 w-full rounded-placa border-2 border-linha bg-neblina px-3.5"
            required
            :disabled="faculdades.length === 0"
            :aria-busy="carregando ? 'true' : undefined"
          >
            <option value="" disabled>
              {{ carregando ? 'Buscando faculdades…' : 'Nenhuma faculdade encontrada' }}
            </option>
            <option
              v-for="faculdade in faculdades"
              :key="faculdade.id"
              :value="String(faculdade.id)"
            >
              {{ faculdade.sigla ? `${faculdade.nome} (${faculdade.sigla})` : faculdade.nome }}
            </option>
          </select>
        </label>
        <CampoTexto
          v-model="curso"
          rotulo="Curso"
          placeholder="Ex.: Engenharia Ambiental"
          maxlength="120"
          required
        />
        <p class="text-[0.8125rem] text-apoio">
          O link de confirmação será enviado para o e-mail institucional informado. Seu endereço não
          será exibido publicamente.
        </p>
        <button
          type="submit"
          class="botao-principal w-full"
          :disabled="enviando || !faculdadeId"
          :aria-busy="enviando ? 'true' : undefined"
        >
          {{ enviando ? 'Enviando…' : 'Enviar link de confirmação' }}
        </button>
      </form>
    </template>
  </section>
</template>
