<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref, useTemplateRef, watch } from 'vue'
import { RouterLink, useRouter } from 'vue-router'

import BotaoPrincipal from '@/components/ui/BotaoPrincipal.vue'
import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'
import CampoCidade from '@/components/ui/CampoCidade.vue'
import CampoTexto from '@/components/ui/CampoTexto.vue'
import { useSessao } from '@/features/autenticacao/composables/useSessao'
import { buscarPerfil } from '@/features/perfil/api'
import type { SeloUniversitario } from '@/features/verificacao/api'
import { hojeNoFuso } from '@/lib/utils/data'

import { atalhosDeData } from '../atalhos-de-data'
import {
  paraQuery,
  ultimaBusca,
  validarBusca,
  type ErrosDaBusca,
  type FormularioDeBusca,
} from '../busca'
import {
  guardarBuscaRecente,
  lerBuscasRecentes,
  limparBuscasRecentes,
  type RotaBuscada,
} from '../buscas-recentes'

/**
 * Busca de carona por rota e data (wireframe 03, RF05). Pública: não exige login. Os atalhos de
 * data e as buscas recentes poupam digitação de quem repete a mesma rota a cada 15 dias.
 */
const router = useRouter()
const sessao = useSessao()
const hoje = hojeNoFuso()
const atalhos = atalhosDeData(hoje)
const recentes = ref<RotaBuscada[]>(lerBuscasRecentes())
const seloUniversitario = ref<SeloUniversitario | null>(null)
const erroAoVerificarPerfil = ref(false)
// Só pode ficar ativo depois de confirmar que o perfil logado possui selo universitário
const soDaMinhaFaculdade = ref(false)

const podeFiltrarPorFaculdade = computed(() =>
  Boolean(sessao.usuario && seloUniversitario.value !== null),
)
const rotuloDaFaculdade = computed(
  () => seloUniversitario.value?.faculdadeSigla || seloUniversitario.value?.faculdadeNome || '',
)

// "Mudar a busca" volta com a busca anterior; uma data que já passou vira hoje
const formulario = reactive<FormularioDeBusca>({
  origem: ultimaBusca.value?.origem ?? null,
  destino: ultimaBusca.value?.destino ?? null,
  data: ultimaBusca.value && ultimaBusca.value.data >= hoje ? ultimaBusca.value.data : hoje,
})
const erros = reactive<ErrosDaBusca>({})

const formularioEl = useTemplateRef<HTMLFormElement>('formularioEl')
let numeroDaVerificacao = 0

async function carregarVerificacaoDoPerfil() {
  const numero = ++numeroDaVerificacao
  erroAoVerificarPerfil.value = false
  if (!sessao.usuario) {
    seloUniversitario.value = null
    soDaMinhaFaculdade.value = false
    return
  }
  try {
    const perfil = await buscarPerfil()
    if (numero !== numeroDaVerificacao) return
    seloUniversitario.value = perfil.verificacaoUniversitaria
    soDaMinhaFaculdade.value =
      perfil.verificacaoUniversitaria !== null && Boolean(ultimaBusca.value?.soDaMinhaFaculdade)
  } catch {
    if (numero !== numeroDaVerificacao) return
    seloUniversitario.value = null
    soDaMinhaFaculdade.value = false
    erroAoVerificarPerfil.value = true
  }
}

watch(() => sessao.usuario?.id ?? null, carregarVerificacaoDoPerfil, { immediate: true })

onMounted(async () => {
  try {
    if (!sessao.verificada) await sessao.carregar()
  } catch {
    // Sem conexão na carga da sessão: segue como visitante sem ativar o filtro
  }
})

function inverterRota() {
  ;[formulario.origem, formulario.destino] = [formulario.destino, formulario.origem]
  erros.origem = undefined
  erros.destino = undefined
}

function escolherData(data: string) {
  formulario.data = data
  erros.data = undefined
}

function usarRecente(rota: RotaBuscada) {
  formulario.origem = rota.origem
  formulario.destino = rota.destino
  erros.origem = undefined
  erros.destino = undefined
}

function limparRecentes() {
  limparBuscasRecentes()
  recentes.value = []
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

  const filtrarPorFaculdade = podeFiltrarPorFaculdade.value && soDaMinhaFaculdade.value
  ultimaBusca.value = {
    ...formulario,
    soDaMinhaFaculdade: filtrarPorFaculdade,
  }
  recentes.value = guardarBuscaRecente({ origem: formulario.origem, destino: formulario.destino })
  await router.push({
    name: 'resultados-da-busca',
    query: paraQuery({
      origem: formulario.origem.id,
      destino: formulario.destino.id,
      data: formulario.data,
      soDaMinhaFaculdade: filtrarPorFaculdade,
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

        <div class="grid gap-2">
          <CampoTexto
            v-model="formulario.data"
            rotulo="Quando"
            :erro="erros.data"
            type="date"
            name="data"
            :min="hoje"
            required
          />
          <!-- Numa linha a partir de 360px; no celular de 320px, em grade de 3 para não sobrar um sozinho -->
          <div
            class="grid grid-cols-3 gap-2 min-[360px]:flex"
            role="group"
            aria-label="Atalhos de data"
          >
            <button
              v-for="atalho in atalhos"
              :key="atalho.data"
              type="button"
              class="grid min-h-12 flex-1 basis-12 cursor-pointer place-items-center rounded-placa border-2 px-1.5 pt-1.5 pb-1 leading-tight transition-colors duration-150"
              :class="
                formulario.data === atalho.data
                  ? 'border-placa bg-placa text-white'
                  : 'border-linha bg-superficie hover:border-placa-texto'
              "
              :aria-pressed="formulario.data === atalho.data"
              :aria-label="atalho.descricao"
              @click="escolherData(atalho.data)"
            >
              <span class="text-[0.9375rem] font-bold">{{ atalho.rotulo }}</span>
              <span
                class="text-[0.8125rem] tabular-nums"
                :class="formulario.data === atalho.data ? 'text-white/85' : 'text-apoio'"
                >{{ atalho.diaEMes }}</span
              >
            </button>
          </div>
        </div>

        <label
          v-if="podeFiltrarPorFaculdade"
          class="flex min-h-12 cursor-pointer items-start gap-3 rounded-placa border border-linha bg-superficie p-3 text-[0.9375rem]"
        >
          <input
            v-model="soDaMinhaFaculdade"
            type="checkbox"
            class="mt-1 size-4 accent-placa-texto"
          />
          <span>
            <span class="block font-bold">Só da minha faculdade</span>
            <span class="text-apoio">
              Mostrar apenas viagens de motoristas verificados da mesma faculdade{{
                rotuloDaFaculdade ? ` (${rotuloDaFaculdade})` : ''
              }}.
            </span>
          </span>
        </label>
        <p v-else-if="sessao.usuario && !erroAoVerificarPerfil" class="text-[0.875rem] text-apoio">
          <RouterLink :to="{ name: 'perfil' }" class="link-de-texto">
            Verifique seu e-mail universitário no perfil
          </RouterLink>
          para ativar o filtro de faculdade.
        </p>
        <p v-if="erroAoVerificarPerfil" class="text-[0.875rem] text-apoio" role="status">
          Não foi possível consultar a verificação universitária; a busca continua disponível sem o
          filtro.
        </p>

        <BotaoPrincipal type="submit" class="mt-1 w-full">Buscar</BotaoPrincipal>
      </form>

      <section v-if="recentes.length" class="mt-8 grid gap-2" aria-labelledby="titulo-recentes">
        <div class="flex items-baseline justify-between gap-3">
          <h3 id="titulo-recentes" class="text-[0.9375rem] font-bold text-apoio">
            Buscas recentes
          </h3>
          <button
            type="button"
            class="min-h-11 cursor-pointer px-2 text-[0.9375rem] font-bold text-placa-texto underline underline-offset-4"
            @click="limparRecentes"
          >
            Limpar
          </button>
        </div>
        <ul class="grid gap-2">
          <li v-for="rota in recentes" :key="`${rota.origem.id}-${rota.destino.id}`">
            <button
              type="button"
              class="flex min-h-12 w-full cursor-pointer items-center gap-3 rounded-cartao border border-linha bg-superficie px-4 py-2.5 text-left transition-colors duration-150 hover:border-placa-texto"
              @click="usarRecente(rota)"
            >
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
                <circle cx="12" cy="12" r="9" />
                <path d="M12 7v5l3 2" />
              </svg>
              <span class="min-w-0 font-bold break-words">
                {{ rota.origem.nome }} <span aria-hidden="true">→</span
                ><span class="sr-only">para</span> {{ rota.destino.nome }}
              </span>
            </button>
          </li>
        </ul>
      </section>
    </main>
  </div>
</template>
