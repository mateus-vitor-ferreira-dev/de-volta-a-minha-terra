import { defineStore } from 'pinia'
import { ref } from 'vue'

import { ErroDaApi } from '@/lib/api'

import {
  buscarUsuarioLogado,
  cadastrar as cadastrarNaApi,
  entrar as entrarNaApi,
  sair as sairNaApi,
  type CadastrarEntrada,
  type EntrarEntrada,
  type Usuario,
} from '../api'

/** Quem está logado. A sessão mora no cookie HttpOnly; aqui fica só o usuário para as telas. */
export const useSessao = defineStore('sessao', () => {
  const usuario = ref<Usuario | null>(null)
  /** Já se sabe se há sessão: até lá, o início não mostra a versão de visitante a quem entrou */
  const verificada = ref(false)

  async function entrar(entrada: EntrarEntrada) {
    usuario.value = await entrarNaApi(entrada)
  }

  async function cadastrar(entrada: CadastrarEntrada) {
    usuario.value = await cadastrarNaApi(entrada)
  }

  async function sair() {
    await sairNaApi()
    usuario.value = null
  }

  /** Ao abrir o app: descobre se o cookie de sessão ainda vale. */
  async function carregar() {
    try {
      usuario.value = await buscarUsuarioLogado()
    } catch (erro) {
      if (erro instanceof ErroDaApi && erro.status === 401) usuario.value = null
      else throw erro
    } finally {
      verificada.value = true
    }
  }

  return { usuario, verificada, entrar, cadastrar, sair, carregar }
})
