import { describe, expect, it } from 'vitest'

import { destinoDepoisDeEntrar, validarEmail, validarSenhaNova } from './validacao'

describe('destinoDepoisDeEntrar', () => {
  it('volta para a página do app que foi pedida antes', () => {
    expect(destinoDepoisDeEntrar('/viagens/42')).toBe('/viagens/42')
  })

  it.each(['//site.com', '/\\site.com', 'https://site.com', undefined, ['/viagens']])(
    'não sai do app com %s',
    (voltarPara) => {
      expect(destinoDepoisDeEntrar(voltarPara)).toBe('/')
    },
  )
})

describe('validarEmail', () => {
  it('aceita e-mail com espaços em volta', () => {
    expect(validarEmail('  ana@email.com ')).toBeUndefined()
  })

  it('pede o e-mail quando está vazio e recusa sem domínio', () => {
    expect(validarEmail(' ')).toBe('Informe o e-mail')
    expect(validarEmail('ana@email')).toMatch('e-mail válido')
  })
})

describe('validarSenhaNova', () => {
  it('segue os limites da API: de 8 a 72 caracteres', () => {
    expect(validarSenhaNova('1234567')).toMatch('pelo menos 8')
    expect(validarSenhaNova('12345678')).toBeUndefined()
    expect(validarSenhaNova('x'.repeat(73))).toMatch('no máximo 72')
  })
})
