import { describe, expect, it } from 'vitest'

import { formatarCentavos } from './moeda'

describe('formatarCentavos', () => {
  it('formata centavos em reais', () => {
    expect(formatarCentavos(4550)).toBe('R$ 45,50')
  })

  it('recusa valor que não está em centavos inteiros', () => {
    expect(() => formatarCentavos(45.5)).toThrow('centavos inteiros')
  })
})
