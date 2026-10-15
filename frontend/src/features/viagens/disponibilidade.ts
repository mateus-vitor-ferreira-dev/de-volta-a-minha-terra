import type { Viagem } from './api'

/**
 * Se ainda dá para reservar a viagem. Quem confere de verdade é a API, na hora da reserva (#13);
 * aqui é só para a tela avisar antes e esconder o botão.
 */
export type Disponibilidade = 'disponivel' | 'lotada' | 'cancelada' | 'encerrada'

export function verificarDisponibilidade(
  viagem: Pick<Viagem, 'status' | 'partidaEm' | 'vagasLivres'>,
  agora: Date = new Date(),
): Disponibilidade {
  if (viagem.status === 'CANCELADA') return 'cancelada'
  if (viagem.status === 'CONCLUIDA' || new Date(viagem.partidaEm) <= agora) return 'encerrada'
  if (viagem.vagasLivres <= 0) return 'lotada'
  return 'disponivel'
}
