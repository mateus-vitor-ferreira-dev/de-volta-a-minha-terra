<script setup lang="ts">
import { nextTick, ref, useTemplateRef } from 'vue'

/**
 * Os três passos de cada lado da carona, em abas. Quem chega pode ir ou dirigir, e cada um
 * precisa ver o seu caminho sem rolar pelo do outro.
 */
type Lado = 'passageiro' | 'motorista'

const LADOS: { id: Lado; rotulo: string; passos: { titulo: string; texto: string }[] }[] = [
  {
    id: 'passageiro',
    rotulo: 'Vou de carona',
    passos: [
      { titulo: 'Busque a rota e a data', texto: 'Sem viagem no dia, aparecem as datas próximas.' },
      { titulo: 'Reserve a vaga', texto: 'A confirmação é na hora, sem esperar o motorista.' },
      { titulo: 'Combine no WhatsApp', texto: 'Você vê o Pix e o contato de quem leva.' },
    ],
  },
  {
    id: 'motorista',
    rotulo: 'Vou dirigir',
    passos: [
      { titulo: 'Anuncie a viagem', texto: 'Rota, data, horário, vagas e quanto cada um divide.' },
      {
        titulo: 'Mande o link no grupo',
        texto: 'Quem abre reserva a vaga sozinho, sem chamar no privado.',
      },
      {
        titulo: 'Veja quem vai com você',
        texto: 'A lista de passageiros traz o WhatsApp de cada um.',
      },
    ],
  },
]

const ativo = ref<Lado>('passageiro')
const abas = useTemplateRef<HTMLButtonElement[]>('abas')

/** Setas, Home e End trocam de aba e levam o foco junto, como pede o padrão de abas do WAI-ARIA */
async function aoTeclar(evento: KeyboardEvent) {
  const atual = LADOS.findIndex((lado) => lado.id === ativo.value)
  const proximo = {
    ArrowRight: (atual + 1) % LADOS.length,
    ArrowLeft: (atual - 1 + LADOS.length) % LADOS.length,
    Home: 0,
    End: LADOS.length - 1,
  }[evento.key]
  if (proximo === undefined) return

  evento.preventDefault()
  ativo.value = LADOS[proximo]!.id
  await nextTick()
  abas.value?.[proximo]?.focus()
}
</script>

<template>
  <section class="grid gap-4" aria-labelledby="como-funciona">
    <h2 id="como-funciona" class="text-[1.25rem] font-extrabold">Como funciona</h2>

    <div
      role="tablist"
      aria-labelledby="como-funciona"
      class="grid grid-cols-2 gap-1 rounded-placa border-2 border-linha bg-superficie p-1"
      @keydown="aoTeclar"
    >
      <button
        v-for="lado in LADOS"
        :id="`aba-${lado.id}`"
        :key="lado.id"
        ref="abas"
        type="button"
        role="tab"
        :aria-selected="ativo === lado.id"
        :aria-controls="`passos-${lado.id}`"
        :tabindex="ativo === lado.id ? 0 : -1"
        class="min-h-11 cursor-pointer rounded-[6px] px-2 font-bold whitespace-nowrap transition-colors duration-150"
        :class="ativo === lado.id ? 'bg-placa text-white' : 'text-placa-texto hover:bg-neblina'"
        @click="ativo = lado.id"
      >
        {{ lado.rotulo }}
      </button>
    </div>

    <div
      v-for="lado in LADOS"
      v-show="ativo === lado.id"
      :id="`passos-${lado.id}`"
      :key="lado.id"
      role="tabpanel"
      :aria-labelledby="`aba-${lado.id}`"
      tabindex="0"
    >
      <!-- É uma sequência de verdade, por isso os números -->
      <ol class="grid gap-4">
        <li v-for="(passo, indice) in lado.passos" :key="passo.titulo" class="flex gap-4">
          <span
            class="grid size-9 shrink-0 place-items-center rounded-full bg-ipe font-extrabold text-sobre-ipe tabular-nums"
            aria-hidden="true"
          >
            {{ indice + 1 }}
          </span>
          <span class="grid gap-0.5 pt-1">
            <span class="font-extrabold">{{ passo.titulo }}</span>
            <span class="text-apoio">{{ passo.texto }}</span>
          </span>
        </li>
      </ol>
    </div>
  </section>
</template>
