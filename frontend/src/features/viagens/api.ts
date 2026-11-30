import { api } from '@/lib/api'
import type { CidadeResumo } from '@/lib/cidades'
import type { SeloUniversitario } from '@/features/verificacao/api'

export type StatusViagem = 'PUBLICADA' | 'CANCELADA' | 'CONCLUIDA'
export type TipoConfirmacao = 'IMEDIATA' | 'APROVACAO'
export type FrequenciaRecorrencia = 'SEMANAL' | 'QUINZENAL'
export type StatusViagemRecorrente = 'ATIVA' | 'ENCERRADA'
export type StatusVagaCativa = 'ATIVA' | 'CANCELADA'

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
  /** Tempo médio de resposta em minutos; `null` quando motorista novo sem histórico */
  tempoMedioRespostaMinutos?: number | null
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
  /** true = ponto fixo; false = combinável com o motorista */
  pontoDeEncontroFixo?: boolean
  tipoConfirmacao?: TipoConfirmacao
  veiculoModelo?: string | null
  veiculoCor?: string | null
  veiculoPlaca?: string | null
  status: StatusViagem
  motorista: Motorista
  viagemRecorrenteId?: number | null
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
  pontoDeEncontroFixo?: boolean
  veiculoModelo?: string | null
  veiculoCor?: string | null
  veiculoPlaca?: string | null
  salvarVeiculoNoPerfil?: boolean
}

export interface ViagemRecorrente {
  id: number
  motorista: Motorista
  origem: CidadeResumo
  destino: CidadeResumo
  diaDaSemana: number
  /** Primeira data das ocorrências, "AAAA-MM-DD" */
  dataInicio: string
  horarioSaida: string
  frequencia: FrequenciaRecorrencia
  vagasTotal: number
  temDivisaoDeCustos: boolean
  precoCentavos: number
  pontoDeEncontro: string | null
  pontoDeEncontroFixo?: boolean
  veiculoModelo?: string | null
  veiculoCor?: string | null
  veiculoPlaca?: string | null
  status: StatusViagemRecorrente
  criadoEm: string
}

export interface AnunciarViagemRecorrenteEntrada {
  origemCidadeId: number
  destinoCidadeId: number
  diaDaSemana: number
  /** Primeira viagem, "AAAA-MM-DD": as ocorrências começam nela */
  dataInicio: string
  horarioSaida: string
  frequencia: FrequenciaRecorrencia
  vagasTotal: number
  temDivisaoDeCustos: boolean
  precoCentavos: number | null
  pontoDeEncontro: string
  pontoDeEncontroFixo?: boolean
  veiculoModelo?: string | null
  veiculoCor?: string | null
  veiculoPlaca?: string | null
  salvarVeiculoNoPerfil?: boolean
}

export interface VagaCativa {
  id: number
  viagemRecorrenteId: number
  passageiroId: number
  passageiroNome: string
  vagas: number
  status: StatusVagaCativa
  origem: CidadeResumo
  destino: CidadeResumo
  diaDaSemana: number
  horarioSaida: string
  frequencia: FrequenciaRecorrencia
  pontoDeEncontro: string | null
  criadoEm: string
}

export interface FixarVagaCativaEntrada {
  vagas?: number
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

/* --- Viagem Recorrente (RF04) e Vaga Cativa (RF14) --- */

export function anunciarViagemRecorrente(
  entrada: AnunciarViagemRecorrenteEntrada,
): Promise<ViagemRecorrente> {
  return api<ViagemRecorrente>('/viagens-recorrentes', {
    method: 'POST',
    body: JSON.stringify(entrada),
  })
}

export function listarMinhasViagensRecorrentes(): Promise<ViagemRecorrente[]> {
  return api<ViagemRecorrente[]>('/viagens-recorrentes/minhas')
}

export function buscarViagemRecorrente(id: number | string): Promise<ViagemRecorrente> {
  return api<ViagemRecorrente>(`/viagens-recorrentes/${encodeURIComponent(id)}`)
}

export function encerrarViagemRecorrente(id: number | string): Promise<ViagemRecorrente> {
  return api<ViagemRecorrente>(`/viagens-recorrentes/${encodeURIComponent(id)}/encerramento`, {
    method: 'POST',
  })
}

export function fixarVagaCativa(
  viagemRecorrenteId: number | string,
  vagas = 1,
): Promise<VagaCativa> {
  return api<VagaCativa>(
    `/viagens-recorrentes/${encodeURIComponent(viagemRecorrenteId)}/vagas-cativas`,
    {
      method: 'POST',
      body: JSON.stringify({ vagas }),
    },
  )
}

export function listarMinhasVagasCativas(): Promise<VagaCativa[]> {
  return api<VagaCativa[]>('/viagens-recorrentes/vagas-cativas/minhas')
}

export function cancelarVagaCativa(id: number | string): Promise<VagaCativa> {
  return api<VagaCativa>(
    `/viagens-recorrentes/vagas-cativas/${encodeURIComponent(id)}/cancelamento`,
    { method: 'POST' },
  )
}
