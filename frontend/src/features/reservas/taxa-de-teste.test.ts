import { afterEach, describe, expect, it } from 'vitest'

import { registrarSessaoDeTeste, sessaoDeTesteAtiva } from './taxa-de-teste'

describe('sessão de teste da taxa', () => {
  afterEach(() => sessionStorage.clear())

  it('começa desligada: fora do teste, ninguém vê a taxa', () => {
    expect(sessaoDeTesteAtiva()).toBe(false)
  })

  it('liga com ?sessao=teste-da-taxa e continua ligada nas telas seguintes', () => {
    registrarSessaoDeTeste({ sessao: 'teste-da-taxa' })
    registrarSessaoDeTeste({})
    registrarSessaoDeTeste({ origem: '1', destino: '2' })

    expect(sessaoDeTesteAtiva()).toBe(true)
  })

  it('desliga com ?sessao=fim-do-teste', () => {
    registrarSessaoDeTeste({ sessao: 'teste-da-taxa' })
    registrarSessaoDeTeste({ sessao: 'fim-do-teste' })

    expect(sessaoDeTesteAtiva()).toBe(false)
  })

  it('ignora outros valores', () => {
    registrarSessaoDeTeste({ sessao: 'qualquer-coisa' })

    expect(sessaoDeTesteAtiva()).toBe(false)
  })
})
