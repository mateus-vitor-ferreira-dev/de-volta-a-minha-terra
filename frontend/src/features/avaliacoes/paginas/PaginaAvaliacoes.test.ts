import { flushPromises, mount } from '@vue/test-utils'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import PaginaAvaliacoes from './PaginaAvaliacoes.vue'

const fetchFalso = vi.fn<typeof fetch>()

function respostaJson(status: number, corpo: unknown): Response {
  return new Response(JSON.stringify(corpo), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}

async function abrir() {
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', name: 'inicio', component: { template: '<p />' } },
      { path: '/avaliacoes', name: 'avaliacoes', component: PaginaAvaliacoes },
    ],
  })
  await router.push('/avaliacoes')
  const pagina = mount(PaginaAvaliacoes, { global: { plugins: [router] } })
  await flushPromises()
  return pagina
}

describe('PaginaAvaliacoes', () => {
  beforeEach(() => vi.stubGlobal('fetch', fetchFalso))

  afterEach(() => {
    vi.unstubAllGlobals()
    fetchFalso.mockReset()
  })

  it('lista pendências e recebidas, envia uma avaliação e remove da fila de pendentes', async () => {
    fetchFalso.mockImplementation(async (entrada, opcoes) => {
      const url = String(entrada)
      if (url === '/api/avaliacoes/pendentes') {
        return respostaJson(200, [
          {
            viagemId: 42,
            origem: { id: 3138203, nome: 'Lavras', uf: 'MG' },
            destino: { id: 3128105, nome: 'Guapé', uf: 'MG' },
            partidaEm: '2026-10-02T20:00:00Z',
            avaliadoId: 7,
            avaliadoNome: 'Ana Souza',
            avaliadoFotoUrl: null,
            papelAvaliado: 'MOTORISTA',
          },
        ])
      }
      if (url === '/api/usuarios/eu/avaliacoes') {
        return respostaJson(200, {
          usuarioId: 9,
          media: 4.5,
          total: 2,
          avaliacoes: [
            {
              id: 1,
              viagemId: 10,
              avaliadorId: 7,
              avaliadorNome: 'Ana Souza',
              avaliadorFotoUrl: null,
              avaliadoId: 9,
              avaliadoNome: 'Bruno Lima',
              nota: 5,
              comentario: 'Excelente companhia!',
              criadoEm: '2026-10-03T12:00:00Z',
            },
          ],
        })
      }
      if (url === '/api/viagens/42/avaliacoes' && opcoes?.method === 'POST') {
        return respostaJson(201, {
          id: 2,
          viagemId: 42,
          avaliadorId: 9,
          avaliadorNome: 'Bruno Lima',
          avaliadorFotoUrl: null,
          avaliadoId: 7,
          avaliadoNome: 'Ana Souza',
          nota: 4,
          comentario: 'Viagem tranquila',
          criadoEm: '2026-10-04T12:00:00Z',
        })
      }
      return respostaJson(200, {})
    })

    const pagina = await abrir()

    expect(pagina.text()).toContain('Ana Souza')
    expect(pagina.text()).toContain('Motorista')
    expect(pagina.text()).toContain('★ 4,5')
    expect(pagina.text()).toContain('Excelente companhia!')

    await pagina.get('button[aria-label="4 estrelas"]').trigger('click')
    await pagina.get('textarea').setValue('Viagem tranquila')
    await pagina.get('form').trigger('submit')
    await flushPromises()

    const chamadaPost = fetchFalso.mock.calls.find(
      ([url, opcoes]) => String(url) === '/api/viagens/42/avaliacoes' && opcoes?.method === 'POST',
    )
    expect(JSON.parse(String(chamadaPost?.[1]?.body))).toEqual({
      avaliadoId: 7,
      nota: 4,
      comentario: 'Viagem tranquila',
    })
    expect(pagina.text()).toContain('Avaliação de Ana Souza enviada com sucesso.')
    expect(pagina.text()).toContain('Você não tem avaliações pendentes no momento.')
  })
})
