<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'

import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import { ErroDaApi } from '@/lib/api'
import { formatarPartida } from '@/lib/utils/data'

import { buscarViagem, type Viagem } from '../api'
import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'
import PlacaDaRota from '@/components/ui/PlacaDaRota.vue'
import CompartilharNoWhatsApp from '../componentes/CompartilharNoWhatsApp.vue'
import PontoDeEncontro from '../componentes/PontoDeEncontro.vue'
import { descreverVagasEValor } from '../formatacao'

/** Confirmação logo depois de publicar (wireframe 02). */
const props = defineProps<{
  id: string
}>()

const viagem = ref<Viagem | null>(null)
const erro = ref('')

onMounted(async () => {
  try {
    viagem.value = await buscarViagem(props.id)
  } catch (falha) {
    erro.value =
      falha instanceof ErroDaApi && falha.status === 404
        ? 'Não encontramos esta viagem.'
        : 'Não foi possível carregar a viagem agora. Confira sua conexão e tente de novo.'
  }
})
</script>

<template>
  <div class="min-h-dvh bg-neblina">
    <CabecalhoDaTela titulo="Viagem publicada" :voltar-para="{ name: 'minhas-viagens' }" />

    <main
      class="mx-auto grid w-full max-w-md gap-6 px-4 pt-8 pb-[max(3rem,env(safe-area-inset-bottom))]"
    >
      <AvisoDoFormulario v-if="erro" :mensagem="erro" />

      <template v-else-if="viagem">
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
          <h2 class="text-[1.5rem] leading-tight font-extrabold">Sua viagem está no ar</h2>
        </div>

        <section class="grid gap-2" aria-label="Resumo da viagem">
          <PlacaDaRota
            tamanho="compacta"
            :origem="viagem.origem.nome"
            :destino="viagem.destino.nome"
            :partida="formatarPartida(viagem.partidaEm)"
          />
          <p class="px-1 font-semibold text-apoio">{{ descreverVagasEValor(viagem) }}</p>
        </section>

        <PontoDeEncontro :ponto="viagem.pontoDeEncontro" />

        <!-- RF18: o grupo de WhatsApp é o canal nº 1, então o link vai para lá (wireframe 02) -->
        <CompartilharNoWhatsApp :viagem="viagem" principal mostrar-previa />

        <RouterLink :to="{ name: 'minhas-viagens' }" class="botao-secundario">
          Ver minhas viagens
        </RouterLink>
      </template>

      <p v-else class="text-center text-apoio" role="status">Carregando a viagem…</p>
    </main>
  </div>
</template>
