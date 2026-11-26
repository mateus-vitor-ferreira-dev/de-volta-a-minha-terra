<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { RouterLink, useRoute } from 'vue-router'

import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import { ErroDaApi } from '@/lib/api'
import { dataParaInstante, descreverDiaDaSemana, formatarDia } from '@/lib/utils/data'

import { buscarViagens, lerBuscaDaQuery, ultimaBusca, type ResultadoDaBusca } from '../busca'
import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'
import CartaoViagem from '../componentes/CartaoViagem.vue'

/**
 * Resultados da busca (wireframe 04, RF05). A busca vem da URL, para o link ser compartilhável
 * e o voltar do navegador funcionar. Sem viagem no dia, mostra as datas próximas na mesma rota.
 */
const route = useRoute()

const resultado = ref<ResultadoDaBusca | null>(null)
const erro = ref('')
// Respostas fora de ordem (voltar e avançar rápido): só vale a da última busca
let numeroDaBusca = 0

const titulo = computed(() =>
  resultado.value
    ? `${resultado.value.origem.nome} → ${resultado.value.destino.nome}`
    : 'Resultados',
)
const diaPedido = computed(() =>
  resultado.value ? formatarDia(dataParaInstante(resultado.value.data)) : '',
)

watch(() => route.query, carregar, { immediate: true })

async function carregar() {
  const numero = ++numeroDaBusca
  resultado.value = null
  erro.value = ''
  const busca = lerBuscaDaQuery(route.query)
  if (!busca) {
    erro.value = 'Este link de busca está incompleto. Faça a busca de novo.'
    return
  }
  try {
    const encontrado = await buscarViagens(busca)
    if (numero !== numeroDaBusca) return
    resultado.value = encontrado
    ultimaBusca.value = {
      origem: encontrado.origem,
      destino: encontrado.destino,
      data: encontrado.data,
      soDaMinhaFaculdade: encontrado.soDaMinhaFaculdade,
    }
  } catch (falha) {
    if (numero !== numeroDaBusca) return
    if (falha instanceof ErroDaApi && falha.codigo === 'DADOS_INVALIDOS') {
      erro.value = Object.values(falha.campos)[0] ?? falha.message
    } else if (falha instanceof ErroDaApi && falha.codigo === 'FACULDADE_NAO_VERIFICADA') {
      erro.value = 'Confirme seu e-mail universitário no perfil para usar este filtro.'
    } else if (falha instanceof ErroDaApi && falha.codigo === 'NAO_AUTENTICADO') {
      erro.value = 'Entre na sua conta para usar o filtro de faculdade.'
    } else {
      erro.value = 'Não foi possível buscar as viagens agora. Confira sua conexão e tente de novo.'
    }
  }
}
</script>

<template>
  <div class="min-h-dvh bg-neblina">
    <CabecalhoDaTela :titulo="titulo" :voltar-para="{ name: 'buscar' }" />

    <main
      class="mx-auto grid w-full max-w-md gap-4 px-4 pt-6 pb-[max(3rem,env(safe-area-inset-bottom))]"
    >
      <template v-if="erro">
        <AvisoDoFormulario :mensagem="erro" />
        <RouterLink :to="{ name: 'buscar' }" class="botao-principal"> Fazer nova busca </RouterLink>
      </template>

      <p v-else-if="!resultado" class="text-center text-apoio" role="status">Buscando viagens…</p>

      <template v-else>
        <p
          class="justify-self-start rounded-full bg-terra/12 px-3 py-0.5 font-bold whitespace-nowrap text-terra"
        >
          {{ diaPedido }}
        </p>

        <ul v-if="resultado.noDia.length" class="grid gap-3" aria-label="Viagens no dia">
          <li v-for="viagem in resultado.noDia" :key="viagem.id">
            <CartaoViagem :viagem="viagem" />
          </li>
        </ul>

        <template v-else-if="resultado.datasProximas.length">
          <div
            class="rounded-placa border-2 border-ipe bg-ipe/15 px-4 py-3 text-[0.9375rem]"
            role="status"
          >
            <p class="font-bold">
              Não encontramos viagens {{ descreverDiaDaSemana(resultado.data) }}.
            </p>
            <p>Confira as opções em datas próximas na mesma rota:</p>
          </div>
          <ul class="grid gap-3" aria-label="Viagens nas datas próximas">
            <li v-for="viagem in resultado.datasProximas" :key="viagem.id">
              <CartaoViagem :viagem="viagem" mostrar-data />
            </li>
          </ul>
        </template>

        <div
          v-else
          class="grid gap-1 rounded-cartao border-2 border-dashed border-linha bg-superficie p-5 text-center"
          role="status"
        >
          <p class="text-[1.1875rem] font-extrabold">Nenhuma viagem encontrada</p>
          <p class="text-apoio">
            Não há viagens com vaga nesta rota nem até 2 dias antes ou depois. Tente outra data.
          </p>
        </div>

        <RouterLink :to="{ name: 'buscar' }" class="botao-secundario"> Mudar a busca </RouterLink>
      </template>
    </main>
  </div>
</template>
