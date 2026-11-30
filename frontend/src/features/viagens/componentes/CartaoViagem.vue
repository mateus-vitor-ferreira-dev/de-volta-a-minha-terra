<script setup lang="ts">
import { computed } from 'vue'
import { RouterLink } from 'vue-router'

import SeloUniversitarioBadge from '@/features/verificacao/componentes/SeloUniversitario.vue'
import { formatarDia, formatarHora } from '@/lib/utils/data'

import type { ViagemEncontrada } from '../busca'
import { descreverValor, descreverVagas } from '../formatacao'

/**
 * Viagem na lista de resultados (wireframe 04): hora, valor, ponto de encontro com regra de
 * fixação, quem leva, selo, confirmação e vagas. Curso e cidade natal ficam no cartão porque a
 * escolha é por afinidade (Entrega 2: P01, P02, P05), sem exigir cliques extras para expandir.
 * Nas datas próximas, `mostrarData` põe o dia em destaque no topo do cartão.
 */
const props = defineProps<{
  viagem: ViagemEncontrada
  mostrarData?: boolean
}>()

/** "Agronomia, de Guapé (MG)", só com o que o motorista preencheu no perfil */
const afinidade = computed(() => {
  const { cursoDoMotorista: curso, cidadeNatalDoMotorista: natal } = props.viagem
  return [curso, natal && `de ${natal.nome} (${natal.uf})`].filter(Boolean).join(', ')
})

const ultimaVaga = computed(() => props.viagem.vagasLivres === 1)
const pontoFixo = computed(() => props.viagem.pontoDeEncontroFixo !== false)
const rotuloConfirmacao = computed(() =>
  props.viagem.tipoConfirmacao === 'APROVACAO'
    ? 'Sujeito à aprovação do motorista'
    : 'Reserva imediata',
)
const rotuloResposta = computed(() =>
  props.viagem.tempoMedioRespostaMinutos != null
    ? `Costuma responder em até ${props.viagem.tempoMedioRespostaMinutos} min`
    : 'Novo motorista',
)
</script>

<template>
  <RouterLink
    :to="{ name: 'viagem', params: { id: viagem.id } }"
    class="grid gap-3 rounded-cartao border border-linha bg-superficie p-4 transition-colors duration-150 hover:border-placa-texto"
  >
    <div class="grid gap-1.5">
      <!-- O dia como selo, igual ao wireframe 04: separa as viagens de datas diferentes -->
      <p
        v-if="mostrarData"
        class="justify-self-start rounded-full bg-terra/12 px-3 py-0.5 text-[0.9375rem] font-bold whitespace-nowrap text-terra"
      >
        {{ formatarDia(viagem.partidaEm) }}
      </p>
      <div class="flex flex-wrap items-start justify-between gap-x-3 gap-y-1">
        <p class="text-[1.625rem] leading-tight font-extrabold tabular-nums">
          <span class="sr-only">Saída às </span>{{ formatarHora(viagem.partidaEm) }}
        </p>
        <!-- Valor e vagas juntos: é o que se compara entre uma carona e outra -->
        <div class="grid justify-items-end gap-1">
          <p class="text-[1.125rem] leading-tight font-extrabold text-placa-texto">
            {{ descreverValor(viagem.precoCentavos) }}
          </p>
          <!-- A última vaga em amarelo: quem está em dúvida sabe que precisa decidir logo -->
          <p
            class="rounded-full px-2.5 py-0.5 text-[0.875rem] font-bold whitespace-nowrap"
            :class="ultimaVaga ? 'bg-ipe text-sobre-ipe' : 'bg-placa-texto/12 text-placa-texto'"
          >
            {{ ultimaVaga ? 'Última vaga' : `${descreverVagas(viagem.vagasLivres)} livres` }}
          </p>
        </div>
      </div>
    </div>

    <div class="flex items-center justify-between gap-3 border-t border-linha pt-3">
      <div class="grid min-w-0 gap-1">
        <p class="font-bold break-words">
          <span class="sr-only">Motorista: </span>{{ viagem.nomeDoMotorista }}
        </p>
        <p v-if="afinidade" class="text-[0.9375rem] leading-snug break-words text-apoio">
          {{ afinidade }}
        </p>
        <SeloUniversitarioBadge
          :selo="viagem.verificacaoUniversitariaDoMotorista"
          mostrar-nao-verificado
        />
        <div v-if="viagem.pontoDeEncontro" class="mt-0.5 grid gap-1">
          <p class="flex min-w-0 items-start gap-1.5 text-[0.9375rem]">
            <svg
              viewBox="0 0 24 24"
              class="mt-0.5 size-4 shrink-0 text-terra"
              fill="none"
              stroke="currentColor"
              stroke-width="2.25"
              stroke-linecap="round"
              stroke-linejoin="round"
              aria-hidden="true"
            >
              <path d="M12 21s-7-6.2-7-11.5a7 7 0 0 1 14 0C19 14.8 12 21 12 21z" />
              <circle cx="12" cy="9.5" r="2.5" />
            </svg>
            <span class="min-w-0 font-semibold break-words">
              <span class="sr-only">Ponto de encontro: </span>{{ viagem.pontoDeEncontro }}
            </span>
          </p>
          <span
            class="inline-flex w-fit items-center rounded-full px-2.5 py-0.5 text-[0.75rem] font-bold"
            :class="
              pontoFixo
                ? 'border border-placa-texto/30 bg-placa/10 text-placa-texto'
                : 'border border-ipe bg-ipe/20 text-tinta'
            "
          >
            {{ pontoFixo ? 'Ponto fixo' : 'Combinável com o motorista' }}
          </span>
        </div>
        <p class="mt-0.5 flex flex-wrap items-center gap-x-2 gap-y-0.5 text-[0.8125rem] text-apoio">
          <span class="font-semibold text-tinta">{{ rotuloConfirmacao }}</span>
          <span aria-hidden="true">·</span>
          <span>{{ rotuloResposta }}</span>
        </p>
      </div>
      <svg
        viewBox="0 0 24 24"
        class="size-5 shrink-0 text-apoio"
        fill="none"
        stroke="currentColor"
        stroke-width="2.25"
        stroke-linecap="round"
        stroke-linejoin="round"
        aria-hidden="true"
      >
        <path d="m9 18 6-6-6-6" />
      </svg>
    </div>
  </RouterLink>
</template>
