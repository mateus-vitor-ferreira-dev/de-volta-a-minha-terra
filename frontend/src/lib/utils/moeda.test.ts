import { describe, expect, it } from 'vitest'

import { formatarCentavos, reaisParaCentavos } from './moeda'

describe('formatarCentavos', () => {
  it('formata centavos em reais', () => {
    expect(formatarCentavos(4550)).toBe('R$ 45,50')
  })

  it('recusa valor que não está em centavos inteiros', () => {
    expect(() => formatarCentavos(45.5)).toThrow('centavos inteiros')
  })
})

describe('reaisParaCentavos', () => {
  it.each([
    ['25', 2500],
    ['25,5', 2550],
    ['25,50', 2550],
    ['0,99', 99],
    [' R$ 30,00 ', 3000],
    ['1.000,00', 100000],
    ['25.5', 2550],
    ['25.50', 2550],
  ])('converte "%s" em %i centavos', (texto, centavos) => {
    expect(reaisParaCentavos(texto)).toBe(centavos)
  })

  it.each(['', 'abc', '25,505', '25,', '1.00.0', '-5', '1,000.00'])('recusa "%s"', (texto) => {
    expect(reaisParaCentavos(texto)).toBeUndefined()
  })
})
