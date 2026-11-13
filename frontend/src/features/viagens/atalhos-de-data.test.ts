import { describe, expect, it } from 'vitest'

import { atalhosDeData } from './atalhos-de-data'

const datas = (hoje: string) => atalhosDeData(hoje).map((a) => `${a.rotulo} ${a.diaEMes}`)

describe('atalhosDeData', () => {
  it('numa segunda: hoje, amanhã e o fim de semana seguinte', () => {
    expect(datas('2026-10-26')).toEqual([
      'Hoje 26/10',
      'Amanhã 27/10',
      'Sex 30/10',
      'Sáb 31/10',
      'Dom 01/11',
    ])
  })

  it('numa quinta, amanhã já é a sexta', () => {
    expect(datas('2026-10-29')).toEqual(['Hoje 29/10', 'Amanhã 30/10', 'Sáb 31/10', 'Dom 01/11'])
  })

  it('numa sexta: o domingo de agora e a sexta da semana que vem', () => {
    expect(datas('2026-10-30')).toEqual(['Hoje 30/10', 'Amanhã 31/10', 'Dom 01/11', 'Sex 06/11'])
  })

  it('num domingo, mostra o fim de semana seguinte inteiro', () => {
    expect(datas('2026-11-01')).toEqual([
      'Hoje 01/11',
      'Amanhã 02/11',
      'Sex 06/11',
      'Sáb 07/11',
      'Dom 08/11',
    ])
  })

  it('passa a virada do mês e do ano', () => {
    expect(atalhosDeData('2026-12-31').map((a) => a.data)).toEqual([
      '2026-12-31',
      '2027-01-01',
      '2027-01-02',
      '2027-01-03',
    ])
  })

  it('descreve o dia inteiro para o leitor de tela', () => {
    expect(atalhosDeData('2026-10-26').map((a) => a.descricao)).toEqual([
      'Hoje, 26/10',
      'Amanhã, 27/10',
      'Sexta, 30/10',
      'Sábado, 31/10',
      'Domingo, 01/11',
    ])
  })
})
