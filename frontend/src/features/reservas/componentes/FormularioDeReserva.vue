<script setup lang="ts">
import { computed, nextTick, ref, useTemplateRef } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'

import BotaoPrincipal from '@/components/ui/BotaoPrincipal.vue'
import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import type { Viagem } from '@/features/viagens/api'
import { ErroDaApi } from '@/lib/api'
import { formatarCentavos } from '@/lib/utils/moeda'

import { reservarVagas } from '../api'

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
  <form class="grid gap-4" novalidate @submit.prevent="reservar">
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
      <RouterLink
        to="/perfil"
        class="inline-flex min-h-11 items-center font-bold text-placa-texto underline decoration-2 underline-offset-4 hover:decoration-ipe"
      >
        Cadastrar WhatsApp no perfil
      </RouterLink>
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

    <BotaoPrincipal type="submit" :carregando="reservando" texto-carregando="Reservando…">
      {{ vagas > 1 ? `Reservar ${vagas} vagas` : 'Reservar vaga' }}
    </BotaoPrincipal>
  </form>
</template>
