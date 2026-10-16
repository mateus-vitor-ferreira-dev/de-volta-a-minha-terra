<script setup lang="ts">
import { ref, useTemplateRef } from 'vue'
import { RouterLink, useRouter } from 'vue-router'

import CampoTexto from '@/components/ui/CampoTexto.vue'
import ConfirmarAcao from '@/components/ui/ConfirmarAcao.vue'
import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import { useSessao } from '@/features/autenticacao/composables/useSessao'
import { ErroDaApi } from '@/lib/api'

import { excluirConta } from '../api'

/**
 * Sair e excluir a conta, no fim do perfil e longe do "Salvar". A exclusão pede a senha, porque não
 * há como desfazer, e leva a uma tela que confirma o que aconteceu com os dados.
 */
const sessao = useSessao()
const router = useRouter()

const saindo = ref(false)
const erroAoSair = ref('')

async function sair() {
  saindo.value = true
  erroAoSair.value = ''
  try {
    await sessao.sair()
    await router.push({ name: 'inicio' })
  } catch {
    erroAoSair.value = 'Não foi possível sair agora. Confira sua conexão e tente de novo.'
  } finally {
    saindo.value = false
  }
}

const confirmacao = useTemplateRef<InstanceType<typeof ConfirmarAcao>>('confirmacao')
const senha = ref('')
const erroDaSenha = ref('')
const excluindo = ref(false)

function pedirParaExcluir() {
  senha.value = ''
  erroDaSenha.value = ''
  confirmacao.value?.abrir()
}

async function excluir() {
  if (!senha.value) {
    erroDaSenha.value = 'Digite sua senha para confirmar'
    return
  }
  excluindo.value = true
  erroDaSenha.value = ''
  try {
    await excluirConta(senha.value)
    sessao.usuario = null
    confirmacao.value?.fechar()
    await router.replace({ name: 'conta-excluida' })
  } catch (falha) {
    erroDaSenha.value =
      falha instanceof ErroDaApi
        ? (falha.campos.senha ?? falha.message)
        : 'Não foi possível excluir agora. Confira sua conexão e tente de novo.'
  } finally {
    excluindo.value = false
  }
}
</script>

<template>
  <section class="mt-10 grid gap-4 border-t border-linha pt-6" aria-labelledby="titulo-sua-conta">
    <h2 id="titulo-sua-conta" class="text-[1.125rem] font-extrabold">Sua conta</h2>

    <AvisoDoFormulario v-if="erroAoSair" :mensagem="erroAoSair" />
    <button type="button" class="botao-secundario" :disabled="saindo" @click="sair">
      {{ saindo ? 'Saindo…' : 'Sair da conta' }}
    </button>

    <p class="pt-4 text-[0.9375rem] text-apoio">
      Excluir a conta apaga seus dados pessoais e cancela as viagens e reservas que ainda não
      aconteceram. Veja os detalhes na
      <RouterLink
        :to="{ name: 'privacidade' }"
        class="font-bold text-placa-texto underline decoration-2 underline-offset-4"
        >política de privacidade</RouterLink
      >.
    </p>
    <button type="button" class="botao-perigo-contorno" @click="pedirParaExcluir">
      Excluir minha conta
    </button>

    <ConfirmarAcao
      ref="confirmacao"
      titulo="Excluir sua conta?"
      texto="Seus dados pessoais são apagados e suas próximas viagens e reservas são canceladas. Não dá para desfazer."
      rotulo-confirmar="Excluir minha conta"
      :executando="excluindo"
      @confirmar="excluir"
    >
      <CampoTexto
        v-model="senha"
        rotulo="Sua senha"
        type="password"
        name="senha"
        autocomplete="current-password"
        autofocus
        :erro="erroDaSenha"
      />
    </ConfirmarAcao>
  </section>
</template>
