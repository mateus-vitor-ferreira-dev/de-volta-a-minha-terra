<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'

import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'

import {
  encerrarViagemRecorrente,
  listarMinhasViagens,
  listarMinhasViagensRecorrentes,
  type Viagem,
  type ViagemRecorrente,
} from '../api'
import { descreverOcupacao } from '../formatacao'
import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'
import ResumoDaViagem from '../componentes/ResumoDaViagem.vue'

/**
 * As próximas viagens que o usuário anunciou, com quantas vagas já foram reservadas em cada uma,
 * além do painel de viagens recorrentes ativas.
 */
const viagens = ref<Viagem[] | null>(null)
const recorrentes = ref<ViagemRecorrente[]>([])
const erro = ref('')
const encerrandoId = ref<number | null>(null)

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
    const [v, r] = await Promise.all([
      listarMinhasViagens(),
      listarMinhasViagensRecorrentes().catch(() => [] as ViagemRecorrente[]),
    ])
    viagens.value = v
    recorrentes.value = r.filter((item) => item.status === 'ATIVA')
  } catch {
    erro.value =
      'Não foi possível carregar suas viagens agora. Confira sua conexão e tente de novo.'
  }
}

async function encerrar(id: number) {
  encerrandoId.value = id
  try {
    await encerrarViagemRecorrente(id)
    await carregar()
  } catch {
    erro.value = 'Não foi possível encerrar a recorrência agora.'
  } finally {
    encerrandoId.value = null
  }
}

onMounted(carregar)
</script>

<template>
  <div class="min-h-dvh bg-neblina">
    <CabecalhoDaTela titulo="Minhas viagens">
      <template #acao>
        <RouterLink
          :to="{ name: 'anunciar-viagem' }"
          class="inline-flex min-h-11 items-center rounded-placa px-3 font-bold text-placa-texto hover:bg-neblina"
        >
          Anunciar
        </RouterLink>
      </template>
    </CabecalhoDaTela>

    <main
      class="mx-auto grid w-full max-w-md gap-4 px-4 pt-6 pb-[max(3rem,env(safe-area-inset-bottom))]"
    >
      <RouterLink to="/avaliacoes" class="botao-secundario w-full">
        Avaliações de caronas
      </RouterLink>

      <AvisoDoFormulario v-if="erro" :mensagem="erro" />

      <!-- Viagens Recorrentes Ativas -->
      <section v-if="recorrentes.length > 0" class="grid gap-3">
        <h2 class="text-[1.125rem] font-extrabold text-tinta">Viagens recorrentes ativas</h2>
        <div
          v-for="rec in recorrentes"
          :key="rec.id"
          class="grid gap-2 rounded-cartao border border-ipe/50 bg-ipe/10 p-4"
        >
          <div class="flex items-center justify-between">
            <span
              class="rounded bg-ipe/20 px-2 py-0.5 text-xs font-bold uppercase tracking-wider text-ipe-escuro"
            >
              {{ rec.frequencia === 'SEMANAL' ? 'Semanal' : 'Quinzenal' }}
            </span>
            <span class="text-xs text-apoio font-semibold">Regra de recorrência</span>
          </div>
          <p class="font-extrabold text-[1rem]">{{ rec.origem.nome }} → {{ rec.destino.nome }}</p>
          <p class="text-[0.875rem] text-apoio font-medium">
            {{ NOMES_DIAS[rec.diaDaSemana] ?? `Dia ${rec.diaDaSemana}` }} às
            {{ rec.horarioSaida.slice(0, 5) }} • {{ rec.vagasTotal }} vagas
            <template v-if="rec.dataInicio">
              • a partir de {{ rec.dataInicio.split('-').reverse().slice(0, 2).join('/') }}
            </template>
          </p>
          <p v-if="rec.pontoDeEncontro" class="text-xs text-apoio">
            Encontro: {{ rec.pontoDeEncontro }}
          </p>
          <button
            type="button"
            class="mt-2 text-left text-xs font-bold text-erro hover:underline"
            :disabled="encerrandoId === rec.id"
            @click="encerrar(rec.id)"
          >
            {{
              encerrandoId === rec.id
                ? 'Encerrando…'
                : 'Encerrar recorrência (não gera novas viagens)'
            }}
          </button>
        </div>
      </section>

      <p v-if="viagens === null" class="text-center text-apoio" role="status">
        Carregando suas viagens…
      </p>

      <div
        v-else-if="viagens.length === 0 && recorrentes.length === 0"
        class="grid gap-4 text-center"
      >
        <p class="text-apoio">Você não tem viagens anunciadas para os próximos dias.</p>
        <RouterLink :to="{ name: 'anunciar-viagem' }" class="botao-principal">
          Anunciar viagem
        </RouterLink>
      </div>

      <div v-else class="grid gap-3">
        <h2 v-if="recorrentes.length > 0" class="text-[1.125rem] font-extrabold text-tinta">
          Próximas saídas
        </h2>
        <ul class="grid gap-3">
          <li v-for="viagem in viagens" :key="viagem.id">
            <RouterLink
              :to="{ name: 'viagem', params: { id: viagem.id } }"
              class="flex items-center gap-3 rounded-cartao border border-linha bg-superficie p-4 transition-colors hover:border-placa-texto"
            >
              <div class="grid min-w-0 flex-1 gap-2.5">
                <ResumoDaViagem :viagem="viagem" />
                <div class="flex items-center gap-2">
                  <p
                    class="justify-self-start rounded-full px-2.5 py-0.5 text-[0.9375rem] font-bold"
                    :class="
                      viagem.vagasLivres < viagem.vagasTotal
                        ? 'bg-placa-texto/12 text-placa-texto'
                        : 'bg-linha/60 text-apoio'
                    "
                  >
                    {{ descreverOcupacao(viagem) }}
                  </p>
                  <span
                    v-if="viagem.viagemRecorrenteId"
                    class="rounded bg-ipe/20 px-2 py-0.5 text-[0.75rem] font-bold text-ipe-escuro"
                  >
                    Recorrente
                  </span>
                </div>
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
