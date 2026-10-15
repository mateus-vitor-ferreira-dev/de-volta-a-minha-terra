import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'

import { buscarCidades, formatarCidade } from './cidades'

describe('cidades', () => {
  const fetchFalso = vi.fn<typeof fetch>()

  beforeEach(() => {
    vi.stubGlobal('fetch', fetchFalso)
  })

  afterEach(() => {
    vi.unstubAllGlobals()
    fetchFalso.mockReset()
  })

  it('busca pelo trecho digitado, sem espaços em volta e codificado na URL', async () => {
    fetchFalso.mockResolvedValue(
      new Response(JSON.stringify([{ id: 3162500, nome: 'São João del Rei', uf: 'MG' }]), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      }),
    )

    const cidades = await buscarCidades('  são joão ')

    expect(fetchFalso.mock.calls[0]?.[0]).toBe('/api/cidades?busca=s%C3%A3o%20jo%C3%A3o')
    expect(cidades).toEqual([{ id: 3162500, nome: 'São João del Rei', uf: 'MG' }])
  })

  it('mostra a cidade como "Nome (UF)"', () => {
    expect(formatarCidade({ id: 3138203, nome: 'Lavras', uf: 'MG' })).toBe('Lavras (MG)')
  })
})
