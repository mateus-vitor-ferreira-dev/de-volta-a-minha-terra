import { describe, expect, it } from 'vitest'

import { validarAnuncio, type FormularioDeViagem } from './validacao'

const LAVRAS = { id: 3138203, nome: 'Lavras', uf: 'MG' }
const GUAPE = { id: 3128105, nome: 'Guapé', uf: 'MG' }
const HOJE = '2026-10-01'

function formulario(alteracoes: Partial<FormularioDeViagem> = {}): FormularioDeViagem {
  return {
    origem: LAVRAS,
    destino: GUAPE,
    data: '2026-10-16',
    hora: '17:00',
    vagasTotal: 3,
    temDivisaoDeCustos: true,
    valor: '25,00',
    pontoDeEncontro: 'Portaria da UFLA',
    ...alteracoes,
  }
}

describe('validarAnuncio', () => {
  it('aceita um anúncio completo', () => {
    expect(validarAnuncio(formulario(), HOJE)).toEqual({})
  })

  it('exige o ponto de encontro, sem contar espaços, até 200 caracteres', () => {
    expect(validarAnuncio(formulario({ pontoDeEncontro: '   ' }), HOJE).pontoDeEncontro).toBe(
      'Informe o ponto de encontro',
    )
    expect(
      validarAnuncio(formulario({ pontoDeEncontro: 'a'.repeat(201) }), HOJE).pontoDeEncontro,
    ).toBe('O ponto de encontro pode ter no máximo 200 caracteres')
  })

  it('exige origem, destino, data e hora', () => {
    const erros = validarAnuncio(
      formulario({ origem: null, destino: null, data: '', hora: '' }),
      HOJE,
    )
    expect(Object.keys(erros).sort()).toEqual(['data', 'destinoCidadeId', 'hora', 'origemCidadeId'])
  })

  it('recusa origem igual ao destino', () => {
    expect(validarAnuncio(formulario({ destino: LAVRAS }), HOJE).destinoCidadeId).toBe(
      'O destino precisa ser diferente da origem',
    )
  })

  it('recusa data que já passou e aceita hoje', () => {
    expect(validarAnuncio(formulario({ data: '2026-09-30' }), HOJE).data).toBeDefined()
    expect(validarAnuncio(formulario({ data: HOJE }), HOJE).data).toBeUndefined()
  })

  it('com divisão de custos exige um valor válido e maior que zero', () => {
    expect(validarAnuncio(formulario({ valor: '' }), HOJE).precoCentavos).toBe(
      'Informe o valor por passageiro',
    )
    expect(validarAnuncio(formulario({ valor: 'abc' }), HOJE).precoCentavos).toBeDefined()
    expect(validarAnuncio(formulario({ valor: '0,00' }), HOJE).precoCentavos).toBeDefined()
    expect(validarAnuncio(formulario({ valor: '1.000,01' }), HOJE).precoCentavos).toBeDefined()
  })

  it('sem divisão de custos não pede valor', () => {
    expect(validarAnuncio(formulario({ temDivisaoDeCustos: false, valor: '' }), HOJE)).toEqual({})
  })

  it('recusa vagas fora de 1 a 6', () => {
    expect(validarAnuncio(formulario({ vagasTotal: 0 }), HOJE).vagasTotal).toBeDefined()
    expect(validarAnuncio(formulario({ vagasTotal: 7 }), HOJE).vagasTotal).toBeDefined()
  })
})
