import { afterEach, describe, expect, it } from 'vitest'

import { registrarSessaoDeTeste, sessaoDeTesteAtiva, taxaPorVagaCentavos } from './taxa-de-teste'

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

describe('taxaPorVagaCentavos', () => {
  it('é 10% do valor da vaga', () => {
    expect(taxaPorVagaCentavos(3500)).toBe(350)
    expect(taxaPorVagaCentavos(6000)).toBe(600)
  })

  it('não fica abaixo de R$ 2,00, nem na carona sem divisão de custos', () => {
    expect(taxaPorVagaCentavos(1500)).toBe(200)
    expect(taxaPorVagaCentavos(0)).toBe(200)
  })

  it('arredonda para o centavo', () => {
    expect(taxaPorVagaCentavos(2555)).toBe(256)
  })
})
