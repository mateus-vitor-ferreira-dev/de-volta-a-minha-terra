<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterLink, useRoute } from 'vue-router'

import AvatarDaPessoa from '@/components/ui/AvatarDaPessoa.vue'
import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import { useSessao } from '@/features/autenticacao/composables/useSessao'
import { buscarMinhaReserva, type Reserva } from '@/features/reservas/api'
import FormularioDeReserva from '@/features/reservas/componentes/FormularioDeReserva.vue'
import PassageirosDaViagem from '@/features/reservas/componentes/PassageirosDaViagem.vue'
import { ErroDaApi } from '@/lib/api'
import { formatarCidade } from '@/lib/cidades'
import { formatarPartida } from '@/lib/utils/data'
import { formatarCentavos } from '@/lib/utils/moeda'

import { buscarViagem, type Viagem } from '../api'
import CabecalhoDaTela from '../componentes/CabecalhoDaTela.vue'
import CompartilharNoWhatsApp from '../componentes/CompartilharNoWhatsApp.vue'
import { verificarDisponibilidade, type Disponibilidade } from '../disponibilidade'
import { descreverVagas } from '../formatacao'

/**
 * Detalhes da viagem (RF06, wireframe 05), a reserva (RF07) e, para o motorista, os passageiros
 * (RF08). Pública: é o que abre o link mandado no grupo (RF18),
 * e quem chega por ele ainda pode não ter conta. Nunca mostra WhatsApp nem Pix (RN07).
 */
const props = defineProps<{
  id: string
}>()

const route = useRoute()
const sessao = useSessao()

const viagem = ref<Viagem | null>(null)
/** Reserva de quem está logado nesta viagem: em vez de reservar de novo, mostra a que já tem */
const minhaReserva = ref<Reserva | null>(null)
const erro = ref<'nao-encontrada' | 'falha' | null>(null)
const sessaoVerificada = ref(false)

const AVISOS: Record<Exclude<Disponibilidade, 'disponivel'>, string> = {
  lotada: 'Esta viagem está lotada.',
  cancelada: 'Esta viagem foi cancelada pelo motorista.',
  encerrada: 'Esta viagem já partiu.',
}

/** Por que não dá mais para reservar; vazio quando dá. */
const avisoDeIndisponivel = computed(() => {
  if (!viagem.value) return ''
  const disponibilidade = verificarDisponibilidade(viagem.value)
  return disponibilidade === 'disponivel' ? '' : AVISOS[disponibilidade]
})
const ehMotorista = computed(() => sessao.usuario?.id === viagem.value?.motorista.id)

/** Quem chegou por outra tela do app volta para ela; quem chegou pelo link, para o início. */
const voltarPara = computed(() => {
  const anterior: unknown = window.history.state?.back
  return typeof anterior === 'string' ? anterior : { name: 'inicio' }
})

async function verificarSessao() {
  try {
    if (!sessao.usuario) await sessao.carregar()
  } catch {
    // Sem conexão: segue como visitante; ao reservar, a tela de Entrar mostra o erro
  } finally {
    sessaoVerificada.value = true
  }
}

async function carregarViagem() {
  try {
    viagem.value = await buscarViagem(props.id)
  } catch (falha) {
    erro.value = falha instanceof ErroDaApi && falha.status === 404 ? 'nao-encontrada' : 'falha'
  }
}

async function carregarMinhaReserva() {
  if (!viagem.value || !sessao.usuario || ehMotorista.value) return
  try {
    minhaReserva.value = (await buscarMinhaReserva(viagem.value.id)) ?? null
  } catch {
    // Sem a reserva, a tela oferece reservar; se ela existir, a API responde RESERVA_EXISTENTE
  }
}

async function recarregar() {
  await carregarViagem()
  await carregarMinhaReserva()
}

onMounted(async () => {
  await Promise.all([carregarViagem(), verificarSessao()])
  await carregarMinhaReserva()
})
</script>

<template>
  <div class="min-h-dvh bg-neblina">
    <CabecalhoDaTela titulo="Detalhes" :voltar-para="voltarPara" />

    <main
      class="mx-auto grid w-full max-w-md gap-5 px-4 pt-6 pb-[max(3rem,env(safe-area-inset-bottom))]"
    >
      <div v-if="erro === 'nao-encontrada'" class="grid gap-4 text-center">
        <h2 class="text-[1.375rem] leading-tight font-extrabold">Viagem não encontrada</h2>
        <p class="text-apoio">
          O link pode estar incompleto ou a viagem foi removida. Peça um link novo a quem mandou.
        </p>
        <RouterLink
          :to="{ name: 'inicio' }"
          class="inline-flex min-h-12 items-center justify-center rounded-placa border-2 border-placa-texto px-5 pt-3 pb-2.5 font-bold text-placa-texto hover:bg-superficie"
        >
          Ir para o início
        </RouterLink>
      </div>

      <AvisoDoFormulario
        v-else-if="erro === 'falha'"
        mensagem="Não foi possível carregar a viagem agora. Confira sua conexão e tente de novo."
      />

      <template v-else-if="viagem">
        <section class="grid gap-1" aria-labelledby="rota-da-viagem">
          <h2
            id="rota-da-viagem"
            class="text-[1.5rem] leading-tight font-extrabold text-balance break-words"
          >
            {{ viagem.origem.nome }}
            <span aria-hidden="true">→</span>
            <span class="sr-only">para</span>
            {{ viagem.destino.nome }}
          </h2>
          <p class="font-semibold text-terra">{{ formatarPartida(viagem.partidaEm) }}</p>
        </section>

        <section
          class="flex items-center gap-4 rounded-cartao border border-linha bg-superficie p-4"
          aria-label="Motorista"
        >
          <AvatarDaPessoa
            :nome="viagem.motorista.nome"
            :foto-url="viagem.motorista.fotoUrl"
            class="size-16"
          />
          <div class="grid min-w-0 gap-0.5">
            <p class="text-[0.8125rem] font-bold tracking-wide text-apoio uppercase">Motorista</p>
            <p class="text-[1.125rem] leading-snug font-extrabold break-words">
              {{ viagem.motorista.nome }}
            </p>
            <p v-if="viagem.motorista.curso" class="break-words text-apoio">
              {{ viagem.motorista.curso }}
            </p>
            <p v-if="viagem.motorista.cidadeNatal" class="break-words text-apoio">
              De: {{ formatarCidade(viagem.motorista.cidadeNatal) }}
            </p>
          </div>
        </section>

        <dl class="grid grid-cols-2 gap-3">
          <div class="grid gap-0.5 rounded-cartao border border-linha bg-superficie p-4">
            <dt class="text-[0.9375rem] text-apoio">Vagas livres</dt>
            <dd class="text-[1.25rem] font-extrabold">
              {{ viagem.vagasLivres }} de {{ viagem.vagasTotal }}
            </dd>
          </div>
          <div class="grid gap-0.5 rounded-cartao border border-linha bg-superficie p-4">
            <dt class="text-[0.9375rem] text-apoio">Por pessoa</dt>
            <dd class="text-[1.25rem] font-extrabold">
              {{
                viagem.precoCentavos > 0
                  ? formatarCentavos(viagem.precoCentavos)
                  : 'Carona gratuita'
              }}
            </dd>
          </div>
        </dl>

        <div
          v-if="minhaReserva"
          class="grid gap-2 rounded-placa border-2 border-placa/40 bg-placa/8 px-4 py-3"
          role="status"
        >
          <p class="font-bold text-placa-texto">
            Você reservou {{ descreverVagas(minhaReserva.vagas) }} nesta viagem.
          </p>
          <RouterLink
            :to="{ name: 'reserva', params: { id: minhaReserva.id } }"
            class="inline-flex min-h-11 items-center font-bold text-placa-texto underline decoration-2 underline-offset-4 hover:decoration-ipe"
          >
            Ver minha reserva
          </RouterLink>
        </div>

        <p
          v-else-if="avisoDeIndisponivel"
          class="rounded-placa border-2 border-terra/40 bg-terra/8 px-4 py-3 font-bold text-terra"
          role="status"
        >
          {{ avisoDeIndisponivel }}
        </p>

        <template v-else>
          <p class="flex items-start gap-2 text-[0.9375rem] text-apoio">
            <svg
              viewBox="0 0 24 24"
              class="mt-0.5 size-5 shrink-0"
              fill="none"
              stroke="currentColor"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
              aria-hidden="true"
            >
              <rect x="5" y="11" width="14" height="10" rx="2" />
              <path d="M8 11V7a4 4 0 0 1 8 0v4" />
            </svg>
            WhatsApp e Pix do motorista aparecem depois da reserva.
          </p>

          <template v-if="sessaoVerificada">
            <p v-if="ehMotorista" class="text-center font-semibold text-apoio">
              Esta viagem é sua. Mande o link no grupo para encher o carro.
            </p>

            <RouterLink
              v-else-if="!sessao.usuario"
              :to="{ name: 'entrar', query: { voltarPara: route.fullPath } }"
              class="inline-flex min-h-12 items-center justify-center rounded-placa bg-placa px-5 pt-3 pb-2.5 text-[1.0625rem] font-bold text-white hover:bg-placa-escura"
            >
              Reservar vaga
            </RouterLink>

            <FormularioDeReserva v-else :viagem="viagem" @viagem-mudou="recarregar" />
          </template>

          <CompartilharNoWhatsApp :viagem="viagem" />
        </template>

        <!-- RF08: o motorista vê quem vai, mesmo com a viagem lotada ou já de saída -->
        <PassageirosDaViagem v-if="sessaoVerificada && ehMotorista" :viagem="viagem" />
      </template>

      <p v-else class="text-center text-apoio" role="status">Carregando a viagem…</p>
    </main>
  </div>
</template>
