import { describe, expect, it } from 'vitest'

import { formatarTelefone, somenteDigitos } from './telefone'

describe('telefone', () => {
  it('tira tudo que não é dígito', () => {
    expect(somenteDigitos('(35) 99999-1234')).toBe('35999991234')
    expect(somenteDigitos('+55 35 3821-0000')).toBe('553538210000')
  })

  it('formata celular, fixo e número com o código do país', () => {
    expect(formatarTelefone('35999991234')).toBe('(35) 99999-1234')
    expect(formatarTelefone('3538210000')).toBe('(35) 3821-0000')
    expect(formatarTelefone('5535999991234')).toBe('+55 (35) 99999-1234')
  })

  it('devolve só os dígitos quando o tamanho não é de telefone', () => {
    expect(formatarTelefone('35 999')).toBe('35999')
  })
})
