<script setup lang="ts">
import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'

/**
 * Moldura dos textos longos (termos e privacidade): linhas curtas para ler no celular, títulos de
 * seção em ordem e o aviso de que o app é um projeto acadêmico em teste.
 */
defineProps<{
  titulo: string
  versao: string
}>()
</script>

<template>
  <div class="min-h-dvh bg-neblina">
    <CabecalhoDaTela :titulo="titulo" :voltar-para="{ name: 'inicio' }" />

    <main class="mx-auto w-full max-w-prose px-4 pt-6 pb-[max(3rem,env(safe-area-inset-bottom))]">
      <article
        class="grid gap-4 [&_a]:font-bold [&_a]:text-placa-texto [&_a]:underline [&_a]:decoration-2 [&_a]:underline-offset-4 [&_h2]:mt-4 [&_h2]:text-[1.25rem] [&_h2]:leading-tight [&_h2]:font-extrabold [&_li]:ml-5 [&_li]:list-disc [&_li]:pl-1 [&_ul]:grid [&_ul]:gap-2"
      >
        <p
          class="rounded-placa border-2 border-ipe bg-ipe/15 px-4 py-3 text-[0.9375rem] font-semibold"
        >
          O De volta à minha terra é um projeto acadêmico em fase de testes, feito por estudantes da
          UFLA na disciplina de Empreendedorismo em Sistemas de Informação. Ainda não é uma empresa
          constituída.
        </p>
        <p class="text-[0.9375rem] text-apoio">{{ versao }}</p>
        <slot />
      </article>
    </main>
  </div>
</template>
