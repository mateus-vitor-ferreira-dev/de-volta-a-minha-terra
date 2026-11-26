/**
 * A conta da carona solidária: o custo da viagem (combustível e pedágios) dividido igualmente entre
 * todos no carro, motorista incluído, por isso `vagas + 1`. É o teto do que é justo cobrar de cada
 * passageiro sem que o motorista lucre.
 *
 * Mesma fórmula e mesmo arredondamento do back (`DivisaoDeCustos.kt`): centavos inteiros, ao
 * centavo mais próximo, meio centavo sobe. Calcula aqui para a sugestão mudar enquanto a pessoa digita.
 */
export interface DadosDaDivisao {
  distanciaKm: number
  consumoKmPorLitro: number
  precoCombustivelCentavos: number
  pedagiosCentavos: number
  vagas: number
}

export interface DetalheDaDivisao {
  litros: number
  combustivelCentavos: number
  pedagiosCentavos: number
  totalCentavos: number
  /** Os passageiros mais o motorista */
  pessoas: number
  valorPorPessoaCentavos: number
}

export function calcularDivisao(dados: DadosDaDivisao): DetalheDaDivisao {
  // Consumo em décimos (12,5 km/l = 125) para a conta ficar em inteiros até a divisão
  const consumoDecimos = Math.round(dados.consumoKmPorLitro * 10)
  const combustivelCentavos = Math.round(
    (dados.distanciaKm * dados.precoCombustivelCentavos * 10) / consumoDecimos,
  )
  const totalCentavos = combustivelCentavos + dados.pedagiosCentavos
  const pessoas = dados.vagas + 1
  return {
    litros: Math.round((dados.distanciaKm * 100) / consumoDecimos) / 10,
    combustivelCentavos,
    pedagiosCentavos: dados.pedagiosCentavos,
    totalCentavos,
    pessoas,
    valorPorPessoaCentavos: Math.round(totalCentavos / pessoas),
  }
}

/** "12,5" ou "12.5" em número; undefined se não for um consumo com até uma casa decimal. */
export function lerConsumo(texto: string): number | undefined {
  const limpo = texto.trim().replace(',', '.')
  if (!/^\d{1,2}(\.\d)?$/.test(limpo)) return undefined
  return Number(limpo)
}

/** Distância em km inteiros ("300", "1.200"); undefined se não for um número inteiro. */
export function lerDistancia(texto: string): number | undefined {
  const limpo = texto
    .trim()
    .replace(/\./g, '')
    .replace(/\s*km$/i, '')
  if (!/^\d{1,5}$/.test(limpo)) return undefined
  return Number(limpo)
}
