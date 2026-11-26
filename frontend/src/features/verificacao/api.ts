import { api } from '@/lib/api'

export interface SeloUniversitario {
  faculdadeId: number
  faculdadeNome: string
  faculdadeSigla: string | null
  curso: string
}

export interface FaculdadeComDominio {
  id: number
  nome: string
  sigla: string | null
}

export interface SolicitacaoVerificacao {
  emailInstitucional: string
  faculdadeId: number
  curso: string
}

export function listarFaculdadesComDominio(): Promise<FaculdadeComDominio[]> {
  return api<FaculdadeComDominio[]>('/verificacoes-universitarias/faculdades')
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
