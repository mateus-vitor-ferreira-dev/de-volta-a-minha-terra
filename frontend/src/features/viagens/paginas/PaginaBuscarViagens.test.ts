import { flushPromises, mount } from '@vue/test-utils'
import { createPinia } from 'pinia'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import { ultimaBusca } from '../busca'
import { guardarBuscaRecente } from '../buscas-recentes'
import PaginaBuscarViagens from './PaginaBuscarViagens.vue'

const LAVRAS = { id: 3138203, nome: 'Lavras', uf: 'MG' }
const GUAPE = { id: 3128105, nome: 'Guapé', uf: 'MG' }
const fetchFalso = vi.fn<typeof fetch>()

async function montar() {
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', name: 'inicio', component: { render: () => null } },
      { path: '/perfil', name: 'perfil', component: { render: () => null } },
      { path: '/buscar', name: 'buscar', component: PaginaBuscarViagens },
      {
        path: '/buscar/resultados',
        name: 'resultados-da-busca',
        component: { render: () => null },
      },
    ],
  })
  await router.push('/buscar')
  const pagina = mount(PaginaBuscarViagens, { global: { plugins: [createPinia(), router] } })
  await flushPromises()
  return { pagina, router }
}

describe('PaginaBuscarViagens', () => {
  beforeEach(() => {
    localStorage.clear()
    fetchFalso.mockReset()
    fetchFalso.mockResolvedValue(
      new Response(JSON.stringify({ codigo: 'NAO_AUTENTICADO' }), {
        status: 401,
        headers: { 'Content-Type': 'application/json' },
      }),
    )
    vi.stubGlobal('fetch', fetchFalso)
    // Segunda-feira, 26/10, 9h em Brasília
    vi.useFakeTimers({ toFake: ['Date'] })
    vi.setSystemTime(new Date('2026-10-26T12:00:00Z'))
  })
  afterEach(() => {
    vi.unstubAllGlobals()
    ultimaBusca.value = null
    vi.useRealTimers()
  })

  it('mostra hoje, amanhã e o fim de semana como atalhos, com hoje escolhido', async () => {
    const { pagina } = await montar()
    const atalhos = pagina.findAll('[aria-label="Atalhos de data"] button')

    expect(atalhos.map((a) => a.text())).toEqual([
      'Hoje26/10',
      'Amanhã27/10',
      'Sex30/10',
      'Sáb31/10',
      'Dom01/11',
    ])
    expect(atalhos[0]?.attributes('aria-pressed')).toBe('true')
    expect(atalhos[2]?.attributes('aria-pressed')).toBe('false')
  })

  it('o atalho muda a data do campo', async () => {
    const { pagina } = await montar()
    const sexta = pagina.findAll('[aria-label="Atalhos de data"] button')[2]!

    await sexta.trigger('click')

    expect(pagina.get<HTMLInputElement>('input[type="date"]').element.value).toBe('2026-10-30')
    expect(sexta.attributes('aria-pressed')).toBe('true')
  })

  it('sem buscas anteriores não mostra a lista de recentes', async () => {
    const { pagina } = await montar()

    expect(pagina.text()).not.toContain('Buscas recentes')
  })

  it('a busca recente preenche a rota e busca com a data escolhida', async () => {
    guardarBuscaRecente({ origem: LAVRAS, destino: GUAPE })
    const { pagina, router } = await montar()

    const recente = pagina.findAll('button').find((b) => b.text().includes('Lavras'))!
    await recente.trigger('click')
    await pagina.findAll('[aria-label="Atalhos de data"] button')[3]!.trigger('click')
    await pagina.get('form').trigger('submit')
    await flushPromises()

    expect(router.currentRoute.value.name).toBe('resultados-da-busca')
    expect(router.currentRoute.value.query).toEqual({
      origem: '3138203',
      destino: '3128105',
      data: '2026-10-31',
    })
  })

  it('limpar apaga as buscas recentes', async () => {
    guardarBuscaRecente({ origem: LAVRAS, destino: GUAPE })
    const { pagina } = await montar()

    await pagina
      .findAll('button')
      .find((b) => b.text() === 'Limpar')!
      .trigger('click')

    expect(pagina.text()).not.toContain('Buscas recentes')
    expect(localStorage.getItem('devolta:buscas-recentes')).toBeNull()
  })

  it('oferece o filtro para pessoa verificada e mantém a opção na busca', async () => {
    const selo = {
      faculdadeId: 592,
      faculdadeNome: 'Universidade Federal de Lavras',
      faculdadeSigla: 'UFLA',
      curso: 'Agronomia',
    }
    // Uma resposta nova a cada chamada: a sessão e o perfil leem o corpo, e ele só pode ser lido uma vez
    fetchFalso.mockImplementation(
      async () =>
        new Response(
          JSON.stringify({
            id: 7,
            nome: 'Ana Souza',
            email: 'ana@email.com',
            fotoUrl: null,
            whatsapp: null,
            curso: 'Agronomia',
            cidadeNatal: null,
            cidadeEstudo: null,
            chavePix: null,
            consumoKmPorLitro: null,
            verificacaoUniversitaria: selo,
          }),
          { status: 200, headers: { 'Content-Type': 'application/json' } },
        ),
    )
    ultimaBusca.value = { origem: LAVRAS, destino: GUAPE, data: '2026-10-30' }

    const { pagina, router } = await montar()

    const filtro = pagina.get<HTMLInputElement>('input[type="checkbox"]')
    expect(pagina.text()).toContain('Só da minha faculdade')
    expect(pagina.text()).toContain('UFLA')
    await filtro.setValue(true)
    await pagina.get('form').trigger('submit')
    await flushPromises()

    expect(router.currentRoute.value.query.soDaMinhaFaculdade).toBe('true')
  })

  it('não exibe nem ativa o filtro para visitante não autenticado', async () => {
    ultimaBusca.value = {
      origem: LAVRAS,
      destino: GUAPE,
      data: '2026-10-30',
      soDaMinhaFaculdade: true,
    }

    const { pagina, router } = await montar()

    expect(pagina.find('input[type="checkbox"]').exists()).toBe(false)
    expect(pagina.text()).not.toContain('Só da minha faculdade')
    await pagina.get('form').trigger('submit')
    await flushPromises()

    expect(router.currentRoute.value.query.soDaMinhaFaculdade).toBeUndefined()
  })

  it('não ativa o filtro para usuário logado sem selo universitário', async () => {
    fetchFalso.mockImplementation(
      async () =>
        new Response(
          JSON.stringify({
            id: 7,
            nome: 'Ana Souza',
            email: 'ana@email.com',
            fotoUrl: null,
            whatsapp: null,
            curso: null,
            cidadeNatal: null,
            cidadeEstudo: null,
            chavePix: null,
            consumoKmPorLitro: null,
            verificacaoUniversitaria: null,
          }),
          { status: 200, headers: { 'Content-Type': 'application/json' } },
        ),
    )
    ultimaBusca.value = {
      origem: LAVRAS,
      destino: GUAPE,
      data: '2026-10-30',
      soDaMinhaFaculdade: true,
    }

    const { pagina, router } = await montar()

    expect(pagina.find('input[type="checkbox"]').exists()).toBe(false)
    expect(pagina.text()).toContain('Verifique seu e-mail universitário no perfil')
    await pagina.get('form').trigger('submit')
    await flushPromises()

    expect(router.currentRoute.value.query.soDaMinhaFaculdade).toBeUndefined()
  })
})
