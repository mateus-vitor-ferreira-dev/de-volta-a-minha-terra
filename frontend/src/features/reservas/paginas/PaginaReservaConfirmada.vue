<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'

import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import CabecalhoDaTela from '@/features/viagens/componentes/CabecalhoDaTela.vue'
import { descreverVagas } from '@/features/viagens/formatacao'
import { ErroDaApi } from '@/lib/api'
import { formatarPartida } from '@/lib/utils/data'
import { formatarCentavos } from '@/lib/utils/moeda'

import { buscarReserva, type Reserva } from '../api'

/**
 * Confirmação logo depois de reservar (RF07, wireframe 06). O valor total já aparece aqui; a chave
 * Pix com "copiar" e o botão do WhatsApp do motorista entram com o RF08 (#14).
 */
const props = defineProps<{
  id: string
}>()

const reserva = ref<Reserva | null>(null)
const erro = ref('')

const descricaoDasVagas = computed(() =>
  reserva.value?.vagas === 1 ? '1 vaga reservada' : `${reserva.value?.vagas} vagas reservadas`,
)

onMounted(async () => {
  try {
    reserva.value = await buscarReserva(props.id)
  } catch (falha) {
    erro.value =
      falha instanceof ErroDaApi && falha.status === 404
        ? 'Não encontramos esta reserva.'
        : 'Não foi possível carregar a reserva agora. Confira sua conexão e tente de novo.'
  }
})
</script>

<template>
  <div class="min-h-dvh bg-neblina">
    <CabecalhoDaTela titulo="Reserva confirmada" :voltar-para="{ name: 'inicio' }" />

    <main
      class="mx-auto grid w-full max-w-md gap-6 px-4 pt-8 pb-[max(3rem,env(safe-area-inset-bottom))]"
    >
      <AvisoDoFormulario v-if="erro" :mensagem="erro" />

      <template v-else-if="reserva">
        <div class="grid justify-items-center gap-3 text-center">
          <span
            class="grid size-16 place-items-center rounded-full bg-placa text-white"
            aria-hidden="true"
          >
            <svg
              viewBox="0 0 24 24"
              class="size-8"
              fill="none"
              stroke="currentColor"
              stroke-width="3"
              stroke-linecap="round"
              stroke-linejoin="round"
            >
              <path d="M20 6 9 17l-5-5" />
            </svg>
          </span>
          <h2 class="text-[1.5rem] leading-tight font-extrabold">Sua vaga está garantida</h2>
          <p class="text-apoio">{{ descricaoDasVagas }} com {{ reserva.viagem.motorista.nome }}</p>
        </div>

        <!-- Sem as vagas do carro (o ResumoDaViagem é do motorista): aqui só importam as reservadas -->
        <section
          class="grid gap-1 rounded-cartao border border-linha bg-superficie p-5"
          aria-label="Viagem"
        >
          <p class="text-[1.1875rem] leading-snug font-extrabold text-balance">
            {{ reserva.viagem.origem.nome }}
            <span aria-hidden="true">→</span>
            <span class="sr-only">para</span>
            {{ reserva.viagem.destino.nome }}
          </p>
          <p class="font-semibold text-terra">{{ formatarPartida(reserva.viagem.partidaEm) }}</p>
        </section>

        <section class="grid gap-1 rounded-cartao border border-linha bg-superficie p-5">
          <p class="text-[0.9375rem] text-apoio">
            {{ reserva.valorTotalCentavos > 0 ? 'Valor a pagar ao motorista' : 'Valor' }}
          </p>
          <p class="text-[1.75rem] leading-tight font-extrabold">
            {{
              reserva.valorTotalCentavos > 0
                ? formatarCentavos(reserva.valorTotalCentavos)
                : 'Carona gratuita'
            }}
          </p>
          <p v-if="reserva.valorTotalCentavos > 0" class="text-[0.9375rem] text-apoio">
            {{ descreverVagas(reserva.vagas) }} ×
            {{ formatarCentavos(reserva.viagem.precoCentavos) }}
          </p>
        </section>

        <p
          class="rounded-placa border-2 border-ipe bg-ipe/15 px-4 py-3 text-[0.9375rem] font-semibold"
        >
          Combine o ponto de encontro e o pagamento direto com o motorista.
        </p>

        <RouterLink
          :to="{ name: 'inicio' }"
          class="inline-flex min-h-12 items-center justify-center rounded-placa border-2 border-placa-texto px-5 pt-3 pb-2.5 font-bold text-placa-texto transition-colors hover:bg-superficie"
        >
          Voltar para o início
        </RouterLink>
      </template>

      <p v-else class="text-center text-apoio" role="status">Carregando a reserva…</p>
    </main>
  </div>
</template>
