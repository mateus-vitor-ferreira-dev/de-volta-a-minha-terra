/** Regras de formulário das telas de conta. O servidor revalida tudo; aqui é só para avisar antes. */

export const SENHA_MINIMO = 8
export const SENHA_MAXIMO = 72

export function validarEmail(email: string): string | undefined {
  const limpo = email.trim()
  if (!limpo) return 'Informe o e-mail'
  if (!/^\S+@\S+\.\S+$/.test(limpo)) return 'Digite um e-mail válido, como nome@email.com'
  return undefined
}

export function validarSenhaNova(senha: string): string | undefined {
  if (senha.length < SENHA_MINIMO)
    return `A senha precisa ter pelo menos ${SENHA_MINIMO} caracteres`
  if (senha.length > SENHA_MAXIMO) return `A senha pode ter no máximo ${SENHA_MAXIMO} caracteres`
  return undefined
}

/**
 * Para onde ir depois de entrar ou criar a conta: a página pedida antes, se for do próprio app.
 * "//site.com" e "/\site.com" são tratados pelo navegador como outro domínio, então não valem.
 */
export function destinoDepoisDeEntrar(voltarPara: unknown): string {
  if (typeof voltarPara === 'string' && /^\/(?![/\\])/.test(voltarPara)) return voltarPara
  return '/'
}

/** O que a pessoa estava tentando fazer quando o app pediu a conta, para a tela dizer o porquê. */
export type MotivoDaConta = 'anunciar' | 'reservar' | 'geral'

export function motivoDaConta(voltarPara: unknown): MotivoDaConta {
  const destino = destinoDepoisDeEntrar(voltarPara)
  if (/^\/viagens\/nova(?:[/?#]|$)/.test(destino)) return 'anunciar'
  if (/^\/viagens\/\d+(?:[?#]|$)/.test(destino)) return 'reservar'
  return 'geral'
}
