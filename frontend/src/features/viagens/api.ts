import { api } from '@/lib/api'
import type { CidadeResumo } from '@/lib/cidades'

/** Chamadas de viagens. Detalhes em rotas-api/viagens/. */
export interface Viagem {
  id: number
  origem: CidadeResumo
  destino: CidadeResumo
  /** Instante da partida em UTC (ISO 8601) */
  partidaEm: string
  vagasTotal: number
  temDivisaoDeCustos: boolean
  /** Valor por passageiro; 0 quando não há divisão de custos */
  precoCentavos: number
}

export interface AnunciarViagemEntrada {
  origemCidadeId: number
  destinoCidadeId: number
  /** "2026-10-16", no horário de Brasília */
  data: string
  /** "17:00", no horário de Brasília */
  hora: string
  vagasTotal: number
  temDivisaoDeCustos: boolean
  precoCentavos: number | null
}

export function anunciarViagem(entrada: AnunciarViagemEntrada): Promise<Viagem> {
  return api<Viagem>('/viagens', { method: 'POST', body: JSON.stringify(entrada) })
}

export function buscarViagem(id: number | string): Promise<Viagem> {
  return api<Viagem>(`/viagens/${encodeURIComponent(id)}`)
}

export function listarMinhasViagens(): Promise<Viagem[]> {
  return api<Viagem[]>('/viagens/minhas')
}
