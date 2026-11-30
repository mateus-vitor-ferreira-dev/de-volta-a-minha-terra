import { flushPromises, mount } from '@vue/test-utils'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'

import PainelVerificacaoUniversitaria from './PainelVerificacaoUniversitaria.vue'

const UFLA = { id: 592, nome: 'Universidade Federal de Lavras', sigla: 'UFLA' }
const USP = { id: 55, nome: 'Universidade de São Paulo', sigla: 'USP' }
const UNIFAL = { id: 597, nome: 'Universidade Federal de Alfenas', sigla: 'UNIFAL-MG' }
const fetchFalso = vi.fn<typeof fetch>()

function responder(corpo: unknown, status = 200) {
  return new Response(JSON.stringify(corpo), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}

describe('PainelVerificacaoUniversitaria', () => {
  beforeEach(() => {
    vi.useFakeTimers()
    fetchFalso.mockReset()
    vi.stubGlobal('fetch', fetchFalso)
  })
  afterEach(() => {
    vi.unstubAllGlobals()
    vi.useRealTimers()
  })

  it('usa um único combobox de faculdade, sugere cadastradas, busca e envia a escolhida', async () => {
    fetchFalso.mockImplementation(async (url, opcoes) => {
      if (String(url) === '/api/verificacoes-universitarias' && opcoes?.method === 'POST') {
        return responder({ mensagem: 'Enviamos um link de confirmação.' }, 202)
      }
      return String(url).includes('busca=unifal') ? responder([UNIFAL]) : responder([UFLA, USP])
    })
    const painel = mount(PainelVerificacaoUniversitaria, { props: { selo: null, curso: null } })

    expect(painel.find('select').exists()).toBe(false)
    expect(painel.find('input[type="search"]').exists()).toBe(false)

    const combobox = painel.get<HTMLInputElement>('input[role="combobox"]')
    await combobox.trigger('focus')
    await flushPromises()

    expect(painel.findAll('[role="option"]').map((o) => o.text())).toEqual([
      'Universidade Federal de Lavras (UFLA)',
      'Universidade de São Paulo (USP)',
    ])

    await combobox.setValue('unifal')
    await vi.advanceTimersByTimeAsync(250)
    await flushPromises()

    expect(String(fetchFalso.mock.calls.at(-1)?.[0])).toContain('busca=unifal')
    expect(painel.get('[role="status"]').text()).toContain('1 faculdade encontrada para "unifal"')

    await combobox.trigger('keydown', { key: 'Enter' })
    expect(combobox.element.value).toBe('Universidade Federal de Alfenas (UNIFAL-MG)')

    await painel.get('input[type="email"]').setValue('aluno@unifal-mg.edu.br')
    await painel.get('input[placeholder="Ex.: Engenharia Ambiental"]').setValue('Agronomia')
    await painel.get('form').trigger('submit')
    await flushPromises()

    const chamadaPost = fetchFalso.mock.calls.find(
      ([url, opcoes]) =>
        String(url) === '/api/verificacoes-universitarias' && opcoes?.method === 'POST',
    )
    expect(JSON.parse(String(chamadaPost?.[1]?.body))).toEqual({
      emailInstitucional: 'aluno@unifal-mg.edu.br',
      faculdadeId: 597,
      curso: 'Agronomia',
    })
  })

  it('avisa quando a busca não acha nenhuma faculdade e mantém o envio desabilitado', async () => {
    fetchFalso.mockImplementation(async (url) =>
      String(url).includes('busca=') ? responder([]) : responder([UFLA, USP]),
    )
    const painel = mount(PainelVerificacaoUniversitaria, { props: { selo: null, curso: null } })

    await painel.get('input[role="combobox"]').setValue('xyz')
    await vi.advanceTimersByTimeAsync(250)
    await flushPromises()

    expect(painel.get('[role="status"]').text()).toContain(
      'Nenhuma faculdade encontrada para "xyz"',
    )
    expect(painel.get('button[type="submit"]').attributes('disabled')).toBeDefined()
  })
})
