import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { beforeEach, describe, expect, it } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import { useSessao } from '@/features/autenticacao/composables/useSessao'

import PaginaInicial from './PaginaInicial.vue'

async function montarParaVisitante() {
  const pinia = createPinia()
  setActivePinia(pinia)
  useSessao().verificada = true

  const vazia = { render: () => null }
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', name: 'inicio', component: PaginaInicial },
      { path: '/entrar', name: 'entrar', component: vazia },
      { path: '/cadastro', name: 'cadastro', component: vazia },
      { path: '/buscar', name: 'buscar', component: vazia },
      { path: '/viagens/nova', name: 'anunciar-viagem', component: vazia },
      { path: '/termos', name: 'termos', component: vazia },
      { path: '/privacidade', name: 'privacidade', component: vazia },
    ],
  })
  await router.push('/')
  const pagina = mount(PaginaInicial, { global: { plugins: [pinia, router] } })
  await flushPromises()
  return pagina
}

function linksCom(pagina: Awaited<ReturnType<typeof montarParaVisitante>>, texto: string) {
  return pagina.findAll('a').filter((link) => link.text().trim() === texto)
}

describe('PaginaInicial, para o visitante', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('oferece criar conta no cabeçalho e junto das ações', async () => {
    const pagina = await montarParaVisitante()

    const criarConta = linksCom(pagina, 'Criar conta')
    expect(criarConta).toHaveLength(2)
    expect(criarConta.every((link) => link.attributes('href') === '/cadastro')).toBe(true)
    expect(pagina.find('header').text()).toContain('Entrar')
  })

  it('leva quem vai dirigir ao cadastro, voltando depois para o anúncio', async () => {
    const pagina = await montarParaVisitante()

    const [dirigir] = linksCom(pagina, 'Vou dirigir: anunciar viagem')
    expect(dirigir?.attributes('href')).toBe('/cadastro?voltarPara=/viagens/nova')
  })
})
