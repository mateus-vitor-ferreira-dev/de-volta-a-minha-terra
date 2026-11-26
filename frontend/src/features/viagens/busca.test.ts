import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'

import { buscarViagens, lerBuscaDaQuery, paraQuery, validarBusca } from './busca'

const LAVRAS = { id: 3138203, nome: 'Lavras', uf: 'MG' }
const GUAPE = { id: 3128105, nome: 'Guapé', uf: 'MG' }
const HOJE = '2026-10-01'

describe('buscarViagens', () => {
  const fetchFalso = vi.fn<typeof fetch>()

  beforeEach(() => {
    vi.stubGlobal('fetch', fetchFalso)
  })

  afterEach(() => {
    vi.unstubAllGlobals()
    fetchFalso.mockReset()
  })

  it('manda origem, destino e data na query string', async () => {
    fetchFalso.mockResolvedValue(
      new Response(JSON.stringify({ noDia: [], datasProximas: [] }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    await buscarViagens({ origem: LAVRAS.id, destino: GUAPE.id, data: '2026-10-16' })

    expect(fetchFalso.mock.calls[0]?.[0]).toBe(
      '/api/viagens?origem=3138203&destino=3128105&data=2026-10-16',
    )
  })

  it('inclui o filtro de faculdade quando solicitado', async () => {
    fetchFalso.mockResolvedValue(
      new Response(JSON.stringify({ noDia: [], datasProximas: [] }), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    await buscarViagens({
      origem: LAVRAS.id,
      destino: GUAPE.id,
      data: '2026-10-16',
      soDaMinhaFaculdade: true,
    })

    expect(fetchFalso.mock.calls[0]?.[0]).toBe(
      '/api/viagens?origem=3138203&destino=3128105&data=2026-10-16&soDaMinhaFaculdade=true',
    )
  })
})

describe('lerBuscaDaQuery', () => {
  it('lê a busca que paraQuery escreveu', () => {
    const busca = { origem: LAVRAS.id, destino: GUAPE.id, data: '2026-10-16' }

    expect(lerBuscaDaQuery(paraQuery(busca))).toEqual(busca)
  })

  it('preserva o filtro de faculdade no link compartilhável', () => {
    const busca = {
      origem: LAVRAS.id,
      destino: GUAPE.id,
      data: '2026-10-16',
      soDaMinhaFaculdade: true,
    }

    expect(lerBuscaDaQuery(paraQuery(busca))).toEqual(busca)
  })

  it.each([
    [{}],
    [{ origem: '3138203', destino: '3128105' }],
    [{ origem: 'abc', destino: '3128105', data: '2026-10-16' }],
    [{ origem: '3138203', destino: '-1', data: '2026-10-16' }],
    [{ origem: '3138203', destino: '3128105', data: '16/10/2026' }],
    [{ origem: ['3138203', '1'], destino: '3128105', data: '2026-10-16' }],
  ])('recusa a query %o', (query) => {
    expect(lerBuscaDaQuery(query)).toBeNull()
  })
})

describe('validarBusca', () => {
  it('aceita uma busca completa', () => {
    expect(validarBusca({ origem: LAVRAS, destino: GUAPE, data: '2026-10-16' }, HOJE)).toEqual({})
  })

  it('exige origem, destino e data', () => {
    expect(validarBusca({ origem: null, destino: null, data: '' }, HOJE)).toEqual({
      origem: 'Escolha a cidade de origem na lista',
      destino: 'Escolha a cidade de destino na lista',
      data: 'Informe a data',
    })
  })

  it('recusa destino igual à origem e data que já passou', () => {
    expect(validarBusca({ origem: LAVRAS, destino: LAVRAS, data: '2026-09-30' }, HOJE)).toEqual({
      destino: 'O destino precisa ser diferente da origem',
      data: 'Escolha uma data a partir de hoje',
    })
  })
})
