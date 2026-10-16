import type { ViagemEncontrada } from '@/features/viagens/busca'
import { api } from '@/lib/api'
import type { CidadeResumo } from '@/lib/cidades'

/**
 * A rota de quem está logado e as próximas viagens com vaga nos dois sentidos, nos próximos 30
 * dias. Sem as duas cidades no perfil, as listas vêm vazias. Detalhes em rotas-api/minha-rota/.
 */
export interface MinhaRota {
  cidadeNatal: CidadeResumo | null
  cidadeEstudo: CidadeResumo | null
  /** Da cidade onde estuda para a natal */
  paraCasa: ViagemEncontrada[]
  /** Da cidade natal para a cidade onde estuda */
  deVolta: ViagemEncontrada[]
}

export function buscarMinhaRota(): Promise<MinhaRota> {
  return api<MinhaRota>('/minha-rota/viagens')
}
