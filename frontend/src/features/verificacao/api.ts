import { api } from '@/lib/api'

export interface SeloUniversitario {
  faculdadeId: number
  faculdadeNome: string
  faculdadeSigla: string | null
  curso: string
}

export interface FaculdadeResumo {
  id: number
  nome: string
  sigla: string | null
}

/** A API devolve no máximo 50 faculdades por busca. */
export const LIMITE_BUSCA_FACULDADE = 50

/** "Universidade Federal de Lavras (UFLA)" ou só o nome quando não há sigla. */
export function formatarFaculdade(faculdade: FaculdadeResumo): string {
  return faculdade.sigla ? `${faculdade.nome} (${faculdade.sigla})` : faculdade.nome
}

export interface SolicitacaoVerificacao {
  emailInstitucional: string
  faculdadeId: number
  curso: string
}

/** Sem busca, sugere as faculdades com domínio cadastrado; com busca, procura entre todas. */
export function buscarFaculdades(busca = ''): Promise<FaculdadeResumo[]> {
  const parametros = busca.trim() ? `?${new URLSearchParams({ busca: busca.trim() })}` : ''
  return api<FaculdadeResumo[]>(`/verificacoes-universitarias/faculdades${parametros}`)
}

export function solicitarVerificacao(
  entrada: SolicitacaoVerificacao,
): Promise<{ mensagem: string }> {
  return api<{ mensagem: string }>('/verificacoes-universitarias', {
    method: 'POST',
    body: JSON.stringify(entrada),
  })
}

export function confirmarVerificacao(token: string): Promise<SeloUniversitario> {
  return api<SeloUniversitario>('/verificacoes-universitarias/confirmacao', {
    method: 'POST',
    body: JSON.stringify({ token }),
  })
}
