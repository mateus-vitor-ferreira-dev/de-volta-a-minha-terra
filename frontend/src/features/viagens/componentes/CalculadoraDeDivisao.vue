<script setup lang="ts">
import { computed, nextTick, reactive, ref, useId, useTemplateRef, watch } from 'vue'

import CampoTexto from '@/components/ui/CampoTexto.vue'
import {
  estimarDistancia,
  formatarCidade,
  linkDaRotaNoMaps,
  type CidadeResumo,
} from '@/lib/cidades'
import { formatarCentavos, reaisParaCentavos } from '@/lib/utils/moeda'

import { calcularDivisao, lerConsumo, lerDistancia } from '../divisao-de-custos'

/**
 * O valor justo por passageiro, calculado enquanto o motorista digita: combustível e pedágios do
 * trajeto divididos por todos no carro, ele incluído. Fica fechada até a pessoa pedir, porque muita
 * gente já chega com o valor na cabeça. A conta aparece aberta, para ninguém precisar confiar num
 * número sem saber de onde ele veio.
 */
const props = defineProps<{
  /** Vagas do anúncio: a conta divide por elas mais o motorista */
  vagas: number
  /** Do perfil, para não precisar digitar toda vez */
  consumoDoPerfil: number | null
  /** Origem e destino do anúncio: dão a distância estimada e a rota no Google Maps */
  origem: CidadeResumo | null
  destino: CidadeResumo | null
}>()

const emit = defineEmits<{
  /** O valor sugerido mudou; `null` enquanto a conta está incompleta */
  sugestao: [centavos: number | null]
  /** A pessoa quer usar o valor sugerido no anúncio */
  usar: [centavos: number]
}>()

const aberta = ref(false)
const idDoConteudo = useId()
const primeiroCampo = useTemplateRef<HTMLElement>('primeiroCampo')

const campos = reactive({ distancia: '', consumo: '', preco: '', pedagios: '' })

// O perfil chega depois da tela abrir: preenche o consumo se a pessoa ainda não digitou nada
watch(
  () => props.consumoDoPerfil,
  (consumo) => {
    if (consumo !== null && !campos.consumo) campos.consumo = String(consumo).replace('.', ',')
  },
  { immediate: true },
)

/**
 * A última distância que veio da estimativa. Enquanto o motorista não troca o número, uma rota
 * nova substitui a antiga; depois que ele digita a dele, a estimativa não mexe mais no campo.
 */
const distanciaEstimada = ref<string | null>(null)

watch(
  () => [props.origem?.id, props.destino?.id] as const,
  async ([origemId, destinoId]) => {
    if (!origemId || !destinoId || origemId === destinoId) return
    try {
      const { km } = await estimarDistancia(origemId, destinoId)
      // A rota pode ter mudado enquanto a resposta vinha
      if (!km || props.origem?.id !== origemId || props.destino?.id !== destinoId) return
      const motoristaDigitou =
        campos.distancia.trim() !== '' && campos.distancia !== distanciaEstimada.value
      if (motoristaDigitou) return
      campos.distancia = String(km)
      distanciaEstimada.value = String(km)
    } catch {
      // Sem a estimativa, o motorista digita a distância como antes
    }
  },
  { immediate: true },
)

const dicaDaDistancia = computed(() =>
  distanciaEstimada.value !== null &&
  campos.distancia === distanciaEstimada.value &&
  props.origem &&
  props.destino
    ? `Estimada entre ${formatarCidade(props.origem)} e ${formatarCidade(props.destino)}. Confira e corrija se precisar.`
    : undefined,
)

const veioDoPerfil = computed(
  () => props.consumoDoPerfil !== null && lerConsumo(campos.consumo) === props.consumoDoPerfil,
)

const distanciaKm = computed(() => lerDistancia(campos.distancia))
const consumoKmPorLitro = computed(() => lerConsumo(campos.consumo))
const precoCentavos = computed(() => reaisParaCentavos(campos.preco))
const pedagiosCentavos = computed(() =>
  campos.pedagios.trim() ? reaisParaCentavos(campos.pedagios) : 0,
)

/** O erro só aparece depois que a pessoa digitou algo no campo, nunca num campo ainda vazio. */
const erros = computed(() => ({
  distancia:
    campos.distancia.trim() && !(distanciaKm.value && distanciaKm.value <= 5000)
      ? 'Digite a distância em km, como 300'
      : undefined,
  consumo:
    campos.consumo.trim() &&
    !(consumoKmPorLitro.value && consumoKmPorLitro.value >= 1 && consumoKmPorLitro.value <= 50)
      ? 'Digite o consumo como 12,5'
      : undefined,
  preco:
    campos.preco.trim() &&
    !(precoCentavos.value && precoCentavos.value >= 100 && precoCentavos.value <= 2000)
      ? 'Digite o preço do litro, como 6,29'
      : undefined,
  pedagios:
    pedagiosCentavos.value === undefined ? 'Digite o total de pedágios, como 12,50' : undefined,
}))

const conta = computed(() => {
  const completos =
    distanciaKm.value && consumoKmPorLitro.value && precoCentavos.value !== undefined
  if (!completos || Object.values(erros.value).some(Boolean)) return null
  return calcularDivisao({
    distanciaKm: distanciaKm.value!,
    consumoKmPorLitro: consumoKmPorLitro.value!,
    precoCombustivelCentavos: precoCentavos.value!,
    pedagiosCentavos: pedagiosCentavos.value!,
    vagas: props.vagas,
  })
})

watch(
  () => conta.value?.valorPorPessoaCentavos ?? null,
  (centavos) => emit('sugestao', centavos),
  { immediate: true },
)

const litros = computed(() =>
  conta.value?.litros.toLocaleString('pt-BR', { minimumFractionDigits: 1 }),
)

async function abrir() {
  aberta.value = !aberta.value
  if (!aberta.value) return
  await nextTick()
  primeiroCampo.value?.querySelector('input')?.focus()
}
</script>

<template>
  <div class="grid gap-3 rounded-cartao border border-linha bg-superficie p-4">
    <button
      type="button"
      class="flex min-h-11 cursor-pointer items-center justify-between gap-3 text-left font-bold text-placa-texto"
      :aria-expanded="aberta"
      :aria-controls="idDoConteudo"
      @click="abrir"
    >
      Calcular o valor justo
      <svg
        viewBox="0 0 24 24"
        class="size-5 shrink-0 transition-transform motion-reduce:transition-none"
        :class="{ 'rotate-180': aberta }"
        fill="none"
        stroke="currentColor"
        stroke-width="2.25"
        stroke-linecap="round"
        stroke-linejoin="round"
        aria-hidden="true"
      >
        <path d="m6 9 6 6 6-6" />
      </svg>
    </button>

    <div v-show="aberta" :id="idDoConteudo" class="grid gap-4">
      <p class="text-[0.9375rem] text-apoio">
        O custo do trajeto dividido por todos no carro, você incluído. É o máximo justo por
        passageiro.
      </p>

      <div ref="primeiroCampo">
        <CampoTexto
          v-model="campos.distancia"
          rotulo="Distância da viagem (km)"
          :erro="erros.distancia"
          :dica="dicaDaDistancia"
          name="distancia"
          inputmode="numeric"
          autocomplete="off"
          placeholder="Ex.: 300"
        />
      </div>
      <CampoTexto
        v-model="campos.consumo"
        rotulo="Consumo do carro na estrada (km/l)"
        :erro="erros.consumo"
        :dica="veioDoPerfil ? 'Veio do seu perfil.' : undefined"
        name="consumo"
        inputmode="decimal"
        autocomplete="off"
        placeholder="Ex.: 12,5"
      />
      <div class="grid grid-cols-1 gap-4 min-[360px]:grid-cols-2 min-[360px]:gap-3">
        <CampoTexto
          v-model="campos.preco"
          rotulo="Litro (R$)"
          :erro="erros.preco"
          name="precoCombustivel"
          inputmode="decimal"
          autocomplete="off"
          placeholder="Ex.: 6,29"
        />
        <CampoTexto
          v-model="campos.pedagios"
          rotulo="Pedágios (R$)"
          :erro="erros.pedagios"
          name="pedagios"
          inputmode="decimal"
          autocomplete="off"
          placeholder="Se houver"
        />
      </div>
      <!-- O app não sabe os pedágios do caminho; o Google Maps mostra quais são e quanto custam -->
      <a
        v-if="origem && destino"
        :href="linkDaRotaNoMaps(origem, destino)"
        target="_blank"
        rel="noopener noreferrer"
        class="link-de-texto -mt-2 self-start text-[0.9375rem]"
      >
        Ver rota e pedágios no Google Maps<span class="sr-only"> (abre o Google Maps)</span>
      </a>

      <div aria-live="polite">
        <div v-if="conta" class="grid gap-3 rounded-placa bg-neblina p-4">
          <dl class="grid gap-1 text-[0.9375rem]">
            <div class="flex justify-between gap-3">
              <dt class="text-apoio">
                Combustível
                <span class="block text-[0.875rem] whitespace-nowrap">
                  {{ litros }} l × {{ formatarCentavos(precoCentavos!) }}
                </span>
              </dt>
              <dd class="tabular-nums">{{ formatarCentavos(conta.combustivelCentavos) }}</dd>
            </div>
            <div class="flex justify-between gap-3">
              <dt class="text-apoio">Pedágios</dt>
              <dd class="tabular-nums">{{ formatarCentavos(conta.pedagiosCentavos) }}</dd>
            </div>
            <div class="flex justify-between gap-3 border-t border-linha pt-1 font-bold">
              <dt>Custo da viagem</dt>
              <dd class="tabular-nums">{{ formatarCentavos(conta.totalCentavos) }}</dd>
            </div>
            <div class="flex justify-between gap-3">
              <dt class="text-apoio">
                Dividido por {{ conta.pessoas }} pessoas (você e
                {{ vagas === 1 ? '1 passageiro' : `${vagas} passageiros` }})
              </dt>
            </div>
          </dl>
          <p class="text-[1.25rem] font-extrabold">
            {{ formatarCentavos(conta.valorPorPessoaCentavos) }} por passageiro
          </p>
          <button
            type="button"
            class="botao-secundario"
            @click="emit('usar', conta.valorPorPessoaCentavos)"
          >
            Usar {{ formatarCentavos(conta.valorPorPessoaCentavos) }}
          </button>
        </div>
        <p v-else class="text-[0.9375rem] text-apoio">
          Preencha distância, consumo e preço do litro para ver a conta.
        </p>
      </div>
    </div>
  </div>
</template>
