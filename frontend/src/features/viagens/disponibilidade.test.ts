import { describe, expect, it } from 'vitest'

import { verificarDisponibilidade } from './disponibilidade'

const AGORA = new Date('2026-10-15T12:00:00Z')
const VIAGEM = {
  status: 'PUBLICADA' as const,
  partidaEm: '2026-10-16T20:00:00Z',
  vagasLivres: 2,
}

describe('verificarDisponibilidade', () => {
  it('viagem publicada, futura e com vagas está disponível', () => {
    expect(verificarDisponibilidade(VIAGEM, AGORA)).toBe('disponivel')
  })

  it('sem vagas livres está lotada', () => {
    expect(verificarDisponibilidade({ ...VIAGEM, vagasLivres: 0 }, AGORA)).toBe('lotada')
  })

  it('cancelada vale mais que lotada', () => {
    expect(
      verificarDisponibilidade({ ...VIAGEM, status: 'CANCELADA', vagasLivres: 0 }, AGORA),
    ).toBe('cancelada')
  })

  it('viagem que já partiu ou foi concluída está encerrada', () => {
    expect(verificarDisponibilidade({ ...VIAGEM, partidaEm: '2026-10-15T11:59:00Z' }, AGORA)).toBe(
      'encerrada',
    )
    expect(verificarDisponibilidade({ ...VIAGEM, status: 'CONCLUIDA' }, AGORA)).toBe('encerrada')
  })
})
