<script setup lang="ts">
import { ref, watch } from 'vue'

import CampoTexto from '@/components/ui/CampoTexto.vue'
import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import { ErroDaApi } from '@/lib/api'

import { solicitarVerificacao, type FaculdadeResumo, type SeloUniversitario } from '../api'
import CampoFaculdade from './CampoFaculdade.vue'
import SeloUniversitarioBadge from './SeloUniversitario.vue'

const props = defineProps<{
  selo: SeloUniversitario | null
  curso: string | null
}>()

const emailInstitucional = ref('')
const faculdade = ref<FaculdadeResumo | null>(null)
const curso = ref(props.curso ?? '')
const erro = ref('')
const erroFaculdade = ref('')
const mensagem = ref('')
const enviando = ref(false)

watch(
  () => props.curso,
  (novoCurso) => {
    curso.value = novoCurso ?? ''
  },
)

watch(faculdade, () => {
  erroFaculdade.value = ''
})

async function solicitar() {
  if (!faculdade.value) return
  erro.value = ''
  erroFaculdade.value = ''
  mensagem.value = ''
  enviando.value = true
  try {
    const resposta = await solicitarVerificacao({
      emailInstitucional: emailInstitucional.value.trim(),
      faculdadeId: faculdade.value.id,
      curso: curso.value.trim(),
    })
    mensagem.value = resposta.mensagem
  } catch (falha) {
    if (falha instanceof ErroDaApi) {
      if (falha.campos.faculdadeId) erroFaculdade.value = falha.campos.faculdadeId
      erro.value =
        falha.codigo === 'DOMINIO_INSTITUCIONAL_NAO_ACEITO'
          ? 'Use o e-mail da sua instituição, terminado em .br. E-mails pessoais, como Gmail, Hotmail ou BOL, não valem.'
          : falha.message
    } else {
      erro.value = 'Não foi possível enviar o pedido agora. Confira sua conexão e tente novamente.'
    }
  } finally {
    enviando.value = false
  }
}
</script>

<template>
  <section
    class="grid min-w-0 gap-4 border-t-2 border-linha pt-5"
    aria-labelledby="titulo-verificacao"
  >
    <div class="grid min-w-0 gap-2">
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

      <form class="grid min-w-0 gap-4" @submit.prevent="solicitar">
        <CampoTexto
          v-model="emailInstitucional"
          rotulo="E-mail institucional"
          type="email"
          autocomplete="email"
          placeholder="voce@estudante.ufla.br"
          maxlength="254"
          required
        />
        <CampoFaculdade
          id="faculdade-verificacao"
          v-model="faculdade"
          rotulo="Faculdade"
          :erro="erroFaculdade || undefined"
          required
        />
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
          :disabled="enviando || !faculdade"
          :aria-busy="enviando ? 'true' : undefined"
        >
          {{ enviando ? 'Enviando…' : 'Enviar link de confirmação' }}
        </button>
      </form>
    </template>
  </section>
</template>
