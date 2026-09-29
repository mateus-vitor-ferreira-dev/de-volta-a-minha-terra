<script setup lang="ts">
import { nextTick, reactive, ref, useTemplateRef } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'

import BotaoPrincipal from '@/components/ui/BotaoPrincipal.vue'
import CampoTexto from '@/components/ui/CampoTexto.vue'
import { ErroDaApi } from '@/lib/api'

import CenaAnoitecer from '../componentes/CenaAnoitecer.vue'
import { useSessao } from '../composables/useSessao'

const sessao = useSessao()
const router = useRouter()
const route = useRoute()

const formulario = reactive({ email: '', senha: '' })
const errosDosCampos = reactive<{ email?: string; senha?: string }>({})
const aviso = ref('')
const mostrandoSenha = ref(false)
const entrando = ref(false)
const caixaDeAviso = useTemplateRef<HTMLElement>('caixaDeAviso')

function validar(): boolean {
  errosDosCampos.email = !formulario.email.trim()
    ? 'Informe o e-mail'
    : !/^\S+@\S+\.\S+$/.test(formulario.email.trim())
      ? 'Digite um e-mail válido, como nome@email.com'
      : undefined
  errosDosCampos.senha = formulario.senha ? undefined : 'Informe a senha'
  return !errosDosCampos.email && !errosDosCampos.senha
}

async function mostrarAviso(mensagem: string) {
  aviso.value = mensagem
  await nextTick()
  caixaDeAviso.value?.focus()
}

async function enviar() {
  aviso.value = ''
  if (!validar()) return

  entrando.value = true
  try {
    await sessao.entrar({ email: formulario.email.trim(), senha: formulario.senha })
    const destino = typeof route.query.voltarPara === 'string' ? route.query.voltarPara : '/'
    await router.push(destino.startsWith('/') ? destino : '/')
  } catch (erro) {
    if (!(erro instanceof ErroDaApi)) {
      await mostrarAviso('Não foi possível entrar agora. Confira sua conexão e tente de novo.')
    } else if (erro.codigo === 'CREDENCIAIS_INVALIDAS') {
      formulario.senha = ''
      await mostrarAviso('E-mail ou senha incorretos. Confira e tente de novo.')
    } else if (erro.codigo === 'DADOS_INVALIDOS') {
      errosDosCampos.email = erro.campos.email
      errosDosCampos.senha = erro.campos.senha
    } else {
      // CONTA_BLOQUEADA e os demais: a mensagem da API já diz o que fazer
      await mostrarAviso(erro.message)
    }
  } finally {
    entrando.value = false
  }
}
</script>

<template>
  <div class="min-h-dvh lg:grid lg:grid-cols-[minmax(0,1.15fr)_minmax(0,1fr)]">
    <CenaAnoitecer
      class="h-[40dvh] max-h-[26rem] min-h-64 lg:sticky lg:top-0 lg:h-dvh lg:max-h-none"
    />

    <main
      class="relative -mt-6 flex rounded-t-[1.75rem] bg-neblina px-5 pt-9 pb-12 sm:px-8 lg:mt-0 lg:items-center lg:rounded-none lg:px-12"
    >
      <div class="mx-auto grid w-full max-w-sm gap-8">
        <header class="grid gap-2">
          <h1 class="text-[2rem] leading-tight font-extrabold tracking-[-0.015em] text-balance">
            Entrar
          </h1>
          <p class="text-apoio">Ache a carona de volta para a sua cidade.</p>
        </header>

        <form class="grid gap-5" novalidate @submit.prevent="enviar">
          <div
            v-if="aviso"
            ref="caixaDeAviso"
            role="alert"
            tabindex="-1"
            class="rounded-placa border-2 border-erro/40 bg-erro/8 px-4 py-3 text-[0.9375rem] font-semibold text-erro"
          >
            {{ aviso }}
          </div>

          <CampoTexto
            v-model="formulario.email"
            rotulo="E-mail"
            :erro="errosDosCampos.email"
            type="email"
            name="email"
            autocomplete="email"
            inputmode="email"
            autocapitalize="none"
            spellcheck="false"
            required
          />

          <CampoTexto
            v-model="formulario.senha"
            rotulo="Senha"
            :erro="errosDosCampos.senha"
            :type="mostrandoSenha ? 'text' : 'password'"
            name="senha"
            autocomplete="current-password"
            required
          >
            <template #acao>
              <button
                type="button"
                class="grid size-11 cursor-pointer place-items-center rounded-placa text-apoio hover:text-tinta"
                :aria-label="mostrandoSenha ? 'Esconder senha' : 'Mostrar senha'"
                :aria-pressed="mostrandoSenha"
                @click="mostrandoSenha = !mostrandoSenha"
              >
                <svg
                  viewBox="0 0 24 24"
                  class="size-5"
                  fill="none"
                  stroke="currentColor"
                  stroke-width="2"
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  aria-hidden="true"
                >
                  <path d="M2 12s3.6-7 10-7 10 7 10 7-3.6 7-10 7S2 12 2 12Z" />
                  <circle cx="12" cy="12" r="3" />
                  <path v-if="mostrandoSenha" d="m3 3 18 18" />
                </svg>
              </button>
            </template>
          </CampoTexto>

          <BotaoPrincipal
            type="submit"
            class="mt-1 w-full"
            :carregando="entrando"
            texto-carregando="Entrando"
          >
            Entrar
          </BotaoPrincipal>
        </form>

        <p class="text-apoio">
          Ainda não tem conta?
          <RouterLink
            to="/cadastro"
            class="font-bold text-placa-texto underline decoration-2 underline-offset-4 hover:decoration-ipe"
          >
            Criar conta
          </RouterLink>
        </p>
      </div>
    </main>
  </div>
</template>
