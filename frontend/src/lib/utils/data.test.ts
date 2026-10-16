import { describe, expect, it } from 'vitest'

import {
  dataParaInstante,
  descreverDiaDaSemana,
  formatarDia,
  formatarHora,
  formatarPartida,
  formatarPartidaNaFrase,
  hojeNoFuso,
} from './data'

describe('formatarPartida', () => {
  it('mostra o instante UTC no horário de Brasília', () => {
    expect(formatarPartida('2026-10-16T20:00:00Z')).toBe('Sexta, 16/10, às 17:00')
  })

  it('volta um dia quando em UTC já é o dia seguinte', () => {
    expect(formatarPartida('2026-10-17T01:30:00Z')).toBe('Sexta, 16/10, às 22:30')
  })

  it('escreve sábado e domingo sem sufixo', () => {
    expect(formatarPartida('2026-10-17T15:00:00Z')).toBe('Sábado, 17/10, às 12:00')
    expect(formatarPartida('2026-10-18T15:00:00Z')).toBe('Domingo, 18/10, às 12:00')
  })
})

describe('formatarPartidaNaFrase', () => {
  it('escreve a partida em minúsculas, no horário de Brasília', () => {
    expect(formatarPartidaNaFrase('2026-10-16T20:00:00Z')).toBe('sexta, 16/10, às 17:00')
    expect(formatarPartidaNaFrase('2026-10-17T15:00:00Z')).toBe('sábado, 17/10, às 12:00')
  })
})

describe('hojeNoFuso', () => {
  it('usa a data de Brasília, não a de UTC', () => {
    expect(hojeNoFuso(new Date('2026-10-02T02:00:00Z'))).toBe('2026-10-01')
    expect(hojeNoFuso(new Date('2026-10-02T12:00:00Z'))).toBe('2026-10-02')
  })
})

describe('formatarDia e formatarHora', () => {
  it('separam o dia e a hora da partida no horário de Brasília', () => {
    expect(formatarDia('2026-10-17T01:30:00Z')).toBe('Sexta, 16/10')
    expect(formatarHora('2026-10-17T01:30:00Z')).toBe('22:30')
  })
})

describe('datas do calendário', () => {
  it('formatam a data pedida sem mudar de dia', () => {
    expect(formatarDia(dataParaInstante('2026-10-16'))).toBe('Sexta, 16/10')
  })

  it('usam "na" nos dias de semana e "no" no fim de semana', () => {
    expect(descreverDiaDaSemana('2026-10-16')).toBe('na sexta')
    expect(descreverDiaDaSemana('2026-10-12')).toBe('na segunda')
    expect(descreverDiaDaSemana('2026-10-17')).toBe('no sábado')
    expect(descreverDiaDaSemana('2026-10-18')).toBe('no domingo')
  })
})
