import { describe, expect, it } from 'vitest'

import { descreverVagasEValor } from './formatacao'

describe('descreverVagasEValor', () => {
  it('mostra vagas e valor por pessoa', () => {
    expect(descreverVagasEValor({ vagasTotal: 3, precoCentavos: 2500 })).toBe(
      '3 vagas · R$\u00a025,00 por pessoa',
    )
  })

  it('usa o singular e avisa quando não há divisão de custos', () => {
    expect(descreverVagasEValor({ vagasTotal: 1, precoCentavos: 0 })).toBe(
      '1 vaga · sem divisão de custos',
    )
  })
})
