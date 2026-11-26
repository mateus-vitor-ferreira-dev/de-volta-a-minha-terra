import type { Viagem } from '@/features/viagens/api'
import { api } from '@/lib/api'
import type { SeloUniversitario } from '@/features/verificacao/api'

export type StatusReserva = 'CONFIRMADA' | 'CANCELADA' | 'REMOVIDA'

/** Quem reservou, como o motorista vê. `whatsapp` é `null` se a reserva não está confirmada. */
export interface Passageiro {
  id: number
  nome: string
  fotoUrl: string | null
  whatsapp: string | null
  verificacaoUniversitaria: SeloUniversitario | null
}

/**
 * Como pagar e falar com o motorista. `chavePix` é `null` na carona gratuita; os dois podem
 * vir `null` se o motorista apagou o dado do perfil depois de anunciar.
 */
export interface ContatoDoMotorista {
  whatsapp: string | null
  chavePix: string | null
}

/**
 * Reserva de vagas, com o que as duas pessoas precisam para combinar a viagem. Detalhes em
 * rotas-api/reservas/.
 */
export interface Reserva {
  id: number
  vagas: number
  status: StatusReserva
  /** Vagas × valor por passageiro; 0 na carona gratuita */
  valorTotalCentavos: number
  criadoEm: string
  passageiro: Passageiro
  /** `null` quando a reserva não está mais confirmada: quem saiu da viagem perde o contato */
  contatoDoMotorista: ContatoDoMotorista | null
  viagem: Viagem
}

/** Um passageiro confirmado na lista que o motorista vê da própria viagem. */
export interface PassageiroDaViagem {
  reservaId: number
  vagas: number
  passageiro: Passageiro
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

/** Passageiros confirmados da viagem, com WhatsApp. Só o motorista dela; para os outros, 404. */
export function listarPassageiros(viagemId: number): Promise<PassageiroDaViagem[]> {
  return api<PassageiroDaViagem[]>(`/viagens/${viagemId}/passageiros`)
}

/** As reservas de quem está logado em viagens que ainda não partiram, inclusive as canceladas. */
export function listarMinhasReservas(): Promise<Reserva[]> {
  return api<Reserva[]>('/usuarios/eu/reservas')
}

/** O passageiro desiste da reserva; as vagas voltam para a viagem. Devolve a reserva cancelada. */
export function cancelarReserva(id: number): Promise<Reserva> {
  return api<Reserva>(`/reservas/${id}/cancelamento`, { method: 'POST' })
}

/** O motorista tira o passageiro da viagem; ele não pode reservar de novo. */
export function removerPassageiro(viagemId: number, reservaId: number): Promise<void> {
  return api<void>(`/viagens/${viagemId}/reservas/${reservaId}`, { method: 'DELETE' })
}
