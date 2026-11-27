import { api } from '@/lib/api'
import type { CidadeResumo } from '@/lib/cidades'

export type PapelAvaliado = 'MOTORISTA' | 'PASSAGEIRO'

export interface Avaliacao {
  id: number
  viagemId: number
  avaliadorId: number
  avaliadorNome: string
  avaliadorFotoUrl: string | null
  avaliadoId: number
  avaliadoNome: string
  nota: number
  comentario: string | null
  criadoEm: string
}

export interface AvaliacaoPendente {
  viagemId: number
  origem: CidadeResumo
  destino: CidadeResumo
  partidaEm: string
  avaliadoId: number
  avaliadoNome: string
  avaliadoFotoUrl: string | null
  papelAvaliado: PapelAvaliado
}

export interface AvaliacoesDoUsuario {
  usuarioId: number
  media: number | null
  total: number
  avaliacoes: Avaliacao[]
}

export interface CriarAvaliacaoEntrada {
  avaliadoId: number
  nota: number
  comentario?: string
}

export const COMENTARIO_MAXIMO = 500

export function listarAvaliacoesPendentes(): Promise<AvaliacaoPendente[]> {
  return api<AvaliacaoPendente[]>('/avaliacoes/pendentes')
}

export function listarMinhasAvaliacoesRecebidas(): Promise<AvaliacoesDoUsuario> {
  return api<AvaliacoesDoUsuario>('/usuarios/eu/avaliacoes')
}

export function criarAvaliacao(
  viagemId: number | string,
  entrada: CriarAvaliacaoEntrada,
): Promise<Avaliacao> {
  return api<Avaliacao>(`/viagens/${encodeURIComponent(viagemId)}/avaliacoes`, {
    method: 'POST',
    body: JSON.stringify(entrada),
  })
}

export function formatarMedia(media: number): string {
  return media.toFixed(1).replace('.', ',')
}
