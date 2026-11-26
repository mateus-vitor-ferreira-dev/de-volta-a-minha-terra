import { flushPromises, mount } from '@vue/test-utils'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'

import PainelVerificacaoUniversitaria from './PainelVerificacaoUniversitaria.vue'

const UFLA = { id: 592, nome: 'Universidade Federal de Lavras', sigla: 'UFLA' }
const UNIFAL = { id: 597, nome: 'Universidade Federal de Alfenas', sigla: 'UNIFAL-MG' }
const fetchFalso = vi.fn<typeof fetch>()

function responder(corpo: unknown) {
  return new Response(JSON.stringify(corpo), {
    status: 200,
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

  it('sugere as faculdades cadastradas e busca entre todas pelo nome ou sigla', async () => {
    fetchFalso.mockImplementation(async (url) =>
      String(url).includes('busca=unifal') ? responder([UNIFAL]) : responder([UFLA]),
    )
    const painel = mount(PainelVerificacaoUniversitaria, { props: { selo: null, curso: null } })
    await flushPromises()

    const select = painel.get<HTMLSelectElement>('select')
    expect(select.element.value).toBe('592')

    await painel.get('input[type="search"]').setValue('unifal')
    await vi.advanceTimersByTimeAsync(300)
    await flushPromises()

    expect(String(fetchFalso.mock.calls.at(-1)?.[0])).toContain('busca=unifal')
    expect(select.text()).toContain('Universidade Federal de Alfenas (UNIFAL-MG)')
    expect(select.element.value).toBe('597')
    expect(painel.get('[role="status"]').text()).toBe(
      '1 faculdade encontrada para "unifal". Confira a escolhida no campo Faculdade.',
    )
  })

  it('avisa quando a busca não acha nenhuma faculdade', async () => {
    fetchFalso.mockImplementation(async (url) =>
      String(url).includes('busca=') ? responder([]) : responder([UFLA]),
    )
    const painel = mount(PainelVerificacaoUniversitaria, { props: { selo: null, curso: null } })
    await flushPromises()

    await painel.get('input[type="search"]').setValue('xyz')
    await vi.advanceTimersByTimeAsync(300)
    await flushPromises()

    expect(painel.get('[role="status"]').text()).toContain(
      'Nenhuma faculdade encontrada para "xyz"',
    )
    expect(painel.get('button[type="submit"]').attributes('disabled')).toBeDefined()
  })
})
