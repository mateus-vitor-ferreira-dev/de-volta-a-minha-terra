import { describe, expect, it } from 'vitest'

import { descreverSituacao, podeCancelar } from './situacao'

const viagem = (status: 'PUBLICADA' | 'CANCELADA', partidaEm = '2099-10-16T20:00:00Z') =>
  ({ status, partidaEm }) as never

describe('situação da reserva', () => {
  it('explica o que aconteceu em cada caso', () => {
    expect(descreverSituacao({ status: 'CONFIRMADA', viagem: viagem('PUBLICADA') })).toBe(
      'Vaga garantida',
    )
    expect(descreverSituacao({ status: 'CANCELADA', viagem: viagem('PUBLICADA') })).toBe(
      'Você cancelou esta reserva',
    )
    expect(descreverSituacao({ status: 'CANCELADA', viagem: viagem('CANCELADA') })).toBe(
      'O motorista cancelou esta viagem',
    )
    expect(descreverSituacao({ status: 'REMOVIDA', viagem: viagem('PUBLICADA') })).toBe(
      'O motorista tirou você desta viagem',
    )
  })

  it('só deixa cancelar reserva confirmada de viagem publicada que ainda não partiu', () => {
    expect(podeCancelar({ status: 'CONFIRMADA', viagem: viagem('PUBLICADA') })).toBe(true)
    expect(podeCancelar({ status: 'CANCELADA', viagem: viagem('PUBLICADA') })).toBe(false)
    expect(podeCancelar({ status: 'CONFIRMADA', viagem: viagem('CANCELADA') })).toBe(false)
    expect(
      podeCancelar({ status: 'CONFIRMADA', viagem: viagem('PUBLICADA', '2020-01-01T00:00:00Z') }),
    ).toBe(false)
  })
})
