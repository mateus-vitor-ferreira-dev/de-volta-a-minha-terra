import { describe, expect, it } from 'vitest'

import { destinoDepoisDeEntrar, motivoDaConta, validarEmail, validarSenhaNova } from './validacao'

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

describe('motivoDaConta', () => {
  it('reconhece quem veio anunciar uma viagem', () => {
    expect(motivoDaConta('/viagens/nova')).toBe('anunciar')
    expect(motivoDaConta('/viagens/nova?sessao=teste-da-taxa')).toBe('anunciar')
  })

  it('reconhece quem veio reservar pela página da viagem', () => {
    expect(motivoDaConta('/viagens/42')).toBe('reservar')
    expect(motivoDaConta('/viagens/42?sessao=teste-da-taxa')).toBe('reservar')
  })

  it.each([
    '/perfil',
    '/viagens/42/publicada',
    '/viagens/novas',
    '//site.com/viagens/nova',
    undefined,
  ])('usa o texto geral para %s', (voltarPara) => {
    expect(motivoDaConta(voltarPara)).toBe('geral')
  })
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
