import { describe, expect, it } from 'vitest'

import { descreverVagas, descreverVagasEValor, descreverValor } from './formatacao'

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

describe('descreverVagas e descreverValor', () => {
  it('usa o singular com uma vaga', () => {
    expect(descreverVagas(1)).toBe('1 vaga')
    expect(descreverVagas(4)).toBe('4 vagas')
  })

  it('mostra o valor ou avisa que a carona é gratuita', () => {
    expect(descreverValor(2500)).toBe('R$ 25,00')
    expect(descreverValor(0)).toBe('Carona gratuita')
  })
})
