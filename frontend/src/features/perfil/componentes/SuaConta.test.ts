import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import { useSessao } from '@/features/autenticacao/composables/useSessao'

import SuaConta from './SuaConta.vue'

const fetchFalso = vi.fn<typeof fetch>()

function responder(status: number, corpo?: unknown) {
  fetchFalso.mockResolvedValue(
    corpo === undefined
      ? new Response(null, { status })
      : new Response(JSON.stringify(corpo), {
          status,
          headers: { 'Content-Type': 'application/json' },
        }),
  )
}

async function abrir() {
  const pinia = createPinia()
  setActivePinia(pinia)
  useSessao().usuario = { id: 9, nome: 'Bruno', email: 'bruno@email.com' } as never
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', name: 'inicio', component: { template: '<p />' } },
      { path: '/perfil', name: 'perfil', component: SuaConta },
      { path: '/privacidade', name: 'privacidade', component: { template: '<p />' } },
      { path: '/conta-excluida', name: 'conta-excluida', component: { template: '<p />' } },
    ],
  })
  await router.push('/perfil')
  const pagina = mount(SuaConta, { global: { plugins: [pinia, router] } })
  return Object.assign(pagina, { router })
}

describe('SuaConta', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', fetchFalso)
    // O <dialog> modal não existe no jsdom: o teste abre e fecha pelo atributo
    HTMLDialogElement.prototype.showModal = function () {
      this.open = true
    }
    HTMLDialogElement.prototype.close = function () {
      this.open = false
    }
  })

  afterEach(() => {
    vi.unstubAllGlobals()
    fetchFalso.mockReset()
  })

  it('sai da conta e volta ao início', async () => {
    responder(204)
    const pagina = await abrir()

    await pagina
      .findAll('button')
      .find((b) => b.text() === 'Sair da conta')!
      .trigger('click')
    await flushPromises()

    expect(useSessao().usuario).toBeNull()
    expect(pagina.router.currentRoute.value.name).toBe('inicio')
  })

  it('exclui a conta com a senha e leva à tela de conta excluída', async () => {
    responder(204)
    const pagina = await abrir()

    await pagina
      .findAll('button')
      .find((b) => b.text() === 'Excluir minha conta')!
      .trigger('click')
    const dialogo = pagina.get('dialog')
    expect(dialogo.attributes('open')).toBeDefined()
    await dialogo.get('input[type="password"]').setValue('senha-segura')
    await dialogo.get('form').trigger('submit')
    await flushPromises()

    const [url, opcoes] = fetchFalso.mock.calls.find(([u]) => String(u) === '/api/usuarios/eu')!
    expect(String(url)).toBe('/api/usuarios/eu')
    expect(opcoes?.method).toBe('DELETE')
    expect(JSON.parse(String(opcoes?.body))).toEqual({ senha: 'senha-segura' })
    expect(useSessao().usuario).toBeNull()
    expect(pagina.router.currentRoute.value.name).toBe('conta-excluida')
  })

  it('sem senha, avisa e não chama a API', async () => {
    const pagina = await abrir()

    await pagina
      .findAll('button')
      .find((b) => b.text() === 'Excluir minha conta')!
      .trigger('click')
    await pagina.get('dialog form').trigger('submit')

    expect(pagina.get('dialog').text()).toContain('Digite sua senha para confirmar')
    expect(fetchFalso).not.toHaveBeenCalled()
  })

  it('senha errada mostra o erro no campo e mantém a conta', async () => {
    responder(400, {
      codigo: 'DADOS_INVALIDOS',
      mensagem: 'Confira os campos destacados',
      campos: { senha: 'Senha incorreta' },
    })
    const pagina = await abrir()

    await pagina
      .findAll('button')
      .find((b) => b.text() === 'Excluir minha conta')!
      .trigger('click')
    await pagina.get('dialog input[type="password"]').setValue('errada')
    await pagina.get('dialog form').trigger('submit')
    await flushPromises()

    expect(pagina.get('dialog').text()).toContain('Senha incorreta')
    expect(pagina.get('dialog').attributes('open')).toBeDefined()
    expect(useSessao().usuario).not.toBeNull()
  })
})
