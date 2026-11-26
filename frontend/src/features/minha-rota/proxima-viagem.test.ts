import { describe, expect, it } from 'vitest'

import type { Reserva, StatusReserva } from '@/features/reservas/api'
import type { StatusViagem, Viagem } from '@/features/viagens/api'

import { escolherProximaViagem } from './proxima-viagem'

const LAVRAS = { id: 3138203, nome: 'Lavras', uf: 'MG' }
const GUAPE = { id: 3128105, nome: 'Guapé', uf: 'MG' }

function viagem(id: number, partidaEm: string, status: StatusViagem = 'PUBLICADA'): Viagem {
  return {
    id,
    origem: LAVRAS,
    destino: GUAPE,
    partidaEm,
    vagasTotal: 3,
    vagasLivres: 2,
    temDivisaoDeCustos: true,
    precoCentavos: 3500,
    pontoDeEncontro: 'Portaria principal da UFLA',
    status,
    motorista: {
      id: 1,
      nome: 'Ana Souza',
      fotoUrl: null,
      curso: null,
      cidadeNatal: null,
      verificacaoUniversitaria: null,
    },
  }
}

function reserva(id: number, v: Viagem, status: StatusReserva = 'CONFIRMADA'): Reserva {
  return {
    id,
    vagas: 1,
    status,
    valorTotalCentavos: 3500,
    criadoEm: '2026-10-20T12:00:00Z',
    passageiro: {
      id: 3,
      nome: 'Júlia',
      fotoUrl: null,
      whatsapp: null,
      verificacaoUniversitaria: null,
    },
    contatoDoMotorista: null,
    viagem: v,
  }
}

describe('escolherProximaViagem', () => {
  it('sem reservas nem viagens, não há próxima viagem', () => {
    expect(escolherProximaViagem([], [])).toBeNull()
  })

  it('a reserva que parte antes da viagem que a pessoa dirige vem primeiro', () => {
    const proxima = escolherProximaViagem(
      [reserva(10, viagem(1, '2026-10-30T20:30:00Z'))],
      [viagem(2, '2026-11-01T20:00:00Z')],
    )

    expect(proxima?.papel).toBe('passageiro')
    expect(proxima?.viagem.id).toBe(1)
  })

  it('a viagem que a pessoa dirige vem primeiro quando parte antes', () => {
    const proxima = escolherProximaViagem(
      [reserva(10, viagem(1, '2026-11-06T20:30:00Z'))],
      [viagem(2, '2026-10-30T11:00:00Z')],
    )

    expect(proxima).toMatchObject({ papel: 'motorista', viagem: { id: 2 } })
  })

  it('ignora reserva cancelada ou removida e viagem cancelada', () => {
    const proxima = escolherProximaViagem(
      [
        reserva(10, viagem(1, '2026-10-27T20:00:00Z'), 'CANCELADA'),
        reserva(11, viagem(2, '2026-10-27T21:00:00Z'), 'REMOVIDA'),
        reserva(12, viagem(3, '2026-10-27T22:00:00Z', 'CANCELADA')),
      ],
      [viagem(4, '2026-10-28T20:00:00Z', 'CANCELADA'), viagem(5, '2026-11-02T20:00:00Z')],
    )

    expect(proxima).toMatchObject({ papel: 'motorista', viagem: { id: 5 } })
  })
})
