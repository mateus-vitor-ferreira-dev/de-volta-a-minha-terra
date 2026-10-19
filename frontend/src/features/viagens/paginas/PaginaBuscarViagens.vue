<script setup lang="ts">
import { nextTick, reactive, useTemplateRef } from 'vue'
import { useRouter } from 'vue-router'

import BotaoPrincipal from '@/components/ui/BotaoPrincipal.vue'
import CampoCidade from '@/components/ui/CampoCidade.vue'
import CampoTexto from '@/components/ui/CampoTexto.vue'
import { useSessao } from '@/features/autenticacao/composables/useSessao'
import { hojeNoFuso } from '@/lib/utils/data'

import {
  paraQuery,
  ultimaBusca,
  validarBusca,
  type ErrosDaBusca,
  type FormularioDeBusca,
} from '../busca'
import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'

/** Busca de carona por rota e data (wireframe 03, RF05). Pública: não exige login. */
const router = useRouter()
const sessao = useSessao()
const hoje = hojeNoFuso()

// "Mudar a busca" volta com a busca anterior; uma data que já passou vira hoje
const formulario = reactive<FormularioDeBusca>({
  origem: ultimaBusca.value?.origem ?? null,
  destino: ultimaBusca.value?.destino ?? null,
  data: ultimaBusca.value && ultimaBusca.value.data >= hoje ? ultimaBusca.value.data : hoje,
})
const erros = reactive<ErrosDaBusca>({})

const formularioEl = useTemplateRef<HTMLFormElement>('formularioEl')

function inverterRota() {
  ;[formulario.origem, formulario.destino] = [formulario.destino, formulario.origem]
  erros.origem = undefined
  erros.destino = undefined
}

async function buscar() {
  const novos = validarBusca(formulario, hoje)
  erros.origem = novos.origem
  erros.destino = novos.destino
  erros.data = novos.data
  if (!formulario.origem || !formulario.destino || Object.values(novos).some(Boolean)) {
    await nextTick()
    formularioEl.value?.querySelector<HTMLInputElement>('[aria-invalid="true"]')?.focus()
    return
  }

  ultimaBusca.value = { ...formulario }
  await router.push({
    name: 'resultados-da-busca',
    query: paraQuery({
      origem: formulario.origem.id,
      destino: formulario.destino.id,
      data: formulario.data,
    }),
  })
}
</script>

<template>
  <div class="min-h-dvh bg-neblina">
    <!-- Quem entrou volta pela barra de navegação; o visitante, pela seta -->
    <CabecalhoDaTela
      titulo="Buscar carona"
      :voltar-para="sessao.usuario ? undefined : { name: 'inicio' }"
    />

    <main class="mx-auto w-full max-w-md px-4 pt-6 pb-[max(3rem,env(safe-area-inset-bottom))]">
      <h2 class="mb-5 text-[1.5rem] leading-tight font-extrabold">Para onde você vai?</h2>

      <form ref="formularioEl" class="grid gap-5" novalidate @submit.prevent="buscar">
        <div class="grid gap-2">
          <CampoCidade
            id="origem"
            v-model="formulario.origem"
            rotulo="Saindo de"
            placeholder="Cidade de origem"
            :erro="erros.origem"
          />

          <button
            type="button"
            class="inline-flex min-h-11 cursor-pointer items-center gap-2 self-start rounded-placa px-2 font-bold text-placa-texto hover:bg-superficie"
            @click="inverterRota"
          >
            <svg
              viewBox="0 0 24 24"
              class="size-5"
              fill="none"
              stroke="currentColor"
              stroke-width="2.25"
              stroke-linecap="round"
              stroke-linejoin="round"
              aria-hidden="true"
            >
              <path d="M7 4v16M3 8l4-4 4 4M17 20V4M13 16l4 4 4-4" />
            </svg>
            Inverter origem e destino
          </button>

          <CampoCidade
            id="destino"
            v-model="formulario.destino"
            rotulo="Indo para"
            placeholder="Cidade de destino"
            :erro="erros.destino"
          />
        </div>

        <CampoTexto
          v-model="formulario.data"
          rotulo="Quando"
          :erro="erros.data"
          type="date"
          name="data"
          :min="hoje"
          required
        />

        <BotaoPrincipal type="submit" class="mt-1 w-full">Buscar</BotaoPrincipal>
      </form>
    </main>
  </div>
</template>
