import { describe, expect, it } from 'vitest'

import { calcularDivisao, lerConsumo, lerDistancia } from './divisao-de-custos'

/** Os mesmos casos do teste do back (DivisaoDeCustosTest.kt): as duas contas não podem divergir. */
describe('divisão de custos', () => {
  it('divide combustível e pedágios entre os passageiros e o motorista', () => {
    // 300 km a 12,5 km/l = 24 litros; × R$ 6,29 = R$ 150,96; + R$ 20 de pedágio = R$ 170,96; ÷ 4
    expect(
      calcularDivisao({
        distanciaKm: 300,
        consumoKmPorLitro: 12.5,
        precoCombustivelCentavos: 629,
        pedagiosCentavos: 2000,
        vagas: 3,
      }),
    ).toEqual({
      litros: 24,
      combustivelCentavos: 15096,
      pedagiosCentavos: 2000,
      totalCentavos: 17096,
      pessoas: 4,
      valorPorPessoaCentavos: 4274,
    })
  })

  it('arredonda ao centavo mais próximo, e meio centavo sobe', () => {
    const base = { pedagiosCentavos: 0 }
    expect(
      calcularDivisao({
        ...base,
        distanciaKm: 37,
        consumoKmPorLitro: 11.3,
        precoCombustivelCentavos: 589,
        vagas: 2,
      }).valorPorPessoaCentavos,
    ).toBe(643)
    expect(
      calcularDivisao({
        ...base,
        distanciaKm: 10,
        consumoKmPorLitro: 10,
        precoCombustivelCentavos: 1001,
        vagas: 1,
      }).valorPorPessoaCentavos,
    ).toBe(501)
  })

  it('lê consumo com vírgula ou ponto e distância com milhar', () => {
    expect(lerConsumo('12,5')).toBe(12.5)
    expect(lerConsumo('12.5')).toBe(12.5)
    expect(lerConsumo('9')).toBe(9)
    expect(lerConsumo('12,55')).toBeUndefined()
    expect(lerConsumo('abc')).toBeUndefined()
    expect(lerDistancia('300')).toBe(300)
    expect(lerDistancia('1.200')).toBe(1200)
    expect(lerDistancia('300 km')).toBe(300)
    expect(lerDistancia('12,5')).toBeUndefined()
  })
})
