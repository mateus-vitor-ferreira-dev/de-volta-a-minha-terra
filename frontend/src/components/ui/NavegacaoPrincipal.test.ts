import { mount } from '@vue/test-utils'
import { describe, expect, it } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import NavegacaoPrincipal from './NavegacaoPrincipal.vue'

async function abrirEm(caminho: string) {
  const tela = { template: '<p />' }
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', name: 'inicio', component: tela },
      { path: '/buscar', name: 'buscar', component: tela },
      { path: '/buscar/resultados', name: 'resultados-da-busca', component: tela },
      { path: '/reservas', name: 'minhas-reservas', component: tela },
      { path: '/viagens/minhas', name: 'minhas-viagens', component: tela },
      { path: '/perfil', name: 'perfil', component: tela },
    ],
  })
  await router.push(caminho)
  return mount(NavegacaoPrincipal, { global: { plugins: [router] } })
}

describe('NavegacaoPrincipal', () => {
  it('leva às cinco telas principais', async () => {
    const nav = await abrirEm('/')
    const itens = nav.findAll('li a')
    expect(itens.map((a) => a.text())).toEqual([
      'Início',
      'Buscar',
      'Reservas',
      'Viagens',
      'Perfil',
    ])
    expect(itens.map((a) => a.attributes('href'))).toEqual([
      '/',
      '/buscar',
      '/reservas',
      '/viagens/minhas',
      '/perfil',
    ])
  })

  it('marca a tela atual para o leitor de tela', async () => {
    const nav = await abrirEm('/reservas')
    const atuais = nav.findAll('[aria-current="page"]')
    expect(atuais).toHaveLength(1)
    expect(atuais[0]!.text()).toBe('Reservas')
  })

  it('os resultados da busca contam como a aba Buscar', async () => {
    const nav = await abrirEm('/buscar/resultados?origem=1&destino=2&data=2099-10-23')
    expect(nav.get('[aria-current="page"]').text()).toBe('Buscar')
  })
})
