import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'

import { guardarBuscaRecente, lerBuscasRecentes, limparBuscasRecentes } from './buscas-recentes'

const LAVRAS = { id: 3138203, nome: 'Lavras', uf: 'MG' }
const GUAPE = { id: 3128105, nome: 'Guapé', uf: 'MG' }
const PERDOES = { id: 3149903, nome: 'Perdões', uf: 'MG' }
const BH = { id: 3106200, nome: 'Belo Horizonte', uf: 'MG' }

describe('buscas recentes', () => {
  beforeEach(() => localStorage.clear())
  afterEach(() => vi.restoreAllMocks())

  it('começa vazia', () => {
    expect(lerBuscasRecentes()).toEqual([])
  })

  it('guarda a mais recente primeiro e não repete a mesma rota', () => {
    guardarBuscaRecente({ origem: LAVRAS, destino: GUAPE })
    guardarBuscaRecente({ origem: LAVRAS, destino: PERDOES })
    guardarBuscaRecente({ origem: LAVRAS, destino: GUAPE })

    expect(lerBuscasRecentes()).toEqual([
      { origem: LAVRAS, destino: GUAPE },
      { origem: LAVRAS, destino: PERDOES },
    ])
  })

  it('o sentido contrário conta como outra rota', () => {
    guardarBuscaRecente({ origem: LAVRAS, destino: GUAPE })
    guardarBuscaRecente({ origem: GUAPE, destino: LAVRAS })

    expect(lerBuscasRecentes()).toHaveLength(2)
  })

  it('guarda no máximo 3', () => {
    guardarBuscaRecente({ origem: LAVRAS, destino: GUAPE })
    guardarBuscaRecente({ origem: LAVRAS, destino: PERDOES })
    guardarBuscaRecente({ origem: LAVRAS, destino: BH })
    guardarBuscaRecente({ origem: GUAPE, destino: LAVRAS })

    expect(lerBuscasRecentes().map((r) => r.destino.nome)).toEqual([
      'Lavras',
      'Belo Horizonte',
      'Perdões',
    ])
  })

  it('ignora o que estiver guardado fora do formato', () => {
    localStorage.setItem(
      'devolta:buscas-recentes',
      JSON.stringify([{ origem: LAVRAS, destino: GUAPE }, { origem: 'Lavras' }, null]),
    )
    expect(lerBuscasRecentes()).toEqual([{ origem: LAVRAS, destino: GUAPE }])

    localStorage.setItem('devolta:buscas-recentes', 'não é json')
    expect(lerBuscasRecentes()).toEqual([])
  })

  it('limpar apaga a lista', () => {
    guardarBuscaRecente({ origem: LAVRAS, destino: GUAPE })
    limparBuscasRecentes()

    expect(lerBuscasRecentes()).toEqual([])
  })

  it('sem acesso ao armazenamento, não quebra', () => {
    vi.spyOn(Storage.prototype, 'getItem').mockImplementation(() => {
      throw new Error('SecurityError')
    })
    vi.spyOn(Storage.prototype, 'setItem').mockImplementation(() => {
      throw new Error('SecurityError')
    })

    expect(lerBuscasRecentes()).toEqual([])
    expect(guardarBuscaRecente({ origem: LAVRAS, destino: GUAPE })).toEqual([
      { origem: LAVRAS, destino: GUAPE },
    ])
  })
})
