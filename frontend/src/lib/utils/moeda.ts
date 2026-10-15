const formatador = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

/** Todo valor monetário trafega em centavos inteiros (padrões do projeto, 11.3). */
export function formatarCentavos(centavos: number): string {
  if (!Number.isInteger(centavos)) {
    throw new Error(`Valor monetário deve estar em centavos inteiros: ${centavos}`)
  }
  return formatador.format(centavos / 100)
}

/**
 * Valor digitado em reais ("25", "25,50", "R$ 1.000,00") em centavos inteiros, sem passar por
 * ponto flutuante. Devolve undefined quando o texto não é um valor válido.
 */
export function reaisParaCentavos(texto: string): number | undefined {
  let limpo = texto.replace(/R\$/i, '').replace(/\s/g, '')
  // "25.5" é decimal com ponto (teclado numérico de alguns celulares); "1.000" é milhar
  if (/^\d+\.\d{1,2}$/.test(limpo)) limpo = limpo.replace('.', ',')
  if (!/^(\d{1,3}(\.\d{3})+|\d+)(,\d{1,2})?$/.test(limpo)) return undefined
  const [reais = '0', centavos = ''] = limpo.replace(/\./g, '').split(',')
  return Number(reais) * 100 + Number(centavos.padEnd(2, '0'))
}
