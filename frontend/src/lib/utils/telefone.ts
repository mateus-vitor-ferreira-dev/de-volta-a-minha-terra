/** Telefone e WhatsApp: a API guarda só os dígitos, com DDD. */

export function somenteDigitos(texto: string): string {
  return texto.replace(/\D/g, '')
}

/** "35999991234" vira "(35) 99999-1234"; "5535999991234" vira "+55 (35) 99999-1234". */
export function formatarTelefone(texto: string): string {
  const digitos = somenteDigitos(texto)
  if (digitos.length === 11) {
    return `(${digitos.slice(0, 2)}) ${digitos.slice(2, 7)}-${digitos.slice(7)}`
  }
  if (digitos.length === 10) {
    return `(${digitos.slice(0, 2)}) ${digitos.slice(2, 6)}-${digitos.slice(6)}`
  }
  if ((digitos.length === 12 || digitos.length === 13) && digitos.startsWith('55')) {
    return `+55 ${formatarTelefone(digitos.slice(2))}`
  }
  return digitos
}
