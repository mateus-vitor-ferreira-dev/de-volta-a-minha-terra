<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { RouterLink } from 'vue-router'

import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'

import { listarMinhasViagens, type Viagem } from '../api'
import { descreverOcupacao } from '../formatacao'
import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'
import ResumoDaViagem from '../componentes/ResumoDaViagem.vue'

/**
 * As próximas viagens que o usuário anunciou, com quantas vagas já foram reservadas em cada uma.
 * Quem são os passageiros fica nos detalhes.
 */
const viagens = ref<Viagem[] | null>(null)
const erro = ref('')

onMounted(async () => {
  try {
    viagens.value = await listarMinhasViagens()
  } catch {
    erro.value =
      'Não foi possível carregar suas viagens agora. Confira sua conexão e tente de novo.'
  }
})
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
      <AvisoDoFormulario v-if="erro" :mensagem="erro" />

      <p v-else-if="viagens === null" class="text-center text-apoio" role="status">
        Carregando suas viagens…
      </p>

      <div v-else-if="viagens.length === 0" class="grid gap-4 text-center">
        <p class="text-apoio">Você não tem viagens anunciadas para os próximos dias.</p>
        <RouterLink :to="{ name: 'anunciar-viagem' }" class="botao-principal">
          Anunciar viagem
        </RouterLink>
      </div>

      <ul v-else class="grid gap-3">
        <li v-for="viagem in viagens" :key="viagem.id">
          <RouterLink
            :to="{ name: 'viagem', params: { id: viagem.id } }"
            class="flex items-center gap-3 rounded-cartao border border-linha bg-superficie p-4 transition-colors hover:border-placa-texto"
          >
            <div class="grid min-w-0 flex-1 gap-2.5">
              <ResumoDaViagem :viagem="viagem" />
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
