import type { CidadeResumo } from '@/lib/cidades'

/**
 * As últimas rotas buscadas, para repetir a busca com um toque (wireframe 03). Ficam só no
 * aparelho, sem data: quem volta para casa a cada 15 dias busca sempre a mesma rota, mas a data
 * muda. Sem acesso ao armazenamento (aba anônima, dados bloqueados), a lista fica vazia e a busca
 * funciona igual.
 */
export interface RotaBuscada {
  origem: CidadeResumo
  destino: CidadeResumo
}

const CHAVE = 'devolta:buscas-recentes'
export const MAXIMO_DE_BUSCAS_RECENTES = 3

function ehCidade(valor: unknown): valor is CidadeResumo {
  const cidade = valor as CidadeResumo | null
  return (
    typeof cidade?.id === 'number' &&
    typeof cidade.nome === 'string' &&
    typeof cidade.uf === 'string'
  )
}

/** A mais recente primeiro. Ignora o que estiver guardado num formato que não é o esperado. */
export function lerBuscasRecentes(): RotaBuscada[] {
  try {
    const guardado: unknown = JSON.parse(localStorage.getItem(CHAVE) ?? '[]')
    if (!Array.isArray(guardado)) return []
    return guardado
      .filter((rota) => ehCidade(rota?.origem) && ehCidade(rota?.destino))
      .slice(0, MAXIMO_DE_BUSCAS_RECENTES)
  } catch {
    return []
  }
}

/** Põe a rota no topo, sem repetir a mesma rota, e devolve a lista nova. */
export function guardarBuscaRecente(rota: RotaBuscada): RotaBuscada[] {
  const mesmaRota = (r: RotaBuscada) =>
    r.origem.id === rota.origem.id && r.destino.id === rota.destino.id
  const lista = [rota, ...lerBuscasRecentes().filter((r) => !mesmaRota(r))].slice(
    0,
    MAXIMO_DE_BUSCAS_RECENTES,
  )
  try {
    localStorage.setItem(CHAVE, JSON.stringify(lista))
  } catch {
    // Sem armazenamento, a lista só não sobrevive à próxima visita
  }
  return lista
}

export function limparBuscasRecentes(): void {
  try {
    localStorage.removeItem(CHAVE)
  } catch {
    // Nada guardado para limpar
  }
}
