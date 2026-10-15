import { api } from '@/lib/api'

/** Município do IBGE. O `id` é o código do IBGE, usado em origem, destino e cidade natal. */
export interface CidadeResumo {
  id: number
  nome: string
  uf: string
}

/** A API só busca a partir de 2 letras. */
export const BUSCA_CIDADE_MINIMO = 2

/** Autocompletar de cidades (GET /api/cidades). Detalhes em rotas-api/cidades/. */
export function buscarCidades(busca: string): Promise<CidadeResumo[]> {
  return api<CidadeResumo[]>(`/cidades?busca=${encodeURIComponent(busca.trim())}`)
}

/** "Lavras (MG)" */
export function formatarCidade(cidade: CidadeResumo): string {
  return `${cidade.nome} (${cidade.uf})`
}
