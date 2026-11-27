import { api } from '@/lib/api'

export type PapelNoChat = 'MOTORISTA' | 'PASSAGEIRO'

export interface MensagemDoChat {
  id: number
  autorId: number
  autorNome: string
  autorFotoUrl: string | null
  papelAutor: PapelNoChat
  conteudo: string
  criadoEm: string
}

export interface ChatDaViagem {
  viagemId: number
  podeEnviar: boolean
  mensagens: MensagemDoChat[]
}

export const MENSAGEM_MAXIMO = 1000

/** Busca as mensagens da viagem (RF17). Se `aposId` for informado, traz apenas as novas. */
export function buscarMensagensDaViagem(
  viagemId: number | string,
  aposId?: number,
): Promise<ChatDaViagem> {
  const query = aposId !== undefined ? `?aposId=${encodeURIComponent(aposId)}` : ''
  return api<ChatDaViagem>(`/viagens/${encodeURIComponent(viagemId)}/mensagens${query}`)
}

export function enviarMensagemNaViagem(
  viagemId: number | string,
  conteudo: string,
): Promise<MensagemDoChat> {
  return api<MensagemDoChat>(`/viagens/${encodeURIComponent(viagemId)}/mensagens`, {
    method: 'POST',
    body: JSON.stringify({ conteudo }),
  })
}
