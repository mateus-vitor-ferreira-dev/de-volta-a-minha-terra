import { flushPromises, mount } from '@vue/test-utils'
import { createPinia } from 'pinia'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import { guardarBuscaRecente } from '../buscas-recentes'
import PaginaBuscarViagens from './PaginaBuscarViagens.vue'

const LAVRAS = { id: 3138203, nome: 'Lavras', uf: 'MG' }
const GUAPE = { id: 3128105, nome: 'Guapé', uf: 'MG' }

async function montar() {
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', name: 'inicio', component: { render: () => null } },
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
    // Segunda-feira, 26/10, 9h em Brasília
    vi.useFakeTimers({ toFake: ['Date'] })
    vi.setSystemTime(new Date('2026-10-26T12:00:00Z'))
  })
  afterEach(() => vi.useRealTimers())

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
})
