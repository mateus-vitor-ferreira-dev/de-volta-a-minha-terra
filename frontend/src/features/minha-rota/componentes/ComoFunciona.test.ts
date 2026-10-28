import { mount } from '@vue/test-utils'
import { afterEach, describe, expect, it } from 'vitest'

import ComoFunciona from './ComoFunciona.vue'

function montar() {
  return mount(ComoFunciona, { attachTo: document.body })
}

function painelVisivel(pagina: ReturnType<typeof montar>) {
  return pagina.findAll('[role="tabpanel"]').find((painel) => painel.isVisible())
}

describe('ComoFunciona', () => {
  afterEach(() => {
    document.body.innerHTML = ''
  })

  it('abre no lado de quem pega carona', () => {
    const pagina = montar()
    const [carona, dirigir] = pagina.findAll('[role="tab"]')

    expect(carona?.attributes('aria-selected')).toBe('true')
    expect(dirigir?.attributes('aria-selected')).toBe('false')
    expect(painelVisivel(pagina)?.text()).toContain('Reserve a vaga')
  })

  it('mostra os passos do motorista ao trocar de aba', async () => {
    const pagina = montar()

    await pagina.findAll('[role="tab"]')[1]!.trigger('click')

    expect(painelVisivel(pagina)?.text()).toContain('Anuncie a viagem')
    expect(painelVisivel(pagina)?.attributes('aria-labelledby')).toBe('aba-motorista')
  })

  it('troca de aba pelas setas e leva o foco junto', async () => {
    const pagina = montar()
    const carona = pagina.findAll('[role="tab"]')[0]!

    await carona.trigger('keydown', { key: 'ArrowRight' })

    const dirigir = pagina.findAll('[role="tab"]')[1]!
    expect(dirigir.attributes('aria-selected')).toBe('true')
    expect(dirigir.attributes('tabindex')).toBe('0')
    expect(document.activeElement).toBe(dirigir.element)

    await dirigir.trigger('keydown', { key: 'ArrowRight' })
    expect(pagina.findAll('[role="tab"]')[0]!.attributes('aria-selected')).toBe('true')
  })
})
