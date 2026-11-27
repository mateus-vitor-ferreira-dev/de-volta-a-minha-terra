import { shallowRef } from 'vue'
import type { LocationQuery } from 'vue-router'

import { api } from '@/lib/api'
import type { CidadeResumo } from '@/lib/cidades'
import type { SeloUniversitario } from '@/features/verificacao/api'

import type { TipoConfirmacao } from './api'

/** Busca de viagens por rota e data (RF05). Detalhes em rotas-api/viagens/. */

/** Viagem na lista de resultados. Sem WhatsApp nem Pix do motorista (RN07). */
export interface ViagemEncontrada {
  id: number
  origem: CidadeResumo
  destino: CidadeResumo
  /** Instante da partida em UTC (ISO 8601) */
  partidaEm: string
  vagasLivres: number
  temDivisaoDeCustos: boolean
  /** Valor por passageiro; 0 quando não há divisão de custos */
  precoCentavos: number
  /** Nulo nas viagens anunciadas antes de o campo existir */
  pontoDeEncontro: string | null
  /** true = ponto fixo; false = combinável com o motorista */
  pontoDeEncontroFixo?: boolean
  tipoConfirmacao?: TipoConfirmacao
  nomeDoMotorista: string
  /** Curso e cidade natal: para escolher por afinidade sem abrir cada viagem */
  cursoDoMotorista: string | null
  cidadeNatalDoMotorista: CidadeResumo | null
  verificacaoUniversitariaDoMotorista: SeloUniversitario | null
  tempoMedioRespostaMinutos?: number | null
  motoristaId: number
}

/**
 * `noDia`: viagens com vaga na data pedida. Só quando ela vem vazia, `datasProximas` traz as da
 * mesma rota de até 2 dias antes e depois. As duas vazias: nada encontrado.
 */
export interface ResultadoDaBusca {
  origem: CidadeResumo
  destino: CidadeResumo
  /** "2026-10-16", no horário de Brasília */
  data: string
  soDaMinhaFaculdade: boolean
  noDia: ViagemEncontrada[]
  datasProximas: ViagemEncontrada[]
}

/** O que vai na URL dos resultados, para o link ser compartilhável e o voltar funcionar. */
export interface ParametrosDaBusca {
  origem: number
  destino: number
  /** "2026-10-16", no horário de Brasília */
  data: string
  soDaMinhaFaculdade?: boolean
}

export function buscarViagens(busca: ParametrosDaBusca): Promise<ResultadoDaBusca> {
  const query = new URLSearchParams({
    origem: String(busca.origem),
    destino: String(busca.destino),
    data: busca.data,
  })
  if (busca.soDaMinhaFaculdade) query.set('soDaMinhaFaculdade', 'true')
  return api<ResultadoDaBusca>(`/viagens?${query}`)
}

/** A query da página de resultados no formato da rota (`?origem=...&destino=...&data=...`). */
export function paraQuery(busca: ParametrosDaBusca): Record<string, string> {
  return {
    origem: String(busca.origem),
    destino: String(busca.destino),
    data: busca.data,
    ...(busca.soDaMinhaFaculdade ? { soDaMinhaFaculdade: 'true' } : {}),
  }
}

/** Lê a busca da URL. Devolve null se falta algum parâmetro ou ele não tem o formato certo. */
export function lerBuscaDaQuery(query: LocationQuery): ParametrosDaBusca | null {
  const texto = (valor: unknown) => (typeof valor === 'string' ? valor : '')
  const origem = Number(texto(query.origem))
  const destino = Number(texto(query.destino))
  const data = texto(query.data)
  if (!Number.isInteger(origem) || origem <= 0) return null
  if (!Number.isInteger(destino) || destino <= 0) return null
  if (!/^\d{4}-\d{2}-\d{2}$/.test(data)) return null
  return {
    origem,
    destino,
    data,
    ...(texto(query.soDaMinhaFaculdade) === 'true' ? { soDaMinhaFaculdade: true } : {}),
  }
}

export interface FormularioDeBusca {
  origem: CidadeResumo | null
  destino: CidadeResumo | null
  /** "2026-10-16", do input de data */
  data: string
  soDaMinhaFaculdade?: boolean
}

/** Os mesmos nomes dos parâmetros da API, para os erros do servidor caírem no campo certo. */
export type ErrosDaBusca = Partial<Record<keyof FormularioDeBusca, string>>

/** O servidor revalida tudo; aqui é só para avisar antes. `hoje` é a data de hoje em Brasília. */
export function validarBusca(formulario: FormularioDeBusca, hoje: string): ErrosDaBusca {
  const erros: ErrosDaBusca = {}
  if (!formulario.origem) erros.origem = 'Escolha a cidade de origem na lista'
  if (!formulario.destino) erros.destino = 'Escolha a cidade de destino na lista'
  else if (formulario.origem?.id === formulario.destino.id) {
    erros.destino = 'O destino precisa ser diferente da origem'
  }
  if (!formulario.data) erros.data = 'Informe a data'
  else if (formulario.data < hoje) erros.data = 'Escolha uma data a partir de hoje'
  return erros
}

/**
 * A última busca feita nesta visita, para "Mudar a busca" abrir o formulário já preenchido.
 * Fica só na memória: recarregar a página começa do zero.
 */
export const ultimaBusca = shallowRef<FormularioDeBusca | null>(null)
