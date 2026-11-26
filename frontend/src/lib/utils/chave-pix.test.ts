import { describe, expect, it } from 'vitest'

import {
  adivinharTipoChavePix,
  mascararChavePix,
  mascararTelefone,
  validarChavePix,
} from './chave-pix'

describe('mascararChavePix', () => {
  it('aplica a máscara de cada tipo enquanto a pessoa digita', () => {
    expect(mascararChavePix('CPF', '5299822')).toBe('529.982.2')
    expect(mascararChavePix('CPF', '52998224725999')).toBe('529.982.247-25')
    expect(mascararChavePix('CNPJ', '11222333000181')).toBe('11.222.333/0001-81')
    expect(mascararChavePix('TELEFONE', '35997460058')).toBe('(35) 99746-0058')
    expect(mascararChavePix('EMAIL', ' Ana@Email.com ')).toBe('ana@email.com')
    expect(mascararChavePix('ALEATORIA', '123E4567E89B12D3A456426614174000')).toBe(
      '123e4567-e89b-12d3-a456-426614174000',
    )
  })

  it('máscara do telefone tira o +55 e aceita fixo', () => {
    expect(mascararTelefone('+55 35 99746-0058')).toBe('(35) 99746-0058')
    expect(mascararTelefone('3538291122')).toBe('(35) 3829-1122')
    expect(mascararTelefone('3')).toBe('(3')
  })
})

describe('validarChavePix', () => {
  it('confere dígitos verificadores, celular, e-mail e chave aleatória', () => {
    expect(validarChavePix('CPF', '529.982.247-25')).toBeUndefined()
    expect(validarChavePix('CPF', '111.111.111-11')).toBe('CPF inválido. Confira os 11 dígitos')
    expect(validarChavePix('CNPJ', '11.222.333/0001-81')).toBeUndefined()
    expect(validarChavePix('TELEFONE', '(35) 3829-1122')).toBeDefined()
    expect(validarChavePix('EMAIL', 'ana@email')).toBe('E-mail inválido')
    expect(validarChavePix('', '52998224725')).toBe('Escolha o tipo da chave Pix')
    expect(validarChavePix('', '')).toBeUndefined()
  })
})

describe('adivinharTipoChavePix', () => {
  it('reconhece o tipo de uma chave antiga', () => {
    expect(adivinharTipoChavePix('ana@email.com')).toBe('EMAIL')
    expect(adivinharTipoChavePix('52998224725')).toBe('CPF')
    expect(adivinharTipoChavePix('35997460058')).toBe('TELEFONE')
    expect(adivinharTipoChavePix('+5535997460058')).toBe('TELEFONE')
    expect(adivinharTipoChavePix('chave-pix-ficticia')).toBe('')
  })
})
