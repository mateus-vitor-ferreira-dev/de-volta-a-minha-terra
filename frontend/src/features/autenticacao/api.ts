import { api } from '@/lib/api'

/** Chamadas de conta e sessão. Detalhes em rotas-api/sessoes.md e rotas-api/usuarios.md. */
export interface Usuario {
  id: number
  nome: string
  email: string
}

export interface EntrarEntrada {
  email: string
  senha: string
}

export function entrar(entrada: EntrarEntrada): Promise<Usuario> {
  return api<Usuario>('/sessoes', { method: 'POST', body: JSON.stringify(entrada) })
}

export function sair(): Promise<void> {
  return api<void>('/sessoes/atual', { method: 'DELETE' })
}

export function buscarUsuarioLogado(): Promise<Usuario> {
  return api<Usuario>('/usuarios/eu')
}
