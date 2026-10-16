import { describe, expect, it } from 'vitest'

import { formatarTelefone, linkDoWhatsAppPara, somenteDigitos } from './telefone'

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

  it('monta o link do WhatsApp com o 55 do Brasil e a mensagem', () => {
    expect(linkDoWhatsAppPara('35999991234')).toBe('https://wa.me/5535999991234')
    expect(linkDoWhatsAppPara('3538210000')).toBe('https://wa.me/553538210000')
    expect(linkDoWhatsAppPara('5535999991234')).toBe('https://wa.me/5535999991234')
    expect(linkDoWhatsAppPara('35999991234', 'Oi, Ana! Tudo bem?')).toBe(
      'https://wa.me/5535999991234?text=Oi%2C%20Ana!%20Tudo%20bem%3F',
    )
  })
})
