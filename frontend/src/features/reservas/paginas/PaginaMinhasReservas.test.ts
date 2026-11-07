import { flushPromises, mount } from '@vue/test-utils'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import type { Reserva } from '../api'
import PaginaMinhasReservas from './PaginaMinhasReservas.vue'

const VIAGEM = {
  id: 42,
  origem: { id: 3138203, nome: 'Lavras', uf: 'MG' },
  destino: { id: 3128105, nome: 'Guapé', uf: 'MG' },
  partidaEm: '2099-10-16T20:00:00Z',
  vagasTotal: 3,
  vagasLivres: 1,
  temDivisaoDeCustos: true,
  precoCentavos: 2500,
  pontoDeEncontro: 'Portaria da UFLA',
  status: 'PUBLICADA',
  motorista: {
    id: 7,
    nome: 'Ana Souza',
    fotoUrl: null,
    curso: null,
    cidadeNatal: null,
    verificacaoUniversitaria: null,
  },
} as const

function reserva(id: number, status: Reserva['status'], viagemCancelada = false): Reserva {
  return {
    id,
    vagas: 2,
    status,
    valorTotalCentavos: 5000,
    criadoEm: '2026-10-01T12:00:00Z',
    passageiro: {
      id: 9,
      nome: 'Bruno Lima',
      fotoUrl: null,
      whatsapp: null,
      verificacaoUniversitaria: null,
    },
    contatoDoMotorista: null,
    viagem: { ...VIAGEM, status: viagemCancelada ? 'CANCELADA' : 'PUBLICADA' },
  }
}

const fetchFalso = vi.fn<typeof fetch>()

async function abrir(reservas: Reserva[]) {
  fetchFalso.mockResolvedValue(
    new Response(JSON.stringify(reservas), {
      status: 200,
      headers: { 'Content-Type': 'application/json' },
    }),
  )
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', name: 'inicio', component: { template: '<p />' } },
      { path: '/buscar', name: 'buscar', component: { template: '<p />' } },
      { path: '/reservas/:id', name: 'reserva', component: { template: '<p />' } },
    ],
  })
  const pagina = mount(PaginaMinhasReservas, { global: { plugins: [router] } })
  await flushPromises()
  return pagina
}

describe('PaginaMinhasReservas', () => {
  beforeEach(() => vi.stubGlobal('fetch', fetchFalso))

  afterEach(() => {
    vi.unstubAllGlobals()
    fetchFalso.mockReset()
  })

  it('lista as reservas com a situação de cada uma escrita, e leva à reserva', async () => {
    const pagina = await abrir([
      reserva(1, 'CONFIRMADA'),
      reserva(2, 'CANCELADA'),
      reserva(3, 'CANCELADA', true),
      reserva(4, 'REMOVIDA'),
    ])

    expect(fetchFalso).toHaveBeenCalledWith('/api/usuarios/eu/reservas', expect.anything())
    const itens = pagina.findAll('li')
    expect(itens).toHaveLength(4)
    expect(itens[0]!.text()).toContain('2 vagas com Ana Souza')
    expect(itens[0]!.text()).toContain('Vaga garantida')
    expect(itens[1]!.text()).toContain('Você cancelou esta reserva')
    expect(itens[2]!.text()).toContain('O motorista cancelou esta viagem')
    expect(itens[3]!.text()).toContain('O motorista tirou você desta viagem')
    expect(itens[0]!.get('a').attributes('href')).toBe('/reservas/1')
  })

  it('sem reservas, convida a buscar carona', async () => {
    const pagina = await abrir([])

    expect(pagina.text()).toContain('Você não tem reservas para os próximos dias.')
    expect(pagina.get('a[href="/buscar"]').text()).toBe('Buscar carona')
  })
})
