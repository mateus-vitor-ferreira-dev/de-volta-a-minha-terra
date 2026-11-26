<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'

import PlacaDaRota from '@/components/ui/PlacaDaRota.vue'
import { listarMinhasReservas } from '@/features/reservas/api'
import { listarMinhasViagens } from '@/features/viagens/api'
import { descreverVagas } from '@/features/viagens/formatacao'
import { formatarPartida } from '@/lib/utils/data'

import { escolherProximaViagem, type ProximaViagem } from '../proxima-viagem'

/**
 * "Sua próxima viagem" no topo do início, de quem vai como passageiro ou como motorista. Sem
 * nenhuma viagem marcada, ou se a consulta falhar, não aparece: o resto do início segue igual.
 */
const proxima = ref<ProximaViagem | null>(null)

const destino = computed(() => {
  const p = proxima.value
  if (!p) return null
  return p.papel === 'passageiro'
    ? { name: 'reserva', params: { id: p.reserva.id } }
    : { name: 'viagem', params: { id: p.viagem.id } }
})

/** "1 vaga com Ana Paula Rezende", como em Minhas reservas, ou "Você dirige: 1 de 3 vagas reservadas" */
const papel = computed(() => {
  const p = proxima.value
  if (!p) return ''
  if (p.papel === 'passageiro') {
    return `${descreverVagas(p.reserva.vagas)} com ${p.viagem.motorista.nome}`
  }
  const reservadas = p.viagem.vagasTotal - p.viagem.vagasLivres
  return reservadas === 0
    ? 'Você dirige: nenhuma vaga reservada ainda'
    : `Você dirige: ${reservadas} de ${descreverVagas(p.viagem.vagasTotal)} reservadas`
})

onMounted(async () => {
  try {
    const [reservas, viagens] = await Promise.all([listarMinhasReservas(), listarMinhasViagens()])
    proxima.value = escolherProximaViagem(reservas, viagens)
  } catch {
    proxima.value = null
  }
})
</script>

<template>
  <section v-if="proxima && destino" class="grid gap-2" aria-labelledby="titulo-proxima-viagem">
    <h2 id="titulo-proxima-viagem" class="text-[0.9375rem] font-bold text-apoio">
      Sua próxima viagem
    </h2>
    <RouterLink
      :to="destino"
      class="grid gap-3 rounded-cartao border border-linha bg-superficie p-3 pb-4 transition-colors duration-150 hover:border-placa-texto"
    >
      <PlacaDaRota
        :origem="proxima.viagem.origem.nome"
        :destino="proxima.viagem.destino.nome"
        :partida="formatarPartida(proxima.viagem.partidaEm)"
        tamanho="compacta"
      />
      <div class="flex items-center justify-between gap-3 px-1">
        <div class="grid min-w-0 gap-1">
          <p
            v-if="proxima.viagem.pontoDeEncontro"
            class="flex items-start gap-1.5 text-[0.9375rem]"
          >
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
              <span class="sr-only">Ponto de encontro: </span>{{ proxima.viagem.pontoDeEncontro }}
            </span>
          </p>
          <p class="font-bold break-words">{{ papel }}</p>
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
  </section>
</template>
