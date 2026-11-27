<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'

import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'
import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import {
  cancelarVagaCativa,
  listarMinhasVagasCativas,
  type VagaCativa,
} from '@/features/viagens/api'
import { descreverVagas } from '@/features/viagens/formatacao'
import { formatarPartida } from '@/lib/utils/data'
import SeloUniversitarioBadge from '@/features/verificacao/componentes/SeloUniversitario.vue'

import { listarMinhasReservas, type Reserva } from '../api'
import { descreverSituacao } from '../situacao'

/**
 * As reservas da pessoa em viagens que ainda não partiram e vagas cativas ativas. As canceladas e as de quem foi removido
 * continuam na lista, com a situação escrita: é por aqui que ela fica sabendo o que mudou.
 */
const reservas = ref<Reserva[] | null>(null)
const vagasCativas = ref<VagaCativa[]>([])
const erro = ref('')
const cancelandoCativaId = ref<number | null>(null)

const NOMES_DIAS: Record<number, string> = {
  1: 'Segunda-feira',
  2: 'Terça-feira',
  3: 'Quarta-feira',
  4: 'Quinta-feira',
  5: 'Sexta-feira',
  6: 'Sábado',
  7: 'Domingo',
}

async function carregar() {
  try {
    const [res, cat] = await Promise.all([
      listarMinhasReservas(),
      listarMinhasVagasCativas().catch(() => [] as VagaCativa[]),
    ])
    reservas.value = res
    vagasCativas.value = Array.isArray(cat) ? cat.filter((c) => c && c.status === 'ATIVA') : []
  } catch {
    erro.value =
      'Não foi possível carregar suas reservas agora. Confira sua conexão e tente de novo.'
  }
}

async function cancelarCativa(id: number) {
  cancelandoCativaId.value = id
  try {
    await cancelarVagaCativa(id)
    await carregar()
  } catch {
    erro.value = 'Não foi possível cancelar sua vaga cativa agora.'
  } finally {
    cancelandoCativaId.value = null
  }
}

onMounted(carregar)
</script>

<template>
  <div class="min-h-dvh bg-neblina">
    <CabecalhoDaTela titulo="Minhas reservas" />

    <main
      class="mx-auto grid w-full max-w-md gap-4 px-4 pt-6 pb-[max(3rem,env(safe-area-inset-bottom))]"
    >
      <RouterLink to="/avaliacoes" class="botao-secundario w-full">
        Avaliações de caronas
      </RouterLink>

      <AvisoDoFormulario v-if="erro" :mensagem="erro" />

      <!-- Vagas Cativas Ativas -->
      <section v-if="vagasCativas.length > 0" class="grid gap-3">
        <h2 class="text-[1.125rem] font-extrabold text-tinta">Minhas vagas cativas ativas</h2>
        <div
          v-for="cativa in vagasCativas"
          :key="cativa.id"
          class="grid gap-2 rounded-cartao border border-ipe/50 bg-ipe/10 p-4"
        >
          <div class="flex items-center justify-between">
            <span
              class="rounded bg-ipe/20 px-2 py-0.5 text-xs font-bold uppercase tracking-wider text-ipe-escuro"
            >
              {{ cativa.frequencia === 'SEMANAL' ? 'Semanal' : 'Quinzenal' }}
            </span>
            <span class="text-xs text-placa-texto font-bold">Vaga Cativa Ativa</span>
          </div>
          <p class="font-extrabold text-[1rem]">
            {{ cativa.origem.nome }} → {{ cativa.destino.nome }}
          </p>
          <p class="text-[0.875rem] text-apoio font-medium">
            {{ NOMES_DIAS[cativa.diaDaSemana] ?? `Dia ${cativa.diaDaSemana}` }} às
            {{ cativa.horarioSaida.slice(0, 5) }} • {{ descreverVagas(cativa.vagas) }}
          </p>
          <p v-if="cativa.pontoDeEncontro" class="text-xs text-apoio">
            Encontro: {{ cativa.pontoDeEncontro }}
          </p>
          <p class="text-xs text-apoio">Suas reservas são geradas automaticamente a cada semana.</p>
          <button
            type="button"
            class="mt-1 text-left text-xs font-bold text-erro hover:underline"
            :disabled="cancelandoCativaId === cativa.id"
            @click="cancelarCativa(cativa.id)"
          >
            {{ cancelandoCativaId === cativa.id ? 'Cancelando…' : 'Cancelar vaga cativa' }}
          </button>
        </div>
      </section>

      <p v-if="reservas === null" class="text-center text-apoio" role="status">
        Carregando suas reservas…
      </p>

      <div
        v-else-if="reservas.length === 0 && vagasCativas.length === 0"
        class="grid gap-4 text-center"
      >
        <p class="text-apoio">Você não tem reservas para os próximos dias.</p>
        <RouterLink :to="{ name: 'buscar' }" class="botao-principal">Buscar carona</RouterLink>
      </div>

      <div v-else class="grid gap-3">
        <h2 v-if="vagasCativas.length > 0" class="text-[1.125rem] font-extrabold text-tinta">
          Próximas caronas
        </h2>
        <ul class="grid gap-3">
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
      </div>
    </main>
  </div>
</template>
