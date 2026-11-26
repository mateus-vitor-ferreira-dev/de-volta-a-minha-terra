import { flushPromises, mount } from '@vue/test-utils'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import { listarMinhasReservas, type Reserva } from '@/features/reservas/api'
import { listarMinhasViagens, type Viagem } from '@/features/viagens/api'

import ProximaViagem from './ProximaViagem.vue'

vi.mock('@/features/reservas/api', () => ({
  listarMinhasReservas: vi.fn<typeof listarMinhasReservas>(),
}))
vi.mock('@/features/viagens/api', () => ({
  listarMinhasViagens: vi.fn<typeof listarMinhasViagens>(),
}))

const LAVRAS = { id: 3138203, nome: 'Lavras', uf: 'MG' }
const GUAPE = { id: 3128105, nome: 'Guapé', uf: 'MG' }

function viagem(alteracoes: Partial<Viagem> = {}): Viagem {
  return {
    id: 1,
    origem: LAVRAS,
    destino: GUAPE,
    // Sexta, 30/10, 17:30 em Brasília
    partidaEm: '2026-10-30T20:30:00Z',
    vagasTotal: 3,
    vagasLivres: 2,
    temDivisaoDeCustos: true,
    precoCentavos: 3500,
    pontoDeEncontro: 'Portaria principal da UFLA',
    status: 'PUBLICADA',
    motorista: {
      id: 1,
      nome: 'Ana Paula Rezende',
      fotoUrl: null,
      curso: null,
      cidadeNatal: null,
      verificacaoUniversitaria: null,
    },
    ...alteracoes,
  }
}

function reserva(v: Viagem): Reserva {
  return {
    id: 10,
    vagas: 2,
    status: 'CONFIRMADA',
    valorTotalCentavos: 7000,
    criadoEm: '2026-10-20T12:00:00Z',
    passageiro: {
      id: 3,
      nome: 'Júlia',
      fotoUrl: null,
      whatsapp: null,
      verificacaoUniversitaria: null,
    },
    contatoDoMotorista: null,
    viagem: v,
  }
}

async function montar(reservas: Reserva[], viagens: Viagem[]) {
  vi.mocked(listarMinhasReservas).mockResolvedValue(reservas)
  vi.mocked(listarMinhasViagens).mockResolvedValue(viagens)
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/reservas/:id', name: 'reserva', component: { render: () => null } },
      { path: '/viagens/:id', name: 'viagem', component: { render: () => null } },
    ],
  })
  const componente = mount(ProximaViagem, { global: { plugins: [router] } })
  await flushPromises()
  return componente
}

describe('ProximaViagem', () => {
  afterEach(() => vi.resetAllMocks())

  it('de passageiro: rota, partida, ponto de encontro e com quem vai, levando à reserva', async () => {
    const componente = await montar([reserva(viagem())], [])

    expect(componente.text()).toContain('Sua próxima viagem')
    expect(componente.text()).toContain('Guapé')
    expect(componente.text()).toContain('Sexta, 30/10, às 17:30')
    expect(componente.text()).toContain('Portaria principal da UFLA')
    expect(componente.text()).toContain('2 vagas com Ana Paula Rezende')
    expect(componente.get('a').attributes('href')).toBe('/reservas/10')
  })

  it('de motorista: quantas vagas já foram reservadas, levando à viagem', async () => {
    const componente = await montar([], [viagem({ id: 7 })])

    expect(componente.text()).toContain('Você dirige: 1 de 3 vagas reservadas')
    expect(componente.get('a').attributes('href')).toBe('/viagens/7')
  })

  it('de motorista sem reservas ainda', async () => {
    const componente = await montar([], [viagem({ vagasLivres: 3 })])

    expect(componente.text()).toContain('Você dirige: nenhuma vaga reservada ainda')
  })

  it('sem viagem marcada, não aparece', async () => {
    const componente = await montar([], [])

    expect(componente.text()).toBe('')
  })

  it('se a consulta falhar, não aparece', async () => {
    vi.mocked(listarMinhasReservas).mockRejectedValue(new Error('rede'))
    vi.mocked(listarMinhasViagens).mockResolvedValue([viagem()])
    const router = createRouter({ history: createMemoryHistory(), routes: [] })
    const componente = mount(ProximaViagem, { global: { plugins: [router] } })
    await flushPromises()

    expect(componente.text()).toBe('')
  })
})
