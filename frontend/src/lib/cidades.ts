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

/** Distância de estrada estimada (GET /api/cidades/distancia). `km` vem nulo sem coordenada. */
export function estimarDistancia(
  origemId: number,
  destinoId: number,
): Promise<{ km: number | null; estimada: boolean }> {
  return api(`/cidades/distancia?origem=${origemId}&destino=${destinoId}`)
}

/** A rota de carro no Google Maps, que mostra os pedágios do caminho e quanto custam */
export function linkDaRotaNoMaps(origem: CidadeResumo, destino: CidadeResumo): string {
  const parametros = new URLSearchParams({
    api: '1',
    origin: `${origem.nome}, ${origem.uf}`,
    destination: `${destino.nome}, ${destino.uf}`,
    travelmode: 'driving',
  })
  return `https://www.google.com/maps/dir/?${parametros}`
}
