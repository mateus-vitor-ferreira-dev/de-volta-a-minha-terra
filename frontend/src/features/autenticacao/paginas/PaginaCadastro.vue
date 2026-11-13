<script setup lang="ts">
import { computed, nextTick, reactive, ref, useTemplateRef } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'

import BotaoPrincipal from '@/components/ui/BotaoPrincipal.vue'
import CampoTexto from '@/components/ui/CampoTexto.vue'
import JanelaDoTextoLegal from '@/features/legal/componentes/JanelaDoTextoLegal.vue'
import { ErroDaApi } from '@/lib/api'

import AvisoDoFormulario from '../componentes/AvisoDoFormulario.vue'
import CampoSenha from '../componentes/CampoSenha.vue'
import LayoutConta from '../componentes/LayoutConta.vue'
import { useSessao } from '../composables/useSessao'
import {
  destinoDepoisDeEntrar,
  motivoDaConta,
  SENHA_MINIMO,
  validarEmail,
  validarSenhaNova,
} from '../validacao'

type Campo = 'nome' | 'email' | 'senha' | 'aceitouTermos'

const sessao = useSessao()
const router = useRouter()
const route = useRoute()

const formulario = reactive({ nome: '', email: '', senha: '', aceitouTermos: false })
const errosDosCampos = reactive<Partial<Record<Campo, string>>>({})
const aviso = ref('')
const criando = ref(false)
const caixaDeAviso = useTemplateRef<InstanceType<typeof AvisoDoFormulario>>('caixaDeAviso')
const formularioEl = useTemplateRef<HTMLFormElement>('formularioEl')
const janelaLegal = useTemplateRef<InstanceType<typeof JanelaDoTextoLegal>>('janelaLegal')

const SUBTITULOS = {
  anunciar: 'Leva um minuto. Depois você já anuncia a sua viagem.',
  reservar: 'Leva um minuto. Depois você já reserva a sua vaga.',
  geral: 'Para anunciar e reservar caronas de volta para casa.',
}
const subtitulo = computed(() => SUBTITULOS[motivoDaConta(route.query.voltarPara)])

const MENSAGEM_TERMOS = 'Para criar a conta, aceite os termos de uso e a política de privacidade'

function validar(): boolean {
  errosDosCampos.nome = formulario.nome.trim() ? undefined : 'Informe o seu nome'
  errosDosCampos.email = validarEmail(formulario.email)
  errosDosCampos.senha = validarSenhaNova(formulario.senha)
  errosDosCampos.aceitouTermos = formulario.aceitouTermos ? undefined : MENSAGEM_TERMOS
  return Object.values(errosDosCampos).every((erro) => !erro)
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

async function enviar() {
  aviso.value = ''
  if (!validar()) {
    await focarPrimeiroErro()
    return
  }

  criando.value = true
  try {
    await sessao.cadastrar({
      nome: formulario.nome.trim(),
      email: formulario.email.trim(),
      senha: formulario.senha,
      aceitouTermos: formulario.aceitouTermos,
    })
    await router.push(destinoDepoisDeEntrar(route.query.voltarPara))
  } catch (erro) {
    if (!(erro instanceof ErroDaApi)) {
      await mostrarAviso(
        'Não foi possível criar a conta agora. Confira sua conexão e tente de novo.',
      )
    } else if (erro.codigo === 'EMAIL_JA_CADASTRADO') {
      errosDosCampos.email =
        'Já existe uma conta com este e-mail. Entre com ela ou use outro e-mail'
      await focarPrimeiroErro()
    } else if (erro.codigo === 'DADOS_INVALIDOS') {
      errosDosCampos.nome = erro.campos.nome
      errosDosCampos.email = erro.campos.email
      errosDosCampos.senha = erro.campos.senha
      errosDosCampos.aceitouTermos = erro.campos.aceitouTermos
      await focarPrimeiroErro()
    } else {
      await mostrarAviso(erro.message)
    }
  } finally {
    criando.value = false
  }
}
</script>

<template>
  <LayoutConta sentido-do-carro="voltando" titulo="Criar conta" :subtitulo="subtitulo">
    <form ref="formularioEl" class="grid gap-5 deitado:gap-4" novalidate @submit.prevent="enviar">
      <AvisoDoFormulario v-if="aviso" ref="caixaDeAviso" :mensagem="aviso" />

      <CampoTexto
        v-model="formulario.nome"
        rotulo="Nome"
        :erro="errosDosCampos.nome"
        name="nome"
        autocomplete="name"
        autocapitalize="words"
        enterkeyhint="next"
        maxlength="120"
        required
      />

      <CampoTexto
        v-model="formulario.email"
        rotulo="E-mail"
        :erro="errosDosCampos.email"
        dica="Qualquer e-mail serve. O institucional você confirma depois, para ganhar o selo."
        type="email"
        name="email"
        autocomplete="email"
        inputmode="email"
        autocapitalize="none"
        spellcheck="false"
        enterkeyhint="next"
        maxlength="254"
        required
      />

      <CampoSenha
        v-model="formulario.senha"
        rotulo="Senha"
        :erro="errosDosCampos.senha"
        :dica="`Pelo menos ${SENHA_MINIMO} caracteres`"
        name="senha"
        autocomplete="new-password"
        enterkeyhint="done"
        maxlength="72"
        required
      />

      <div class="grid gap-1.5">
        <label class="flex min-h-11 cursor-pointer items-start gap-3 py-1">
          <input
            id="aceite-dos-termos"
            v-model="formulario.aceitouTermos"
            type="checkbox"
            name="aceitouTermos"
            class="mt-0.5 size-6 shrink-0 cursor-pointer accent-placa"
            :aria-invalid="errosDosCampos.aceitouTermos ? 'true' : undefined"
            :aria-describedby="errosDosCampos.aceitouTermos ? 'aceite-dos-termos-erro' : undefined"
          />
          <!-- Abrem numa janela por cima, para não perder o que já foi digitado -->
          <span class="text-[0.9375rem]">
            Li e aceito os
            <button
              type="button"
              class="cursor-pointer font-bold text-placa-texto underline decoration-2 underline-offset-4"
              @click.prevent="janelaLegal?.abrir('termos')"
            >
              termos de uso
            </button>
            e a
            <button
              type="button"
              class="cursor-pointer font-bold text-placa-texto underline decoration-2 underline-offset-4"
              @click.prevent="janelaLegal?.abrir('privacidade')"
            >
              política de privacidade</button
            >.
          </span>
        </label>
        <p
          v-if="errosDosCampos.aceitouTermos"
          id="aceite-dos-termos-erro"
          class="text-[0.9375rem] text-erro"
        >
          {{ errosDosCampos.aceitouTermos }}
        </p>
      </div>

      <BotaoPrincipal
        type="submit"
        class="mt-1 w-full"
        :carregando="criando"
        texto-carregando="Criando a conta"
      >
        Criar conta
      </BotaoPrincipal>
    </form>

    <p class="text-apoio">
      Já tem conta?
      <RouterLink :to="{ name: 'entrar', query: route.query }" class="link-de-texto">
        Entrar
      </RouterLink>
    </p>

    <JanelaDoTextoLegal ref="janelaLegal" />
  </LayoutConta>
</template>
