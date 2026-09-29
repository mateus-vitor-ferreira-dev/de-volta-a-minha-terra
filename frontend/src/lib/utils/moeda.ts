const formatador = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

/** Todo valor monetário trafega em centavos inteiros (padrões do projeto, 11.3). */
export function formatarCentavos(centavos: number): string {
  if (!Number.isInteger(centavos)) {
    throw new Error(`Valor monetário deve estar em centavos inteiros: ${centavos}`)
  }
  return formatador.format(centavos / 100)
}
