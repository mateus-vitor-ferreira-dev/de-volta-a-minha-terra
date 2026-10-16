import { flushPromises, mount } from '@vue/test-utils'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import type { Reserva } from '../api'
import PaginaReservaConfirmada from './PaginaReservaConfirmada.vue'

const RESERVA: Reserva = {
  id: 77,
  vagas: 2,
  status: 'CONFIRMADA',
  valorTotalCentavos: 5000,
  criadoEm: '2026-10-01T12:00:00Z',
  passageiroId: 9,
  viagem: {
    id: 42,
    origem: { id: 3138203, nome: 'Lavras', uf: 'MG' },
    destino: { id: 3128105, nome: 'Guapé', uf: 'MG' },
    partidaEm: '2099-10-16T20:00:00Z',
    vagasTotal: 3,
    vagasLivres: 1,
    temDivisaoDeCustos: true,
    precoCentavos: 2500,
    status: 'PUBLICADA',
    motorista: { id: 7, nome: 'Ana Souza', fotoUrl: null, curso: null, cidadeNatal: null },
  },
}

const fetchFalso = vi.fn<typeof fetch>()

function responder(status: number, corpo: unknown) {
  fetchFalso.mockResolvedValue(
    new Response(JSON.stringify(corpo), {
      status,
      headers: { 'Content-Type': 'application/json' },
    }),
  )
}

async function abrir() {
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', name: 'inicio', component: { template: '<p />' } },
      { path: '/reservas/:id', name: 'reserva', component: PaginaReservaConfirmada, props: true },
    ],
  })
  await router.push('/reservas/77')
  const pagina = mount(PaginaReservaConfirmada, {
    props: { id: '77' },
    global: { plugins: [router] },
  })
  await flushPromises()
  return pagina
}

describe('PaginaReservaConfirmada', () => {
  beforeEach(() => vi.stubGlobal('fetch', fetchFalso))

  afterEach(() => {
    vi.unstubAllGlobals()
    fetchFalso.mockReset()
  })

  it('confirma a vaga com a rota, o motorista e o valor total', async () => {
    responder(200, RESERVA)
    const texto = (await abrir()).text()

    expect(fetchFalso).toHaveBeenCalledWith('/api/reservas/77', expect.anything())
    expect(texto).toContain('Sua vaga está garantida')
    expect(texto).toContain('2 vagas reservadas com Ana Souza')
    expect(texto).toContain('Lavras')
    expect(texto).toContain('Guapé')
    expect(texto).toContain('Valor a pagar ao motorista')
    expect(texto).toMatch(/R\$\s50,00/)
  })

  it('mostra "Carona gratuita" quando não há valor', async () => {
    responder(200, { ...RESERVA, vagas: 1, valorTotalCentavos: 0 })
    const texto = (await abrir()).text()

    expect(texto).toContain('1 vaga reservada')
    expect(texto).toContain('Carona gratuita')
    expect(texto).not.toContain('Valor a pagar')
  })

  it('reserva de outra pessoa ou inexistente mostra que não foi encontrada', async () => {
    responder(404, { codigo: 'NAO_ENCONTRADO', mensagem: 'Reserva não encontrada' })

    expect((await abrir()).text()).toContain('Não encontramos esta reserva.')
  })
})
