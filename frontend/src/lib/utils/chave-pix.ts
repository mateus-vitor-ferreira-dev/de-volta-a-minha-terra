import { somenteDigitos } from './telefone'

/** Os cinco tipos de chave Pix do Banco Central. A API confere e guarda cada um no seu formato. */
export type TipoChavePix = 'CPF' | 'CNPJ' | 'EMAIL' | 'TELEFONE' | 'ALEATORIA'

export const TIPOS_DE_CHAVE_PIX: { valor: TipoChavePix; texto: string; exemplo: string }[] = [
  { valor: 'CPF', texto: 'CPF', exemplo: '000.000.000-00' },
  { valor: 'CNPJ', texto: 'CNPJ', exemplo: '00.000.000/0000-00' },
  { valor: 'TELEFONE', texto: 'Celular', exemplo: '(35) 99999-1234' },
  { valor: 'EMAIL', texto: 'E-mail', exemplo: 'voce@email.com' },
  { valor: 'ALEATORIA', texto: 'Chave aleatória', exemplo: 'Cole a chave como o banco mostra' },
]

/** Aplica um molde como "000.000.000-00" aos dígitos, até onde eles vão. */
function moldar(digitos: string, molde: string): string {
  let saida = ''
  let i = 0
  for (const caractere of molde) {
    if (i >= digitos.length) break
    if (caractere === '0') saida += digitos[i++]
    else saida += caractere
  }
  return saida
}

/** "35999991234" vira "(35) 99999-1234" enquanto a pessoa digita; aceita fixo com 10 dígitos. */
export function mascararTelefone(texto: string): string {
  let digitos = somenteDigitos(texto)
  if (digitos.length > 11 && digitos.startsWith('55')) digitos = digitos.slice(2)
  digitos = digitos.slice(0, 11)
  if (digitos.length <= 2) return digitos.length ? `(${digitos}` : ''
  return digitos.length <= 10
    ? moldar(digitos, '(00) 0000-0000')
    : moldar(digitos, '(00) 00000-0000')
}

/** A chave como ela deve aparecer no campo, com a máscara do tipo. */
export function mascararChavePix(tipo: TipoChavePix | '', texto: string): string {
  switch (tipo) {
    case 'CPF':
      return moldar(somenteDigitos(texto).slice(0, 11), '000.000.000-00')
    case 'CNPJ':
      return moldar(somenteDigitos(texto).slice(0, 14), '00.000.000/0000-00')
    case 'TELEFONE':
      return mascararTelefone(texto)
    case 'EMAIL':
      return texto.trim().toLowerCase()
    case 'ALEATORIA': {
      const hexa = texto
        .toLowerCase()
        .replace(/[^0-9a-f]/g, '')
        .slice(0, 32)
      return [
        hexa.slice(0, 8),
        hexa.slice(8, 12),
        hexa.slice(12, 16),
        hexa.slice(16, 20),
        hexa.slice(20),
      ]
        .filter(Boolean)
        .join('-')
    }
    default:
      return texto
  }
}

function digitoVerificador(numeros: number[], pesos: number[]): number {
  const resto = numeros.reduce((soma, n, i) => soma + n * pesos[i]!, 0) % 11
  return resto < 2 ? 0 : 11 - resto
}

function cpfValido(cpf: string): boolean {
  if (cpf.length !== 11 || /^(\d)\1+$/.test(cpf)) return false
  const n = [...cpf].map(Number)
  return (
    digitoVerificador(n.slice(0, 9), [10, 9, 8, 7, 6, 5, 4, 3, 2]) === n[9] &&
    digitoVerificador(n.slice(0, 10), [11, 10, 9, 8, 7, 6, 5, 4, 3, 2]) === n[10]
  )
}

function cnpjValido(cnpj: string): boolean {
  if (cnpj.length !== 14 || /^(\d)\1+$/.test(cnpj)) return false
  const n = [...cnpj].map(Number)
  const pesos1 = [5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2]
  return (
    digitoVerificador(n.slice(0, 12), pesos1) === n[12] &&
    digitoVerificador(n.slice(0, 13), [6, ...pesos1]) === n[13]
  )
}

/** Opcional. Com chave, o tipo é obrigatório e a chave precisa valer para ele. */
export function validarChavePix(tipo: TipoChavePix | '', chave: string): string | undefined {
  const texto = chave.trim()
  if (!texto) return undefined
  if (!tipo) return 'Escolha o tipo da chave Pix'
  const digitos = somenteDigitos(texto)
  switch (tipo) {
    case 'CPF':
      return cpfValido(digitos) ? undefined : 'CPF inválido. Confira os 11 dígitos'
    case 'CNPJ':
      return cnpjValido(digitos) ? undefined : 'CNPJ inválido. Confira os 14 dígitos'
    case 'TELEFONE':
      return digitos.length === 11 && digitos[2] === '9'
        ? undefined
        : 'Digite o celular com DDD, como (35) 99999-1234'
    case 'EMAIL':
      return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(texto) && texto.length <= 77
        ? undefined
        : 'E-mail inválido'
    case 'ALEATORIA':
      return /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/.test(texto)
        ? undefined
        : 'Chave aleatória inválida. Cole a chave como o banco mostra'
  }
}

/**
 * Tipo de uma chave gravada antes de o perfil pedir o tipo. Na dúvida entre CPF e celular
 * (os dois têm 11 dígitos), vale o CPF quando os dígitos verificadores batem.
 */
export function adivinharTipoChavePix(chave: string): TipoChavePix | '' {
  const texto = chave.trim()
  if (!texto) return ''
  if (texto.includes('@')) return 'EMAIL'
  if (/^[0-9a-f]{8}-[0-9a-f]{4}-/i.test(texto)) return 'ALEATORIA'
  if (texto.startsWith('+')) return 'TELEFONE'
  const digitos = somenteDigitos(texto)
  if (digitos.length === 14) return 'CNPJ'
  if (digitos.length === 11) return cpfValido(digitos) ? 'CPF' : 'TELEFONE'
  return ''
}
