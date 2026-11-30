<script setup lang="ts">
import { computed, nextTick, ref, useTemplateRef } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'

import BotaoPrincipal from '@/components/ui/BotaoPrincipal.vue'
import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import type { Viagem } from '@/features/viagens/api'
import { ErroDaApi } from '@/lib/api'
import { formatarCentavos } from '@/lib/utils/moeda'

import { reservarVagas } from '../api'
import {
  sessaoDeTesteAtiva,
  TAXA_DE_TESTE_MINIMO_CENTAVOS,
  TAXA_DE_TESTE_PERCENTUAL,
  taxaPorVagaCentavos,
} from '../taxa-de-teste'

/**
 * Escolher quantas vagas e reservar (RF07, wireframe 05). A reserva é confirmada na hora (RN06) e
 * leva à tela "Reserva confirmada". Quando outra pessoa leva as vagas antes (RN05), avisa e pede à
 * página que recarregue a viagem, para as vagas livres mostradas ficarem certas.
 */
const props = defineProps<{
  viagem: Viagem
}>()

const emit = defineEmits<{
  /** A viagem ou a reserva da pessoa mudaram desde que a página carregou */
  'viagem-mudou': []
}>()

const router = useRouter()
const route = useRoute()

/** A API aceita até 6 por reserva, e nunca mais do que as livres */
const VAGAS_MAXIMO_POR_RESERVA = 6

const vagas = ref(1)
const reservando = ref(false)
const aviso = ref('')
const faltaWhatsapp = ref(false)

const caixaDeAviso = useTemplateRef<InstanceType<typeof AvisoDoFormulario>>('caixaDeAviso')
const caixaDoWhatsapp = useTemplateRef<HTMLElement>('caixaDoWhatsapp')

const maximo = computed(() => Math.min(VAGAS_MAXIMO_POR_RESERVA, props.viagem.vagasLivres))
const valorTotal = computed(() => vagas.value * props.viagem.precoCentavos)
const pontoFixo = computed(() => props.viagem.pontoDeEncontroFixo !== false)
const rotuloConfirmacao = computed(() =>
  props.viagem.tipoConfirmacao === 'APROVACAO'
    ? 'Sujeito à aprovação do motorista'
    : 'Reserva imediata',
)
const rotuloResposta = computed(() =>
  props.viagem.motorista.tempoMedioRespostaMinutos != null
    ? `Costuma responder em até ${props.viagem.motorista.tempoMedioRespostaMinutos} min`
    : 'Novo motorista',
)

// Só nas sessões de teste da Entrega 4 (taxa-de-teste.ts): lido uma vez, ao abrir a tela
const mostrarTaxa = sessaoDeTesteAtiva()
const taxaPorVaga = computed(() => taxaPorVagaCentavos(props.viagem.precoCentavos))
const taxaTotal = computed(() => vagas.value * taxaPorVaga.value)

function mudarVagas(passo: number) {
  vagas.value = Math.min(maximo.value, Math.max(1, vagas.value + passo))
}

async function mostrarAviso(mensagem: string) {
  aviso.value = mensagem
  await nextTick()
  caixaDeAviso.value?.focar()
}

async function reservar() {
  aviso.value = ''
  faltaWhatsapp.value = false
  reservando.value = true
  try {
    const reserva = await reservarVagas(props.viagem.id, vagas.value)
    await router.push({ name: 'reserva', params: { id: reserva.id } })
  } catch (erro) {
    if (!(erro instanceof ErroDaApi)) {
      await mostrarAviso('Não foi possível reservar agora. Confira sua conexão e tente de novo.')
    } else if (erro.codigo === 'WHATSAPP_OBRIGATORIO') {
      faltaWhatsapp.value = true
      await nextTick()
      caixaDoWhatsapp.value?.focus()
    } else if (erro.status === 401) {
      await router.push({ name: 'entrar', query: { voltarPara: route.fullPath } })
    } else {
      // SEM_VAGAS, VIAGEM_INDISPONIVEL, RESERVA_EXISTENTE: a mensagem da API já explica
      await mostrarAviso(erro.message)
      if (['SEM_VAGAS', 'VIAGEM_INDISPONIVEL', 'RESERVA_EXISTENTE'].includes(erro.codigo)) {
        vagas.value = 1
        emit('viagem-mudou')
      }
    }
  } finally {
    reservando.value = false
  }
}
</script>

<template>
  <!--
    Sem caixa própria (contents): os campos entram na grade da tela de detalhes, e assim a barra
    do botão gruda no rodapé desde o topo da tela, não só quando o formulário aparece
  -->
  <form class="contents" novalidate @submit.prevent="reservar">
    <AvisoDoFormulario v-if="aviso" ref="caixaDeAviso" :mensagem="aviso" />

    <div
      v-if="faltaWhatsapp"
      ref="caixaDoWhatsapp"
      role="alert"
      tabindex="-1"
      class="grid gap-2 rounded-placa border-2 border-ipe bg-ipe/15 px-4 py-3 text-[0.9375rem]"
    >
      <p class="font-semibold">
        Para reservar, cadastre seu WhatsApp no perfil. É por ele que o motorista combina o ponto de
        encontro com você.
      </p>
      <RouterLink to="/perfil" class="link-de-texto"> Cadastrar WhatsApp no perfil </RouterLink>
    </div>

    <div v-if="maximo > 1" class="grid gap-1.5">
      <p id="rotulo-vagas-da-reserva" class="text-[0.9375rem] font-bold">Quantas vagas?</p>
      <div class="flex items-center gap-3">
        <button
          type="button"
          class="grid size-12 cursor-pointer place-items-center rounded-placa border-2 border-linha bg-superficie text-2xl font-bold text-tinta hover:border-placa-texto disabled:cursor-not-allowed disabled:opacity-40"
          aria-label="Uma vaga a menos"
          :disabled="vagas <= 1"
          @click="mudarVagas(-1)"
        >
          −
        </button>
        <output
          class="min-w-10 text-center text-[1.5rem] font-extrabold tabular-nums"
          aria-live="polite"
          aria-labelledby="rotulo-vagas-da-reserva"
        >
          {{ vagas }}
        </output>
        <button
          type="button"
          class="grid size-12 cursor-pointer place-items-center rounded-placa border-2 border-linha bg-superficie text-2xl font-bold text-tinta hover:border-placa-texto disabled:cursor-not-allowed disabled:opacity-40"
          aria-label="Uma vaga a mais"
          :disabled="vagas >= maximo"
          @click="mudarVagas(1)"
        >
          +
        </button>
      </div>
    </div>

    <p v-if="viagem.precoCentavos > 0" class="text-[0.9375rem] text-apoio" aria-live="polite">
      Total a pagar ao motorista:
      <strong class="text-tinta">{{ formatarCentavos(valorTotal) }}</strong>
    </p>

    <!-- Como seria a cobrança de verdade: separada da viagem, paga ao app, por vaga -->
    <div
      v-if="mostrarTaxa"
      class="grid gap-0.5 rounded-placa border border-linha bg-superficie px-4 py-3"
      aria-live="polite"
    >
      <p class="flex items-baseline justify-between gap-3">
        <span class="font-bold">Taxa de reserva</span>
        <strong class="tabular-nums">{{ formatarCentavos(taxaTotal) }}</strong>
      </p>
      <p class="text-[0.9375rem] text-apoio">
        {{ formatarCentavos(taxaPorVaga) }} por vaga: {{ TAXA_DE_TESTE_PERCENTUAL }}% do valor, no
        mínimo {{ formatarCentavos(TAXA_DE_TESTE_MINIMO_CENTAVOS) }}. Paga ao app para garantir a
        vaga; não entra no valor da viagem e volta se o motorista cancelar.
      </p>
    </div>

    <!-- Resumo final antes de confirmar: embarque, regra de fixação e tipo de confirmação -->
    <div
      class="grid gap-1.5 rounded-placa border border-linha bg-superficie px-4 py-3 text-[0.9375rem]"
      aria-label="Resumo antes de confirmar"
    >
      <div class="flex flex-wrap items-center justify-between gap-2">
        <span class="font-bold text-apoio">Embarque</span>
        <span
          v-if="viagem.pontoDeEncontro"
          class="inline-flex items-center rounded-full px-2.5 py-0.5 text-[0.75rem] font-bold"
          :class="
            pontoFixo
              ? 'border border-placa-texto/30 bg-placa/10 text-placa-texto'
              : 'border border-ipe bg-ipe/20 text-tinta'
          "
        >
          {{ pontoFixo ? 'Ponto fixo' : 'Combinável com o motorista' }}
        </span>
      </div>
      <p class="font-bold break-words">
        {{ viagem.pontoDeEncontro ?? 'A combinar com o motorista pelo WhatsApp' }}
      </p>
      <p class="flex flex-wrap items-center gap-x-2 gap-y-0.5 text-[0.8125rem] text-apoio">
        <span class="font-semibold text-placa-texto">{{ rotuloConfirmacao }}</span>
        <span aria-hidden="true">·</span>
        <span>{{ rotuloResposta }}</span>
      </p>
    </div>

    <div class="barra-de-acao">
      <BotaoPrincipal
        type="submit"
        class="w-full"
        :carregando="reservando"
        texto-carregando="Reservando…"
      >
        {{ vagas > 1 ? `Reservar ${vagas} vagas` : 'Reservar vaga' }}
      </BotaoPrincipal>
    </div>
  </form>
</template>
