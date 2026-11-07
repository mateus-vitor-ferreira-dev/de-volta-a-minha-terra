<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'

import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'
import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import { descreverVagas } from '@/features/viagens/formatacao'
import { formatarPartida } from '@/lib/utils/data'
import SeloUniversitarioBadge from '@/features/verificacao/componentes/SeloUniversitario.vue'

import { listarMinhasReservas, type Reserva } from '../api'
import { descreverSituacao } from '../situacao'

/**
 * As reservas da pessoa em viagens que ainda não partiram. As canceladas e as de quem foi removido
 * continuam na lista, com a situação escrita: é por aqui que ela fica sabendo o que mudou.
 */
const reservas = ref<Reserva[] | null>(null)
const erro = ref('')

onMounted(async () => {
  try {
    reservas.value = await listarMinhasReservas()
  } catch {
    erro.value =
      'Não foi possível carregar suas reservas agora. Confira sua conexão e tente de novo.'
  }
})
</script>

<template>
  <div class="min-h-dvh bg-neblina">
    <CabecalhoDaTela titulo="Minhas reservas" />

    <main
      class="mx-auto grid w-full max-w-md gap-4 px-4 pt-6 pb-[max(3rem,env(safe-area-inset-bottom))]"
    >
      <AvisoDoFormulario v-if="erro" :mensagem="erro" />

      <p v-else-if="reservas === null" class="text-center text-apoio" role="status">
        Carregando suas reservas…
      </p>

      <div v-else-if="reservas.length === 0" class="grid gap-4 text-center">
        <p class="text-apoio">Você não tem reservas para os próximos dias.</p>
        <RouterLink :to="{ name: 'buscar' }" class="botao-principal">Buscar carona</RouterLink>
      </div>

      <ul v-else class="grid gap-3">
        <li v-for="reserva in reservas" :key="reserva.id">
          <RouterLink
            :to="{ name: 'reserva', params: { id: reserva.id } }"
            class="flex items-center gap-3 rounded-cartao border border-linha bg-superficie p-4 transition-colors hover:border-placa-texto"
            :class="{ 'opacity-75': reserva.status !== 'CONFIRMADA' }"
          >
            <div class="grid min-w-0 flex-1 gap-1">
              <p class="text-[1.1875rem] leading-snug font-extrabold text-balance">
                {{ reserva.viagem.origem.nome }}
                <span aria-hidden="true">→</span>
                <span class="sr-only">para</span>
                {{ reserva.viagem.destino.nome }}
              </p>
              <p class="font-semibold text-terra">
                {{ formatarPartida(reserva.viagem.partidaEm) }}
              </p>
              <p class="text-apoio">
                {{ descreverVagas(reserva.vagas) }} com {{ reserva.viagem.motorista.nome }}
              </p>
              <SeloUniversitarioBadge :selo="reserva.viagem.motorista.verificacaoUniversitaria" />
              <p
                class="font-bold"
                :class="reserva.status === 'CONFIRMADA' ? 'text-placa-texto' : 'text-erro'"
              >
                {{ descreverSituacao(reserva) }}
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
          </RouterLink>
        </li>
      </ul>
    </main>
  </div>
</template>
