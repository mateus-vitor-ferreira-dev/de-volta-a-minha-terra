import type { Viagem } from '@/features/viagens/api'
import { api } from '@/lib/api'

export type StatusReserva = 'CONFIRMADA' | 'CANCELADA' | 'REMOVIDA'

/**
 * Reserva de vagas (RF07). Detalhes em rotas-api/reservas/. A viagem vem como nos detalhes, sem
 * WhatsApp nem Pix: os contatos entram com o RF08 (#14).
 */
export interface Reserva {
  id: number
  vagas: number
  status: StatusReserva
  /** Vagas × valor por passageiro; 0 na carona gratuita */
  valorTotalCentavos: number
  criadoEm: string
  passageiroId: number
  viagem: Viagem
}

/** Reserva confirmada na hora (RN06). 409 SEM_VAGAS quando outra pessoa levou as vagas antes. */
export function reservarVagas(viagemId: number, vagas: number): Promise<Reserva> {
  return api<Reserva>(`/viagens/${viagemId}/reservas`, {
    method: 'POST',
    body: JSON.stringify({ vagas }),
  })
}

export function buscarReserva(id: number | string): Promise<Reserva> {
  return api<Reserva>(`/reservas/${encodeURIComponent(id)}`)
}

/** A reserva confirmada de quem está logado nesta viagem; `undefined` quando não reservou (204). */
export function buscarMinhaReserva(viagemId: number): Promise<Reserva | undefined> {
  return api<Reserva | undefined>(`/viagens/${viagemId}/reservas/minha`)
}
