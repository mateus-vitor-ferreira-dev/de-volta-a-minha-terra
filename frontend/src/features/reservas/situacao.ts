import type { Reserva } from './api'

/** A situação da reserva em palavras, para o passageiro saber o que aconteceu sem depender da cor. */
export function descreverSituacao(reserva: Pick<Reserva, 'status' | 'viagem'>): string {
  if (reserva.status === 'REMOVIDA') return 'O motorista tirou você desta viagem'
  if (reserva.status === 'CANCELADA') {
    return reserva.viagem.status === 'CANCELADA'
      ? 'O motorista cancelou esta viagem'
      : 'Você cancelou esta reserva'
  }
  return 'Vaga garantida'
}

/** Ainda dá para desistir: a reserva está confirmada e a viagem não partiu nem foi cancelada. */
export function podeCancelar(
  reserva: Pick<Reserva, 'status' | 'viagem'>,
  agora = new Date(),
): boolean {
  return (
    reserva.status === 'CONFIRMADA' &&
    reserva.viagem.status === 'PUBLICADA' &&
    new Date(reserva.viagem.partidaEm) > agora
  )
}
