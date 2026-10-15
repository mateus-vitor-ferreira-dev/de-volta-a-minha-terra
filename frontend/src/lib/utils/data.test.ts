import { describe, expect, it } from 'vitest'

import { formatarPartida, hojeNoFuso } from './data'

describe('formatarPartida', () => {
  it('mostra o instante UTC no horário de Brasília', () => {
    expect(formatarPartida('2026-10-16T20:00:00Z')).toBe('Sexta, 16/10 · 17:00')
  })

  it('volta um dia quando em UTC já é o dia seguinte', () => {
    expect(formatarPartida('2026-10-17T01:30:00Z')).toBe('Sexta, 16/10 · 22:30')
  })

  it('escreve sábado e domingo sem sufixo', () => {
    expect(formatarPartida('2026-10-17T15:00:00Z')).toBe('Sábado, 17/10 · 12:00')
    expect(formatarPartida('2026-10-18T15:00:00Z')).toBe('Domingo, 18/10 · 12:00')
  })
})

describe('hojeNoFuso', () => {
  it('usa a data de Brasília, não a de UTC', () => {
    expect(hojeNoFuso(new Date('2026-10-02T02:00:00Z'))).toBe('2026-10-01')
    expect(hojeNoFuso(new Date('2026-10-02T12:00:00Z'))).toBe('2026-10-02')
  })
})
