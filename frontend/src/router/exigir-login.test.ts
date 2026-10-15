import { createPinia, setActivePinia } from 'pinia'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import type { RouteLocationNormalized } from 'vue-router'

import { useSessao } from '@/features/autenticacao/composables/useSessao'

import { exigirLogin } from './exigir-login'

function rota(exigeLogin: boolean): RouteLocationNormalized {
  return { fullPath: '/perfil?aba=pix', meta: { exigeLogin } } as unknown as RouteLocationNormalized
}

function respostaJson(status: number, corpo: unknown): Response {
  return new Response(JSON.stringify(corpo), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}

describe('exigirLogin', () => {
  const fetchFalso = vi.fn<typeof fetch>()

  beforeEach(() => {
    setActivePinia(createPinia())
    vi.stubGlobal('fetch', fetchFalso)
  })

  afterEach(() => {
    vi.unstubAllGlobals()
    fetchFalso.mockReset()
  })

  it('deixa passar as rotas públicas sem consultar a sessão', async () => {
    expect(await exigirLogin(rota(false))).toBe(true)
    expect(fetchFalso).not.toHaveBeenCalled()
  })

  it('sem sessão, manda para Entrar com o caminho de volta', async () => {
    fetchFalso.mockResolvedValue(respostaJson(401, { codigo: 'NAO_AUTENTICADO' }))

    expect(await exigirLogin(rota(true))).toEqual({
      name: 'entrar',
      query: { voltarPara: '/perfil?aba=pix' },
    })
  })

  it('com sessão aberta, deixa passar', async () => {
    fetchFalso.mockResolvedValue(respostaJson(200, { id: 1, nome: 'Ana', email: 'ana@email.com' }))

    expect(await exigirLogin(rota(true))).toBe(true)
    expect(useSessao().usuario?.nome).toBe('Ana')
  })
})
