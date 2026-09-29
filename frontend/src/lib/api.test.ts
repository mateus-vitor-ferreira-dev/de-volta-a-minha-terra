import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'

import { api, ErroDaApi } from './api'

function respostaJson(status: number, corpo: unknown): Response {
  return new Response(JSON.stringify(corpo), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}

describe('api', () => {
  const fetchFalso = vi.fn<typeof fetch>()

  beforeEach(() => {
    vi.stubGlobal('fetch', fetchFalso)
    document.cookie = 'XSRF-TOKEN=; expires=Thu, 01 Jan 1970 00:00:00 GMT'
  })

  afterEach(() => {
    vi.unstubAllGlobals()
    fetchFalso.mockReset()
  })

  it('busca o token CSRF antes da primeira escrita e manda no cabeçalho', async () => {
    fetchFalso.mockImplementation(async (url) => {
      if (url === '/api/csrf') {
        document.cookie = 'XSRF-TOKEN=token-123'
        return respostaJson(200, { token: 'token-123' })
      }
      return respostaJson(200, { id: 1 })
    })

    await api('/sessoes', { method: 'POST', body: '{}' })

    expect(fetchFalso.mock.calls[0]?.[0]).toBe('/api/csrf')
    const cabecalhos = fetchFalso.mock.calls[1]?.[1]?.headers as Headers
    expect(cabecalhos.get('X-XSRF-TOKEN')).toBe('token-123')
    expect(cabecalhos.get('Content-Type')).toBe('application/json')
  })

  it('não pede token CSRF em GET', async () => {
    fetchFalso.mockResolvedValue(respostaJson(200, { id: 1 }))

    await api('/usuarios/eu')

    expect(fetchFalso).toHaveBeenCalledTimes(1)
    expect(fetchFalso.mock.calls[0]?.[0]).toBe('/api/usuarios/eu')
  })

  it('transforma a resposta de erro em ErroDaApi com código e campos', async () => {
    document.cookie = 'XSRF-TOKEN=token-123'
    fetchFalso.mockResolvedValue(
      respostaJson(400, {
        codigo: 'DADOS_INVALIDOS',
        mensagem: 'Confira os campos destacados',
        campos: { email: 'E-mail inválido' },
      }),
    )

    const erro = await api('/sessoes', { method: 'POST', body: '{}' }).catch((e: unknown) => e)

    expect(erro).toBeInstanceOf(ErroDaApi)
    expect(erro).toMatchObject({
      status: 400,
      codigo: 'DADOS_INVALIDOS',
      campos: { email: 'E-mail inválido' },
    })
  })
})
