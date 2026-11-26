<script setup lang="ts">
/**
 * A rota como uma placa verde de rodovia, a mesma da marca: o destino em destaque, a origem em cima
 * e, se houver, a partida na faixa de baixo, em amarelo de ipê. O leitor de tela ouve "Lavras para
 * Guapé", na ordem em que a pessoa fala.
 */
withDefaults(
  defineProps<{
    origem: string
    destino: string
    /** Ex.: "Sexta, 23/10, às 17:30" */
    partida?: string
    /** Tag do nome da rota: h2 quando ela é o assunto da tela, p quando só acompanha */
    tag?: 'h2' | 'p'
    tamanho?: 'grande' | 'compacta'
    /** id do nome da rota, para uma seção apontar para ele com aria-labelledby */
    idDoNome?: string
  }>(),
  { tag: 'p', tamanho: 'grande', partida: undefined, idDoNome: undefined },
)
</script>

<template>
  <div
    class="placa-da-rota grid rounded-cartao bg-placa text-white"
    :class="tamanho === 'grande' ? 'gap-3 p-5 pb-4' : 'gap-2 p-4 pb-3'"
  >
    <component :is="tag" class="grid gap-0.5" :id="idDoNome">
      <span
        class="flex items-center gap-2 font-semibold text-white/80"
        :class="tamanho === 'grande' ? 'text-[1rem]' : 'text-[0.9375rem]'"
      >
        <span class="break-words">{{ origem }}</span>
        <span class="sr-only">para</span>
      </span>
      <span class="flex items-start gap-2.5">
        <!-- A seta que sobe e vira, como nas placas de direção e no símbolo da marca -->
        <svg
          viewBox="0 0 24 24"
          class="shrink-0"
          :class="tamanho === 'grande' ? 'mt-1 size-7' : 'mt-0.5 size-6'"
          fill="none"
          stroke="currentColor"
          stroke-width="2.75"
          stroke-linecap="round"
          stroke-linejoin="round"
          aria-hidden="true"
        >
          <path d="M6 21V12a5 5 0 0 1 5-5h8" />
          <path d="m15 3 4 4-4 4" />
        </svg>
        <span
          class="leading-[1.1] font-extrabold tracking-[-0.01em] text-balance break-words"
          :class="tamanho === 'grande' ? 'text-[1.875rem]' : 'text-[1.4375rem]'"
        >
          {{ destino }}
        </span>
      </span>
    </component>
    <p
      v-if="partida"
      class="border-t-2 border-white/25 pt-2.5 font-bold text-ipe-na-placa"
      :class="tamanho === 'grande' ? 'text-[1.0625rem]' : 'text-[1rem]'"
    >
      {{ partida }}
    </p>
  </div>
</template>

<style scoped>
/* A borda branca por dentro, como no botão principal e nas placas de estrada */
.placa-da-rota {
  box-shadow:
    inset 0 0 0 3px var(--placa),
    inset 0 0 0 5px rgb(255 255 255 / 0.9);
}
</style>
