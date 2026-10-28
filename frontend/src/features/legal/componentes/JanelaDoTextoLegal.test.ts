import { flushPromises, mount } from '@vue/test-utils'
import { beforeEach, describe, expect, it } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import JanelaDoTextoLegal from './JanelaDoTextoLegal.vue'

async function montar() {
  const vazia = { render: () => null }
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/cadastro', name: 'cadastro', component: vazia },
      { path: '/termos', name: 'termos', component: vazia },
      { path: '/privacidade', name: 'privacidade', component: vazia },
    ],
  })
  await router.push('/cadastro')
  const janela = mount(JanelaDoTextoLegal, { global: { plugins: [router] } })
  return { janela, router }
}

describe('JanelaDoTextoLegal', () => {
  beforeEach(() => {
    // O <dialog> modal não existe no jsdom: o teste abre e fecha pelo atributo
    HTMLDialogElement.prototype.showModal = function () {
      this.open = true
    }
    HTMLDialogElement.prototype.close = function () {
      this.open = false
    }
  })

  it('abre o texto pedido por cima da tela', async () => {
    const { janela } = await montar()

    await janela.vm.abrir('termos')
    await flushPromises()

    const dialogo = janela.find('dialog')
    expect(dialogo.element.open).toBe(true)
    expect(dialogo.find('h2').text()).toBe('Termos de uso')
    expect(dialogo.text()).toContain('O app não presta serviço de transporte')
  })

  it('o link para a privacidade troca o texto sem sair do cadastro', async () => {
    const { janela, router } = await montar()
    await janela.vm.abrir('termos')
    await flushPromises()

    const link = janela
      .findAll('button')
      .find((botao) => botao.text() === 'política de privacidade')
    await link!.trigger('click')
    await flushPromises()

    expect(janela.find('dialog h2').text()).toBe('Privacidade')
    expect(janela.find('dialog').element.open).toBe(true)
    expect(router.currentRoute.value.name).toBe('cadastro')
  })

  it('fecha pelo botão de voltar ao cadastro', async () => {
    const { janela } = await montar()
    await janela.vm.abrir('privacidade')

    const voltar = janela.findAll('button').find((botao) => botao.text() === 'Voltar ao cadastro')
    await voltar!.trigger('click')

    expect(janela.find('dialog').element.open).toBe(false)
  })
})
