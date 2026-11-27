<script setup lang="ts">
import { computed, onMounted, ref, useTemplateRef } from 'vue'
import { RouterLink, useRoute } from 'vue-router'

import AvatarDaPessoa from '@/components/ui/AvatarDaPessoa.vue'
import ConfirmarAcao from '@/components/ui/ConfirmarAcao.vue'
import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import { useSessao } from '@/features/autenticacao/composables/useSessao'
import { buscarMinhaReserva, type Reserva } from '@/features/reservas/api'
import FormularioDeReserva from '@/features/reservas/componentes/FormularioDeReserva.vue'
import PassageirosDaViagem from '@/features/reservas/componentes/PassageirosDaViagem.vue'
import { ErroDaApi } from '@/lib/api'
import { formatarCidade } from '@/lib/cidades'
import { formatarPartida } from '@/lib/utils/data'
import { formatarCentavos } from '@/lib/utils/moeda'

import { buscarViagem, cancelarViagem, fixarVagaCativa, type Viagem } from '../api'
import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'
import PlacaDaRota from '@/components/ui/PlacaDaRota.vue'
import CompartilharNoWhatsApp from '../componentes/CompartilharNoWhatsApp.vue'
import PontoDeEncontro from '../componentes/PontoDeEncontro.vue'
import { verificarDisponibilidade, type Disponibilidade } from '../disponibilidade'
import { descreverVagas } from '../formatacao'
import SeloUniversitarioBadge from '@/features/verificacao/componentes/SeloUniversitario.vue'

/**
 * Detalhes da viagem (wireframe 05), a reserva e, para o motorista, os passageiros. Pública: é o
 * que abre o link mandado no grupo,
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

const fixandoCativa = ref(false)
const erroCativa = ref('')
const sucessoCativa = ref(false)

const AVISOS: Record<Exclude<Disponibilidade, 'disponivel'>, string> = {
  lotada: 'Esta viagem está lotada.',
  cancelada: 'Esta viagem foi cancelada pelo motorista.',
  encerrada: 'Esta viagem já partiu.',
}

const ehMotorista = computed(() => sessao.usuario?.id === viagem.value?.motorista.id)
const disponibilidade = computed(() => viagem.value && verificarDisponibilidade(viagem.value))
const rotuloConfirmacao = computed(() =>
  viagem.value?.tipoConfirmacao === 'APROVACAO'
    ? 'Sujeito à aprovação do motorista'
    : 'Reserva imediata',
)
const descricaoConfirmacao = computed(() =>
  viagem.value?.tipoConfirmacao === 'APROVACAO'
    ? 'O motorista analisa seu pedido antes de confirmar a vaga.'
    : 'Sua vaga fica garantida na hora, sem aguardar aprovação manual.',
)
const rotuloRespostaMotorista = computed(() =>
  viagem.value?.motorista.tempoMedioRespostaMinutos != null
    ? `Costuma responder em até ${viagem.value.motorista.tempoMedioRespostaMinutos} min`
    : 'Novo motorista',
)
const descricaoVeiculo = computed(() => {
  const v = viagem.value
  if (!v) return ''
  return [v.veiculoModelo, v.veiculoCor].filter(Boolean).join(' · ')
})

/** Por que não dá mais para reservar; vazio quando dá. */
const avisoDeIndisponivel = computed(() => {
  if (!disponibilidade.value || disponibilidade.value === 'disponivel') return ''
  if (disponibilidade.value === 'cancelada' && ehMotorista.value)
    return 'Você cancelou esta viagem.'
  return AVISOS[disponibilidade.value]
})
/** Cancelada ou já de saída: não há mais o que mudar nela */
const viagemEncerrada = computed(
  () => disponibilidade.value === 'cancelada' || disponibilidade.value === 'encerrada',
)

const confirmacao = useTemplateRef<InstanceType<typeof ConfirmarAcao>>('confirmacao')
const cancelando = ref(false)
const erroAoCancelar = ref('')

async function cancelar() {
  if (!viagem.value) return
  cancelando.value = true
  erroAoCancelar.value = ''
  try {
    viagem.value = await cancelarViagem(viagem.value.id)
  } catch (falha) {
    erroAoCancelar.value =
      falha instanceof ErroDaApi
        ? falha.message
        : 'Não foi possível cancelar agora. Confira sua conexão e tente de novo.'
  } finally {
    cancelando.value = false
    confirmacao.value?.fechar()
  }
}

async function fixarCativa() {
  if (!viagem.value?.viagemRecorrenteId) return
  fixandoCativa.value = true
  erroCativa.value = ''
  try {
    await fixarVagaCativa(viagem.value.viagemRecorrenteId, 1)
    sucessoCativa.value = true
    await recarregar()
  } catch (falha) {
    erroCativa.value =
      falha instanceof ErroDaApi
        ? falha.message
        : 'Não foi possível fixar sua vaga cativa agora. Tente novamente mais tarde.'
  } finally {
    fixandoCativa.value = false
  }
}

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
        <RouterLink :to="{ name: 'inicio' }" class="botao-secundario">
          Ir para o início
        </RouterLink>
      </div>

      <AvisoDoFormulario
        v-else-if="erro === 'falha'"
        mensagem="Não foi possível carregar a viagem agora. Confira sua conexão e tente de novo."
      />

      <template v-else-if="viagem">
        <section aria-labelledby="rota-da-viagem">
          <PlacaDaRota
            tag="h2"
            id-do-nome="rota-da-viagem"
            :origem="viagem.origem.nome"
            :destino="viagem.destino.nome"
            :partida="formatarPartida(viagem.partidaEm)"
          />
        </section>

        <PontoDeEncontro
          :ponto="viagem.pontoDeEncontro"
          :fixo="viagem.pontoDeEncontroFixo"
        />

        <section
          class="flex items-center gap-4 rounded-cartao border border-linha bg-superficie p-4"
          aria-label="Motorista"
        >
          <AvatarDaPessoa
            :nome="viagem.motorista.nome"
            :foto-url="viagem.motorista.fotoUrl"
            class="size-16"
          />
          <div class="grid min-w-0 gap-1">
            <p class="text-[0.9375rem] text-apoio">Motorista</p>
            <p class="text-[1.125rem] leading-snug font-extrabold break-words">
              {{ viagem.motorista.nome }}
            </p>
            <SeloUniversitarioBadge
              :selo="viagem.motorista.verificacaoUniversitaria"
              mostrar-nao-verificado
            />
            <p v-if="viagem.motorista.curso" class="break-words text-apoio">
              {{ viagem.motorista.curso }}
            </p>
            <p v-if="viagem.motorista.cidadeNatal" class="break-words text-apoio">
              De: {{ formatarCidade(viagem.motorista.cidadeNatal) }}
            </p>
          </div>
        </section>

        <section
          v-if="descricaoVeiculo"
          class="grid gap-0.5 rounded-cartao border border-linha bg-superficie px-4 py-3"
          aria-label="Veículo"
        >
          <p class="text-[0.875rem] text-apoio">Veículo</p>
          <p class="font-bold break-words">
            {{ descricaoVeiculo }}
            <span v-if="ehMotorista && viagem.veiculoPlaca" class="text-apoio">
              ({{ viagem.veiculoPlaca }})
            </span>
          </p>
        </section>

        <section
          class="grid gap-1 rounded-cartao border border-linha bg-superficie px-4 py-3"
          aria-label="Tipo de confirmação"
        >
          <div class="flex flex-wrap items-center gap-2">
            <span
              class="inline-flex items-center rounded-full border border-placa-texto/30 bg-placa/10 px-2.5 py-0.5 text-[0.8125rem] font-bold text-placa-texto"
            >
              {{ rotuloConfirmacao }}
            </span>
            <span class="text-[0.875rem] font-semibold text-apoio">
              {{ rotuloRespostaMotorista }}
            </span>
          </div>
          <p class="text-[0.875rem] text-apoio">{{ descricaoConfirmacao }}</p>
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
          v-if="viagem.viagemRecorrenteId && !ehMotorista && sessao.usuario"
          class="grid gap-2.5 rounded-placa border-2 border-ipe/50 bg-ipe/10 p-4"
        >
          <span
            class="w-fit rounded bg-ipe/20 px-2 py-0.5 text-xs font-bold uppercase tracking-wider text-ipe-escuro"
          >
            Viagem Recorrente
          </span>
          <p class="text-[0.9375rem] text-tinta">
            Esta carona se repete periodicamente. Fixe uma <strong>vaga cativa</strong> para
            garantir seu lugar automático nas próximas semanas sem precisar reservar uma a uma.
          </p>
          <p v-if="sucessoCativa" class="font-bold text-placa-texto">
            ✓ Vaga cativa ativada! Sua vaga está garantida em todas as ocorrências.
          </p>
          <div v-else class="grid gap-2">
            <AvisoDoFormulario v-if="erroCativa" :mensagem="erroCativa" />
            <button
              type="button"
              class="botao-secundario w-full font-bold"
              :disabled="fixandoCativa"
              @click="fixarCativa"
            >
              {{ fixandoCativa ? 'Fixando vaga cativa…' : 'Fixar vaga cativa nesta rota' }}
            </button>
          </div>
        </div>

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
            class="link-de-texto"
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

            <!-- Grudado no rodapé: quem chega pelo link do grupo vê o botão sem rolar a tela -->
            <div v-else-if="!sessao.usuario" class="barra-de-acao">
              <RouterLink
                :to="{ name: 'entrar', query: { voltarPara: route.fullPath } }"
                class="botao-principal w-full"
              >
                Reservar vaga
              </RouterLink>
            </div>

            <FormularioDeReserva v-else :viagem="viagem" @viagem-mudou="recarregar" />
          </template>

          <CompartilharNoWhatsApp :viagem="viagem" />
        </template>

        <!-- O motorista vê quem vai, mesmo com a viagem lotada ou já de saída -->
        <template v-if="sessaoVerificada && ehMotorista">
          <PassageirosDaViagem
            :key="viagem.status"
            :viagem="viagem"
            :somente-leitura="viagemEncerrada"
            @passageiro-removido="carregarViagem"
          />

          <!-- No fim da tela e só com a borda: cancelar a viagem não se desfaz -->
          <template v-if="!viagemEncerrada">
            <AvisoDoFormulario v-if="erroAoCancelar" :mensagem="erroAoCancelar" />
            <button type="button" class="botao-perigo-contorno mt-4" @click="confirmacao?.abrir()">
              Cancelar viagem
            </button>
            <ConfirmarAcao
              ref="confirmacao"
              titulo="Cancelar esta viagem?"
              texto="Ela sai da busca e todas as reservas dela são canceladas. Avise os passageiros pelo WhatsApp antes."
              rotulo-confirmar="Cancelar viagem"
              :executando="cancelando"
              @confirmar="cancelar"
            />
          </template>
        </template>
      </template>

      <p v-else class="text-center text-apoio" role="status">Carregando a viagem…</p>
    </main>
  </div>
</template>
