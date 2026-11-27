<script setup lang="ts">
import { computed, onMounted, ref, useTemplateRef } from 'vue'
import { RouterLink } from 'vue-router'

import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import { useSessao } from '@/features/autenticacao/composables/useSessao'
import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'
import ConfirmarAcao from '@/components/ui/ConfirmarAcao.vue'
import PlacaDaRota from '@/components/ui/PlacaDaRota.vue'
import PontoDeEncontro from '@/features/viagens/componentes/PontoDeEncontro.vue'
import { descreverVagas } from '@/features/viagens/formatacao'
import { ErroDaApi } from '@/lib/api'
import { formatarPartida } from '@/lib/utils/data'
import { formatarCentavos } from '@/lib/utils/moeda'

import { buscarReserva, cancelarReserva, type Reserva } from '../api'
import ChamarNoWhatsApp from '../componentes/ChamarNoWhatsApp.vue'
import ChavePix from '../componentes/ChavePix.vue'
import { mensagemParaOMotorista, mensagemParaOPassageiro } from '../mensagens'
import { descreverSituacao, podeCancelar } from '../situacao'
import SeloUniversitarioBadge from '@/features/verificacao/componentes/SeloUniversitario.vue'

/**
 * A reserva (wireframe 06). Para o passageiro: valor total, chave Pix com "copiar" e o
 * WhatsApp do motorista. Para o motorista, que também abre esta tela: o WhatsApp do passageiro.
 * Os contatos só vêm enquanto a reserva está confirmada.
 */
const props = defineProps<{
  id: string
}>()

const sessao = useSessao()

const reserva = ref<Reserva | null>(null)
const erro = ref('')

const ehMotorista = computed(() => sessao.usuario?.id === reserva.value?.viagem.motorista.id)
const confirmada = computed(() => reserva.value?.status === 'CONFIRMADA')

const descricaoDasVagas = computed(() =>
  reserva.value?.vagas === 1 ? '1 vaga reservada' : `${reserva.value?.vagas} vagas reservadas`,
)
const descricaoDoVeiculo = computed(() => {
  const v = reserva.value?.viagem
  if (!v) return ''
  return [v.veiculoModelo, v.veiculoCor, v.veiculoPlaca].filter(Boolean).join(' · ')
})

const confirmacao = useTemplateRef<InstanceType<typeof ConfirmarAcao>>('confirmacao')
const cancelando = ref(false)
const erroAoCancelar = ref('')

async function cancelar() {
  if (!reserva.value) return
  cancelando.value = true
  erroAoCancelar.value = ''
  try {
    reserva.value = await cancelarReserva(reserva.value.id)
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
    <CabecalhoDaTela
      :titulo="confirmada || !reserva ? 'Reserva confirmada' : 'Reserva'"
      :voltar-para="{ name: 'inicio' }"
    />

    <main
      class="mx-auto grid w-full max-w-md gap-6 px-4 pt-8 pb-[max(3rem,env(safe-area-inset-bottom))]"
    >
      <AvisoDoFormulario v-if="erro" :mensagem="erro" />

      <template v-else-if="reserva">
        <div class="grid justify-items-center gap-3 text-center">
          <span
            v-if="confirmada"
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
          <h2 class="text-[1.5rem] leading-tight font-extrabold text-balance">
            <template v-if="!confirmada">{{ descreverSituacao(reserva) }}</template>
            <template v-else-if="ehMotorista">Reserva de {{ reserva.passageiro.nome }}</template>
            <template v-else>Sua vaga está garantida</template>
          </h2>
          <p class="text-apoio">
            {{ descricaoDasVagas }}
            <template v-if="!ehMotorista">com {{ reserva.viagem.motorista.nome }}</template>
          </p>
          <SeloUniversitarioBadge
            v-if="ehMotorista"
            class="mx-auto"
            :selo="reserva.passageiro.verificacaoUniversitaria"
          />
          <SeloUniversitarioBadge
            v-else
            class="mx-auto"
            :selo="reserva.viagem.motorista.verificacaoUniversitaria"
          />
        </div>

        <!-- Sem as vagas do carro (o ResumoDaViagem é do motorista): aqui só importam as reservadas -->
        <section aria-label="Viagem">
          <PlacaDaRota
            tamanho="compacta"
            :origem="reserva.viagem.origem.nome"
            :destino="reserva.viagem.destino.nome"
            :partida="formatarPartida(reserva.viagem.partidaEm)"
          />
        </section>

        <PontoDeEncontro
          :ponto="reserva.viagem.pontoDeEncontro"
          :fixo="reserva.viagem.pontoDeEncontroFixo"
        />

        <section
          v-if="confirmada && descricaoDoVeiculo"
          class="grid gap-0.5 rounded-cartao border border-linha bg-superficie px-4 py-3"
          aria-label="Veículo"
        >
          <p class="text-[0.875rem] text-apoio">Veículo</p>
          <p class="font-bold break-words">{{ descricaoDoVeiculo }}</p>
        </section>

        <!-- Quem cancelou ou saiu da viagem não deve nada: o valor só aparece com a reserva confirmada -->
        <section
          v-if="confirmada"
          class="grid gap-1 rounded-cartao border border-linha bg-superficie p-5"
        >
          <p class="text-[0.9375rem] text-apoio">
            <template v-if="reserva.valorTotalCentavos === 0">Valor</template>
            <template v-else-if="ehMotorista">Valor a receber</template>
            <template v-else>Valor a pagar ao motorista</template>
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

        <template v-if="reserva.contatoDoMotorista && !ehMotorista">
          <ChavePix
            v-if="reserva.contatoDoMotorista.chavePix"
            :chave="reserva.contatoDoMotorista.chavePix"
          />

          <p
            class="rounded-placa border-2 border-ipe bg-ipe/15 px-4 py-3 text-[0.9375rem] font-semibold"
          >
            {{
              reserva.viagem.pontoDeEncontro
                ? 'Confirme o horário e combine o pagamento direto com o motorista.'
                : 'Combine o ponto de encontro e o pagamento direto com o motorista.'
            }}
          </p>

          <ChamarNoWhatsApp
            v-if="reserva.contatoDoMotorista.whatsapp"
            :numero="reserva.contatoDoMotorista.whatsapp"
            :mensagem="
              mensagemParaOMotorista(reserva.viagem.motorista.nome, reserva.vagas, reserva.viagem)
            "
            principal
          />
          <p v-else class="text-center text-apoio">
            O motorista tirou o WhatsApp do perfil. Procure por ele no grupo da carona.
          </p>
        </template>

        <ChamarNoWhatsApp
          v-else-if="ehMotorista && reserva.passageiro.whatsapp"
          :numero="reserva.passageiro.whatsapp"
          :mensagem="mensagemParaOPassageiro(reserva.passageiro.nome, reserva.viagem)"
          principal
        />

        <RouterLink
          :to="{ name: confirmada || ehMotorista ? 'inicio' : 'minhas-reservas' }"
          class="botao-secundario"
        >
          {{ confirmada || ehMotorista ? 'Voltar para o início' : 'Ver minhas reservas' }}
        </RouterLink>

        <!-- Separado das ações do dia a dia, para ninguém cancelar por engano -->
        <template v-if="!ehMotorista && podeCancelar(reserva)">
          <AvisoDoFormulario v-if="erroAoCancelar" :mensagem="erroAoCancelar" />
          <button type="button" class="botao-perigo-contorno mt-4" @click="confirmacao?.abrir()">
            Cancelar reserva
          </button>
          <ConfirmarAcao
            ref="confirmacao"
            titulo="Cancelar esta reserva?"
            :texto="`${reserva.vagas === 1 ? 'A vaga volta' : 'As vagas voltam'} para a viagem e outra pessoa pode reservar. Avise o motorista pelo WhatsApp.`"
            rotulo-confirmar="Cancelar reserva"
            :executando="cancelando"
            @confirmar="cancelar"
          />
        </template>
      </template>

      <p v-else class="text-center text-apoio" role="status">Carregando a reserva…</p>
    </main>
  </div>
</template>
