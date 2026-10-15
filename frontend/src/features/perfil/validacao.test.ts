import { describe, expect, it } from 'vitest'

import { validarFotoUrl, validarNome, validarWhatsapp } from './validacao'

describe('validação do perfil', () => {
  it('exige o nome', () => {
    expect(validarNome('   ')).toBe('Informe o seu nome')
    expect(validarNome('Ana')).toBeUndefined()
  })

  it('aceita WhatsApp vazio ou com DDD, com ou sem máscara', () => {
    expect(validarWhatsapp('')).toBeUndefined()
    expect(validarWhatsapp('(35) 99999-1234')).toBeUndefined()
    expect(validarWhatsapp('+55 35 99999-1234')).toBeUndefined()
    expect(validarWhatsapp('3538210000')).toBeUndefined()
  })

  it('recusa WhatsApp sem DDD ou com letras', () => {
    expect(validarWhatsapp('99999-1234')).toBeDefined()
    expect(validarWhatsapp('35 9999a-1234')).toBeDefined()
  })

  it('aceita só link http ou https na foto', () => {
    expect(validarFotoUrl('')).toBeUndefined()
    expect(validarFotoUrl('https://exemplo.com/ana.jpg')).toBeUndefined()
    expect(validarFotoUrl('javascript:alert(1)')).toBeDefined()
  })
})
