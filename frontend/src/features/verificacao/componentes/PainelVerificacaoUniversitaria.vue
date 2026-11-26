<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'

import CampoTexto from '@/components/ui/CampoTexto.vue'
import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import { ErroDaApi } from '@/lib/api'

import {
  listarFaculdadesComDominio,
  solicitarVerificacao,
  type FaculdadeComDominio,
  type SeloUniversitario,
} from '../api'
import SeloUniversitarioBadge from './SeloUniversitario.vue'

const props = defineProps<{
  selo: SeloUniversitario | null
  curso: string | null
}>()

const faculdades = ref<FaculdadeComDominio[]>([])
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

onMounted(async () => {
  carregando.value = true
  try {
    faculdades.value = await listarFaculdadesComDominio()
    if (props.selo) faculdadeId.value = String(props.selo.faculdadeId)
  } catch {
    erro.value = 'Não foi possível carregar as faculdades habilitadas. Tente novamente mais tarde.'
  } finally {
    carregando.value = false
  }
})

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
          ? 'Este domínio ainda não é aceito. Entre em contato com o suporte para solicitar a inclusão.'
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
          placeholder="voce@ufla.br"
          maxlength="254"
          required
        />
        <label class="grid gap-1.5 text-[0.9375rem] font-bold" for="faculdade-verificacao">
          Faculdade
          <select
            id="faculdade-verificacao"
            v-model="faculdadeId"
            class="min-h-12 w-full rounded-placa border-2 border-linha bg-neblina px-3.5"
            required
            :disabled="carregando || faculdades.length === 0"
          >
            <option value="" disabled>Selecione sua faculdade</option>
            <option
              v-for="faculdade in faculdades"
              :key="faculdade.id"
              :value="String(faculdade.id)"
            >
              {{ faculdade.nome }}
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
          :disabled="carregando || enviando || faculdades.length === 0"
          :aria-busy="enviando ? 'true' : undefined"
        >
          {{ enviando ? 'Enviando…' : 'Enviar link de confirmação' }}
        </button>
      </form>
    </template>
  </section>
</template>
