import { api } from '@/lib/api'
import type { CidadeResumo } from '@/lib/cidades'
import type { SeloUniversitario } from '@/features/verificacao/api'

export type StatusViagem = 'PUBLICADA' | 'CANCELADA' | 'CONCLUIDA'

/**
 * O que qualquer pessoa vê de quem leva (RF06). Campo que o motorista não preencheu vem `null`.
 * Nunca traz WhatsApp nem Pix: esses só aparecem depois da reserva (RN07).
 */
export interface Motorista {
  id: number
  nome: string
  fotoUrl: string | null
  curso: string | null
  cidadeNatal: CidadeResumo | null
  verificacaoUniversitaria: SeloUniversitario | null
}

/** Chamadas de viagens. Detalhes em rotas-api/viagens/. */
export interface Viagem {
  id: number
  origem: CidadeResumo
  destino: CidadeResumo
  /** Instante da partida em UTC (ISO 8601) */
  partidaEm: string
  vagasTotal: number
  /** Calculadas pela API a partir das reservas */
  vagasLivres: number
  temDivisaoDeCustos: boolean
  /** Valor por passageiro; 0 quando não há divisão de custos */
  precoCentavos: number
  /** Lugar público onde o motorista pega os passageiros; null nas viagens anteriores ao campo */
  pontoDeEncontro: string | null
  status: StatusViagem
  motorista: Motorista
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
  pontoDeEncontro: string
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

/** O motorista cancela a viagem: ela sai da busca e as reservas dela são canceladas. */
export function cancelarViagem(id: number): Promise<Viagem> {
  return api<Viagem>(`/viagens/${id}/cancelamento`, { method: 'POST' })
}
