<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref, useTemplateRef, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'

import BotaoPrincipal from '@/components/ui/BotaoPrincipal.vue'
import CampoCidade from '@/components/ui/CampoCidade.vue'
import CampoTexto from '@/components/ui/CampoTexto.vue'
import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import { ErroDaApi } from '@/lib/api'
import { hojeNoFuso } from '@/lib/utils/data'
import { buscarPerfil } from '@/features/perfil/api'
import { formatarCentavos, reaisParaCentavos } from '@/lib/utils/moeda'

import { anunciarViagem, anunciarViagemRecorrente } from '../api'
import CalculadoraDeDivisao from '../componentes/CalculadoraDeDivisao.vue'
import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'
import {
  PONTO_DE_ENCONTRO_MAXIMO,
  validarAnuncio,
  VAGAS_MAXIMO,
  VAGAS_MINIMO,
  type CampoDaViagem,
  type ErrosDaViagem,
  type FormularioDeViagem,
  type FrequenciaFormulario,
} from '../validacao'

const router = useRouter()
const route = useRoute()

const formulario = reactive<FormularioDeViagem>({
  origem: null,
  destino: null,
  data: '',
  hora: '',
  vagasTotal: 3,
  temDivisaoDeCustos: true,
  valor: '',
  pontoDeEncontro: '',
  frequencia: 'UNICA',
})
const erros = reactive<ErrosDaViagem>({})
const aviso = ref('')
/** O que falta no perfil para publicar: a chave Pix (com divisão de custos) ou o WhatsApp */
const faltaNoPerfil = ref<'chavePix' | 'whatsapp' | null>(null)
const publicando = ref(false)

/** Consumo do carro guardado no perfil, para a calculadora já começar preenchida */
const consumoDoPerfil = ref<number | null>(null)
/** O valor justo que a calculadora chegou; `null` se ela não foi usada ou está incompleta */
const valorSugerido = ref<number | null>(null)
/**
 * Acima do custo calculado, o primeiro "Publicar" só avisa: cobrar mais que o custo pode virar
 * transporte remunerado. O segundo publica, porque a decisão continua sendo do motorista.
 */
const confirmouValorAcima = ref(false)
const avisoDoValor = useTemplateRef<HTMLElement>('avisoDoValor')

const valorAcimaDoSugerido = computed(() => {
  const centavos = reaisParaCentavos(formulario.valor)
  return (
    formulario.temDivisaoDeCustos &&
    valorSugerido.value !== null &&
    centavos !== undefined &&
    centavos > valorSugerido.value
  )
})

watch(
  () => [formulario.valor, valorSugerido.value],
  () => (confirmouValorAcima.value = false),
)

function usarValorSugerido(centavos: number) {
  formulario.valor = (centavos / 100).toFixed(2).replace('.', ',')
  erros.precoCentavos = undefined
}

onMounted(async () => {
  try {
    consumoDoPerfil.value = (await buscarPerfil()).consumoKmPorLitro
  } catch {
    // Sem o perfil, a calculadora só começa vazia
  }
})
const hoje = hojeNoFuso()

const caixaDeAviso = useTemplateRef<InstanceType<typeof AvisoDoFormulario>>('caixaDeAviso')
const caixaDoPerfil = useTemplateRef<HTMLElement>('caixaDoPerfil')
const formularioEl = useTemplateRef<HTMLFormElement>('formularioEl')

const CAMPOS: CampoDaViagem[] = [
  'origemCidadeId',
  'destinoCidadeId',
  'data',
  'hora',
  'pontoDeEncontro',
  'vagasTotal',
  'precoCentavos',
]

const OPCOES_DE_DIVISAO = [
  { valor: true, texto: 'Sim' },
  { valor: false, texto: 'Não' },
]

const OPCOES_DE_FREQUENCIA: { valor: FrequenciaFormulario; texto: string; descricao: string }[] = [
  { valor: 'UNICA', texto: 'Única', descricao: 'Apenas nesta data' },
  { valor: 'SEMANAL', texto: 'Semanal', descricao: 'Toda semana' },
  { valor: 'QUINZENAL', texto: 'Quinzenal', descricao: 'A cada 15 dias' },
]

/**
 * Mexer num campo apaga o erro antigo dele. Sem isso, quem tocava em Publicar com o formulário
 * vazio e depois preenchia continuava vendo "Informe a hora" até publicar de novo.
 */
const CAMPO_DO_ERRO: Record<keyof FormularioDeViagem, CampoDaViagem> = {
  origem: 'origemCidadeId',
  destino: 'destinoCidadeId',
  data: 'data',
  hora: 'hora',
  pontoDeEncontro: 'pontoDeEncontro',
  vagasTotal: 'vagasTotal',
  temDivisaoDeCustos: 'precoCentavos',
  valor: 'precoCentavos',
  frequencia: 'data',
}
for (const chave of Object.keys(CAMPO_DO_ERRO) as (keyof FormularioDeViagem)[]) {
  watch(
    () => formulario[chave],
    () => (erros[CAMPO_DO_ERRO[chave]] = undefined),
  )
}

function mostrarErros(novos: ErrosDaViagem) {
  for (const campo of CAMPOS) erros[campo] = novos[campo]
}

function mudarVagas(passo: number) {
  formulario.vagasTotal = Math.min(
    VAGAS_MAXIMO,
    Math.max(VAGAS_MINIMO, formulario.vagasTotal + passo),
  )
}

async function focarPrimeiroErro() {
  await nextTick()
  formularioEl.value?.querySelector<HTMLInputElement>('[aria-invalid="true"]')?.focus()
}

async function mostrarAviso(mensagem: string) {
  aviso.value = mensagem
  await nextTick()
  caixaDeAviso.value?.focar()
}

async function publicar() {
  aviso.value = ''
  faltaNoPerfil.value = null
  mostrarErros(validarAnuncio(formulario, hoje))
  if (Object.values(erros).some(Boolean)) {
    await focarPrimeiroErro()
    return
  }

  if (valorAcimaDoSugerido.value && !confirmouValorAcima.value) {
    confirmouValorAcima.value = true
    await nextTick()
    avisoDoValor.value?.focus()
    return
  }

  publicando.value = true
  try {
    if (formulario.frequencia === 'SEMANAL' || formulario.frequencia === 'QUINZENAL') {
      const partes = formulario.data.split('-').map(Number)
      const ano = partes[0] ?? 2026
      const mes = partes[1] ?? 1
      const dia = partes[2] ?? 1
      const dataObj = new Date(ano, mes - 1, dia)
      const jsDay = dataObj.getDay()
      const diaDaSemana = jsDay === 0 ? 7 : jsDay

      await anunciarViagemRecorrente({
        origemCidadeId: formulario.origem!.id,
        destinoCidadeId: formulario.destino!.id,
        diaDaSemana,
        dataInicio: formulario.data,
        horarioSaida: formulario.hora,
        frequencia: formulario.frequencia,
        vagasTotal: formulario.vagasTotal,
        temDivisaoDeCustos: formulario.temDivisaoDeCustos,
        precoCentavos: formulario.temDivisaoDeCustos
          ? (reaisParaCentavos(formulario.valor) ?? null)
          : null,
        pontoDeEncontro: formulario.pontoDeEncontro.trim(),
      })
      await router.push({ name: 'minhas-viagens' })
    } else {
      const viagem = await anunciarViagem({
        origemCidadeId: formulario.origem!.id,
        destinoCidadeId: formulario.destino!.id,
        data: formulario.data,
        hora: formulario.hora,
        vagasTotal: formulario.vagasTotal,
        temDivisaoDeCustos: formulario.temDivisaoDeCustos,
        precoCentavos: formulario.temDivisaoDeCustos
          ? (reaisParaCentavos(formulario.valor) ?? null)
          : null,
        pontoDeEncontro: formulario.pontoDeEncontro.trim(),
      })
      await router.push({ name: 'viagem-publicada', params: { id: viagem.id } })
    }
  } catch (erro) {
    if (!(erro instanceof ErroDaApi)) {
      await mostrarAviso(
        'Não foi possível publicar a viagem agora. Confira sua conexão e tente de novo.',
      )
    } else if (erro.codigo === 'CHAVE_PIX_OBRIGATORIA' || erro.codigo === 'WHATSAPP_OBRIGATORIO') {
      faltaNoPerfil.value = erro.codigo === 'CHAVE_PIX_OBRIGATORIA' ? 'chavePix' : 'whatsapp'
      await nextTick()
      caixaDoPerfil.value?.focus()
    } else if (erro.codigo === 'DADOS_INVALIDOS') {
      mostrarErros(erro.campos)
      await focarPrimeiroErro()
    } else if (erro.status === 401) {
      await router.push({ name: 'entrar', query: { voltarPara: route.fullPath } })
    } else {
      await mostrarAviso(erro.message)
    }
  } finally {
    publicando.value = false
  }
}
</script>

<template>
  <div class="min-h-dvh bg-neblina">
    <CabecalhoDaTela titulo="Anunciar viagem" :voltar-para="{ name: 'inicio' }" />

    <main class="mx-auto w-full max-w-md px-4 pt-6">
      <form ref="formularioEl" class="grid gap-5" novalidate @submit.prevent="publicar">
        <AvisoDoFormulario v-if="aviso" ref="caixaDeAviso" :mensagem="aviso" />

        <div
          v-if="faltaNoPerfil"
          ref="caixaDoPerfil"
          role="alert"
          tabindex="-1"
          class="grid gap-2 rounded-placa border-2 border-ipe bg-ipe/15 px-4 py-3 text-[0.9375rem]"
        >
          <p v-if="faltaNoPerfil === 'chavePix'" class="font-semibold">
            Para anunciar com divisão de custos, cadastre sua chave Pix no perfil. É por ela que os
            passageiros pagam a parte deles.
          </p>
          <p v-else class="font-semibold">
            Para anunciar, cadastre seu WhatsApp no perfil. É por ele que os passageiros combinam o
            ponto de encontro com você.
          </p>
          <RouterLink to="/perfil" class="link-de-texto">
            {{
              faltaNoPerfil === 'chavePix'
                ? 'Cadastrar chave Pix no perfil'
                : 'Cadastrar WhatsApp no perfil'
            }}
          </RouterLink>
        </div>

        <CampoCidade
          id="origem"
          v-model="formulario.origem"
          rotulo="Saindo de"
          placeholder="Cidade de origem"
          :erro="erros.origemCidadeId"
        />

        <CampoCidade
          id="destino"
          v-model="formulario.destino"
          rotulo="Indo para"
          placeholder="Cidade de destino"
          :erro="erros.destinoCidadeId"
        />

        <fieldset class="grid gap-1.5">
          <legend class="mb-1.5 text-[0.9375rem] font-bold">Frequência da viagem</legend>
          <div class="grid grid-cols-3 gap-2">
            <label
              v-for="opcao in OPCOES_DE_FREQUENCIA"
              :key="opcao.valor"
              class="flex min-h-12 cursor-pointer flex-col justify-center rounded-placa border-2 p-2.5 text-center font-medium transition-colors"
              :class="
                formulario.frequencia === opcao.valor
                  ? 'border-placa bg-placa text-white'
                  : 'border-linha bg-superficie text-tinta hover:border-placa-texto'
              "
            >
              <input
                v-model="formulario.frequencia"
                type="radio"
                name="frequencia"
                :value="opcao.valor"
                class="sr-only"
              />
              <span class="font-bold text-[0.875rem]">{{ opcao.texto }}</span>
              <span class="text-[0.6875rem] opacity-90">{{ opcao.descricao }}</span>
            </label>
          </div>
        </fieldset>

        <!--
          O campo de data do Chrome não fica mais estreito que "dd/mm/aaaa" mais o calendário
          (~185px): com duas colunas iguais, a 360px ele invadia a hora. A hora cabe em menos.
          Alinhadas pelo topo: com erro só num dos campos, o outro esticava e descia.
        -->
        <div
          class="grid grid-cols-1 items-start gap-5 *:min-w-0 min-[360px]:grid-cols-[minmax(0,1.45fr)_minmax(0,1fr)] min-[360px]:gap-3"
        >
          <CampoTexto
            v-model="formulario.data"
            rotulo="Data da 1ª viagem"
            :erro="erros.data"
            type="date"
            name="data"
            :min="hoje"
            required
          />
          <CampoTexto
            v-model="formulario.hora"
            rotulo="Hora"
            :erro="erros.hora"
            type="time"
            name="hora"
            required
          />
        </div>

        <!-- O link da viagem é público: o ponto precisa ser um lugar público, nunca a casa de alguém -->
        <CampoTexto
          v-model="formulario.pontoDeEncontro"
          rotulo="Ponto de encontro"
          :erro="erros.pontoDeEncontro"
          dica="Um lugar público, como a portaria da UFLA ou um posto. Ele aparece para todos que abrem o link, então não use o endereço da sua casa."
          name="pontoDeEncontro"
          placeholder="Ex.: Portaria principal da UFLA"
          :maxlength="PONTO_DE_ENCONTRO_MAXIMO"
          autocomplete="off"
          required
        />

        <div class="grid gap-1.5">
          <span id="rotulo-vagas" class="text-[0.9375rem] font-bold">Vagas</span>
          <div class="flex items-center gap-3" role="group" aria-labelledby="rotulo-vagas">
            <button
              type="button"
              class="grid size-12 cursor-pointer place-items-center rounded-placa border-2 border-linha bg-superficie text-2xl font-bold text-tinta hover:border-placa-texto disabled:cursor-not-allowed disabled:opacity-40"
              aria-label="Uma vaga a menos"
              :disabled="formulario.vagasTotal <= VAGAS_MINIMO"
              @click="mudarVagas(-1)"
            >
              −
            </button>
            <output
              class="min-w-10 text-center text-[1.5rem] font-extrabold tabular-nums"
              aria-live="polite"
              aria-labelledby="rotulo-vagas"
            >
              {{ formulario.vagasTotal }}
            </output>
            <button
              type="button"
              class="grid size-12 cursor-pointer place-items-center rounded-placa border-2 border-linha bg-superficie text-2xl font-bold text-tinta hover:border-placa-texto disabled:cursor-not-allowed disabled:opacity-40"
              aria-label="Uma vaga a mais"
              :disabled="formulario.vagasTotal >= VAGAS_MAXIMO"
              @click="mudarVagas(1)"
            >
              +
            </button>
          </div>
          <p v-if="erros.vagasTotal" class="text-[0.9375rem] text-erro">{{ erros.vagasTotal }}</p>
        </div>

        <fieldset class="grid gap-1.5">
          <legend class="mb-1.5 text-[0.9375rem] font-bold">Divisão de custos?</legend>
          <div class="grid grid-cols-2 gap-3">
            <label
              v-for="opcao in OPCOES_DE_DIVISAO"
              :key="opcao.texto"
              class="flex min-h-12 cursor-pointer items-center justify-center rounded-placa border-2 font-bold transition-colors has-focus-visible:outline-3 has-focus-visible:outline-offset-2 has-focus-visible:outline-(--foco)"
              :class="
                formulario.temDivisaoDeCustos === opcao.valor
                  ? 'border-placa bg-placa text-white'
                  : 'border-linha bg-superficie text-tinta hover:border-placa-texto'
              "
            >
              <input
                v-model="formulario.temDivisaoDeCustos"
                type="radio"
                name="temDivisaoDeCustos"
                :value="opcao.valor"
                class="sr-only"
              />
              {{ opcao.texto }}
            </label>
          </div>
        </fieldset>

        <template v-if="formulario.temDivisaoDeCustos">
          <CampoTexto
            v-model="formulario.valor"
            rotulo="Valor por passageiro"
            :erro="erros.precoCentavos"
            dica="Em reais, por pessoa. Ex.: 25,00"
            name="valor"
            inputmode="decimal"
            placeholder="R$ 0,00"
            autocomplete="off"
            maxlength="12"
            required
          />

          <div
            v-if="valorAcimaDoSugerido"
            ref="avisoDoValor"
            tabindex="-1"
            :role="confirmouValorAcima ? 'alert' : 'status'"
            class="rounded-placa border-2 border-ipe bg-ipe/15 px-4 py-3 text-[0.9375rem] font-semibold"
          >
            Este valor passa do custo calculado, de
            {{ formatarCentavos(valorSugerido!) }} por passageiro. A carona serve só para dividir
            custos: cobrar mais pode caracterizar transporte remunerado.
          </div>

          <CalculadoraDeDivisao
            :vagas="formulario.vagasTotal"
            :consumo-do-perfil="consumoDoPerfil"
            :origem="formulario.origem"
            :destino="formulario.destino"
            @sugestao="valorSugerido = $event"
            @usar="usarValorSugerido"
          />

          <p
            class="flex gap-3 rounded-placa border-2 border-ipe bg-ipe/15 px-4 py-3 text-[0.9375rem] font-semibold"
          >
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
              <circle cx="12" cy="12" r="10" />
              <path d="M12 16v-4M12 8h.01" />
            </svg>
            <span>A carona serve só para dividir custos (combustível e pedágio), sem lucro.</span>
          </p>
        </template>

        <!-- Presa embaixo, como no wireframe 01: o formulário é longo e publicar fica sempre à mão -->
        <div class="barra-de-acao">
          <BotaoPrincipal
            type="submit"
            class="w-full"
            :carregando="publicando"
            texto-carregando="Publicando"
          >
            {{
              valorAcimaDoSugerido && confirmouValorAcima
                ? 'Publicar mesmo assim'
                : 'Publicar viagem'
            }}
          </BotaoPrincipal>
        </div>
      </form>
    </main>
  </div>
</template>
