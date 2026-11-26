<script setup lang="ts">
import { computed, nextTick, reactive, ref, useTemplateRef } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'

import BotaoPrincipal from '@/components/ui/BotaoPrincipal.vue'
import CampoTexto from '@/components/ui/CampoTexto.vue'
import { ErroDaApi } from '@/lib/api'

import AvisoDoFormulario from '../componentes/AvisoDoFormulario.vue'
import CampoSenha from '../componentes/CampoSenha.vue'
import LayoutConta from '../componentes/LayoutConta.vue'
import { useSessao } from '../composables/useSessao'
import { destinoDepoisDeEntrar, motivoDaConta, validarEmail } from '../validacao'

const sessao = useSessao()
const router = useRouter()
const route = useRoute()

const SUBTITULOS = {
  anunciar: 'Entre para anunciar a sua viagem.',
  reservar: 'Entre para reservar a sua vaga.',
  geral: 'Ache a carona de volta para a sua cidade.',
}
const subtitulo = computed(() => SUBTITULOS[motivoDaConta(route.query.voltarPara)])

const formulario = reactive({ email: '', senha: '' })
const errosDosCampos = reactive<{ email?: string; senha?: string }>({})
const aviso = ref('')
const entrando = ref(false)
const caixaDeAviso = useTemplateRef<InstanceType<typeof AvisoDoFormulario>>('caixaDeAviso')
const formularioEl = useTemplateRef<HTMLFormElement>('formularioEl')

function validar(): boolean {
  errosDosCampos.email = validarEmail(formulario.email)
  errosDosCampos.senha = formulario.senha ? undefined : 'Informe a senha'
  return !errosDosCampos.email && !errosDosCampos.senha
}

/** Leva o foco ao primeiro campo com erro, para o leitor de tela anunciar a mensagem dele. */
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

  entrando.value = true
  try {
    await sessao.entrar({ email: formulario.email.trim(), senha: formulario.senha })
    await router.push(destinoDepoisDeEntrar(route.query.voltarPara))
  } catch (erro) {
    if (!(erro instanceof ErroDaApi)) {
      await mostrarAviso('Não foi possível entrar agora. Confira sua conexão e tente de novo.')
    } else if (erro.codigo === 'CREDENCIAIS_INVALIDAS') {
      formulario.senha = ''
      await mostrarAviso('E-mail ou senha incorretos. Confira e tente de novo.')
    } else if (erro.codigo === 'DADOS_INVALIDOS') {
      errosDosCampos.email = erro.campos.email
      errosDosCampos.senha = erro.campos.senha
      await focarPrimeiroErro()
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
  <LayoutConta titulo="Entrar" :subtitulo="subtitulo">
    <form ref="formularioEl" class="grid gap-5 deitado:gap-4" novalidate @submit.prevent="enviar">
      <AvisoDoFormulario v-if="aviso" ref="caixaDeAviso" :mensagem="aviso" />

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
        enterkeyhint="next"
        required
      />

      <CampoSenha
        v-model="formulario.senha"
        rotulo="Senha"
        :erro="errosDosCampos.senha"
        name="senha"
        autocomplete="current-password"
        enterkeyhint="go"
        required
      />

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
      <RouterLink :to="{ name: 'cadastro', query: route.query }" class="link-de-texto">
        Criar conta
      </RouterLink>
    </p>
  </LayoutConta>
</template>
