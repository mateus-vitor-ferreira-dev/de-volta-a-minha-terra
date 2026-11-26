import { flushPromises, mount } from '@vue/test-utils'
import { afterEach, describe, expect, it } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import TextoLegal from './TextoLegal.vue'

async function montar() {
  const vazia = { render: () => null }
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', name: 'inicio', component: vazia },
      { path: '/cadastro', name: 'cadastro', component: vazia },
    ],
  })
  await router.push('/')
  const pagina = mount(TextoLegal, {
    props: { titulo: 'Termos de uso', versao: 'Versão 1' },
    global: { plugins: [router] },
  })
  await flushPromises()
  return pagina
}

describe('TextoLegal', () => {
  afterEach(() => window.history.replaceState(null, ''))

  it('volta para a tela de onde a pessoa veio', async () => {
    window.history.replaceState({ back: '/cadastro?voltarPara=/viagens/nova' }, '')

    const pagina = await montar()

    expect(pagina.find('a[aria-label="Voltar"]').attributes('href')).toBe(
      '/cadastro?voltarPara=/viagens/nova',
    )
  })

  it('aberta direto pelo link, volta para o início', async () => {
    window.history.replaceState(null, '')

    const pagina = await montar()

    expect(pagina.find('a[aria-label="Voltar"]').attributes('href')).toBe('/')
  })
})
