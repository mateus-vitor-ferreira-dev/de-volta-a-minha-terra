import type { Reserva } from '@/features/reservas/api'
import type { Viagem } from '@/features/viagens/api'

/**
 * A viagem que vem primeiro para quem está logado, como passageiro ou como motorista. O início
 * mostra ela no topo: quem já reservou abre o app para ver o ponto de encontro e o horário.
 */
export type ProximaViagem =
  { papel: 'passageiro'; reserva: Reserva; viagem: Viagem } | { papel: 'motorista'; viagem: Viagem }

/**
 * A partida mais próxima entre as reservas confirmadas e as viagens publicadas. As duas listas
 * já vêm da API só com o que ainda não partiu; canceladas e removidas ficam de fora aqui.
 */
export function escolherProximaViagem(
  reservas: Reserva[],
  viagens: Viagem[],
): ProximaViagem | null {
  const candidatas: ProximaViagem[] = [
    ...reservas
      .filter((r) => r.status === 'CONFIRMADA' && r.viagem.status === 'PUBLICADA')
      .map((reserva) => ({ papel: 'passageiro' as const, reserva, viagem: reserva.viagem })),
    ...viagens
      .filter((v) => v.status === 'PUBLICADA')
      .map((viagem) => ({ papel: 'motorista' as const, viagem })),
  ]
  const partida = (c: ProximaViagem) => new Date(c.viagem.partidaEm).getTime()
  return candidatas.sort((a, b) => partida(a) - partida(b))[0] ?? null
}
