import { lerConsumo } from '@/features/viagens/divisao-de-custos'
import { somenteDigitos } from '@/lib/utils/telefone'

/** Regras do formulário de perfil (RF02). O servidor revalida tudo; aqui é só para avisar antes. */

export const NOME_MAXIMO = 120
export const CURSO_MAXIMO = 120
export const CHAVE_PIX_MAXIMO = 140
export const FOTO_URL_MAXIMO = 500
export const VEICULO_MODELO_MAXIMO = 80
export const VEICULO_COR_MAXIMO = 40
export const VEICULO_PLACA_MAXIMO = 10

/** Normaliza placa brasileira removendo espaços/hífens e convertendo para maiúsculas. */
export function normalizarPlaca(texto: string): string {
  return texto.toUpperCase().replace(/[\s-]/g, '')
}

/** Opcional. Aceita padrão antigo (ABC-1234) ou Mercosul (ABC1D23). */
export function validarPlaca(placa: string): string | undefined {
  const limpa = normalizarPlaca(placa)
  if (!limpa) return undefined
  if (!/^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$/.test(limpa)) {
    return 'Informe uma placa válida, como ABC1D23 ou ABC-1234'
  }
  return undefined
}

export function validarNome(nome: string): string | undefined {
  return nome.trim() ? undefined : 'Informe o seu nome'
}

/** Opcional. Aceita o número digitado com máscara; a API recebe só os dígitos, com DDD. */
export function validarWhatsapp(whatsapp: string): string | undefined {
  if (!whatsapp.trim()) return undefined
  const tamanho = somenteDigitos(whatsapp).length
  if (!/^[\d\s()+.-]+$/.test(whatsapp) || tamanho < 10 || tamanho > 13) {
    return 'Digite o WhatsApp com DDD, como (35) 99999-1234'
  }
  return undefined
}

export function validarFotoUrl(fotoUrl: string): string | undefined {
  const limpo = fotoUrl.trim()
  if (!limpo) return undefined
  if (!/^https?:\/\/\S+$/.test(limpo)) return 'Cole um link que comece com https://'
  return undefined
}

/** Opcional. Km por litro na estrada, com até uma casa decimal (12,5). */
export function validarConsumo(consumo: string): string | undefined {
  if (!consumo.trim()) return undefined
  const valor = lerConsumo(consumo)
  if (valor === undefined) return 'Digite o consumo como 12,5'
  if (valor < 1 || valor > 50) return 'O consumo vai de 1 a 50 km/l'
  return undefined
}
