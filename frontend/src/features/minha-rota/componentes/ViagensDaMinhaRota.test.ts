import { flushPromises, mount } from '@vue/test-utils'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import type { ViagemEncontrada } from '@/features/viagens/busca'

import type { MinhaRota } from '../api'
import ViagensDaMinhaRota from './ViagensDaMinhaRota.vue'

const LAVRAS = { id: 3138203, nome: 'Lavras', uf: 'MG' }
const GUAPE = { id: 3128105, nome: 'Guapé', uf: 'MG' }

function viagem(id: number, partidaEm: string, de = LAVRAS, para = GUAPE): ViagemEncontrada {
  return {
    id,
    origem: de,
    destino: para,
    partidaEm,
    vagasLivres: 2,
    temDivisaoDeCustos: true,
    precoCentavos: 2500,
    pontoDeEncontro: 'Portaria principal da UFLA',
    nomeDoMotorista: 'Ana Souza',
    cursoDoMotorista: 'Agronomia',
    cidadeNatalDoMotorista: GUAPE,
    motoristaId: 7,
    verificacaoUniversitariaDoMotorista: null,
  }
}

const fetchFalso = vi.fn<typeof fetch>()

async function abrir(rota: MinhaRota) {
  fetchFalso.mockResolvedValue(
    new Response(JSON.stringify(rota), {
      status: 200,
      headers: { 'Content-Type': 'application/json' },
    }),
  )
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', name: 'inicio', component: { template: '<p />' } },
      { path: '/perfil', name: 'perfil', component: { template: '<p />' } },
      { path: '/buscar', name: 'buscar', component: { template: '<p />' } },
      { path: '/viagens/:id', name: 'viagem', component: { template: '<p />' } },
      { path: '/buscar/resultados', name: 'resultados-da-busca', component: { template: '<p />' } },
    ],
  })
  const pagina = mount(ViagensDaMinhaRota, { global: { plugins: [router] } })
  await flushPromises()
  return pagina
}

describe('ViagensDaMinhaRota', () => {
  beforeEach(() => vi.stubGlobal('fetch', fetchFalso))

  afterEach(() => {
    vi.unstubAllGlobals()
    fetchFalso.mockReset()
  })

  it('mostra as caronas para casa e de volta, com o dia de cada uma', async () => {
    const pagina = await abrir({
      cidadeNatal: GUAPE,
      cidadeEstudo: LAVRAS,
      // Sexta 23/10 às 17h e às 18h, e domingo 25/10
      paraCasa: [viagem(1, '2099-10-23T20:00:00Z'), viagem(2, '2099-10-23T21:00:00Z')],
      deVolta: [viagem(3, '2099-10-25T21:00:00Z', GUAPE, LAVRAS)],
    })

    expect(fetchFalso).toHaveBeenCalledWith('/api/minha-rota/viagens', expect.anything())
    const [paraCasa, deVolta] = pagina.findAll('h3')
    expect(paraCasa!.text()).toMatch(/Para casa:\s*Lavras\s*→\s*para\s*Guapé/)
    expect(deVolta!.text()).toMatch(/De volta:\s*Guapé\s*→\s*para\s*Lavras/)
    expect(pagina.findAll('a[href^="/viagens/"]').map((a) => a.attributes('href'))).toEqual([
      '/viagens/1',
      '/viagens/2',
      '/viagens/3',
    ])
    // O dia só aparece quando muda: uma vez para as duas viagens da mesma sexta
    expect(pagina.text().match(/sexta, 23\/10/gi)).toHaveLength(1)
    expect(pagina.text()).toContain('Portaria principal da UFLA')
  })

  it('sentido sem carona avisa e oferece buscar outra data na mesma rota', async () => {
    const pagina = await abrir({
      cidadeNatal: GUAPE,
      cidadeEstudo: LAVRAS,
      paraCasa: [viagem(1, '2099-10-23T20:00:00Z')],
      deVolta: [],
    })

    expect(pagina.text()).toContain('Nenhuma carona com vaga nos próximos 30 dias.')
    const busca = pagina
      .findAll('a')
      .find((a) => /Buscar Guapé\s*→\s*para\s*Lavras/.test(a.text()))!
    const url = new URL(busca.attributes('href')!, 'http://app')
    expect(url.pathname).toBe('/buscar/resultados')
    expect(url.searchParams.get('origem')).toBe(String(GUAPE.id))
    expect(url.searchParams.get('destino')).toBe(String(LAVRAS.id))
  })

  it('mesma cidade natal e de estudo leva para a busca, sem rota', async () => {
    const pagina = await abrir({
      cidadeNatal: LAVRAS,
      cidadeEstudo: LAVRAS,
      paraCasa: [],
      deVolta: [],
    })

    expect(pagina.text()).toContain('Você mora e estuda em Lavras')
    expect(pagina.get('a[href="/buscar"]').text()).toBe('Buscar carona')
    expect(pagina.find('nav').exists()).toBe(false)
  })

  it('sem as duas cidades, convida a cadastrar a rota no perfil', async () => {
    const pagina = await abrir({
      cidadeNatal: GUAPE,
      cidadeEstudo: null,
      paraCasa: [],
      deVolta: [],
    })

    expect(pagina.text()).toContain('Diga no perfil de onde você é e onde estuda')
    expect(pagina.get('a[href="/perfil"]').text()).toBe('Cadastrar minha rota')
    expect(pagina.find('h3').exists()).toBe(false)
  })
})
