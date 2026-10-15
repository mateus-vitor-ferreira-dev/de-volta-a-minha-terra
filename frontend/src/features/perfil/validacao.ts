import { somenteDigitos } from '@/lib/utils/telefone'

/** Regras do formulário de perfil (RF02). O servidor revalida tudo; aqui é só para avisar antes. */

export const NOME_MAXIMO = 120
export const CURSO_MAXIMO = 120
export const CHAVE_PIX_MAXIMO = 140
export const FOTO_URL_MAXIMO = 500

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
