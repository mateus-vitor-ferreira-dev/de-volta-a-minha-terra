import { flushPromises, mount } from '@vue/test-utils'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'

import { buscarFaculdades, type FaculdadeResumo } from '../api'
import CampoFaculdade from './CampoFaculdade.vue'

vi.mock('../api', async (original) => ({
  ...(await original<typeof import('../api')>()),
  buscarFaculdades: vi.fn<typeof buscarFaculdades>(),
}))

const UFLA: FaculdadeResumo = {
  id: 592,
  nome: 'Universidade Federal de Lavras',
  sigla: 'UFLA',
}
const USP: FaculdadeResumo = {
  id: 55,
  nome: 'Universidade de São Paulo',
  sigla: 'USP',
}
const UNIFAL: FaculdadeResumo = {
  id: 597,
  nome: 'Universidade Federal de Alfenas',
  sigla: 'UNIFAL-MG',
}
const SEM_SIGLA: FaculdadeResumo = {
  id: 901,
  nome: 'Faculdade Exemplo de Minas',
  sigla: null,
}

function montar(modelValue: FaculdadeResumo | null = null) {
  return mount(CampoFaculdade, {
    props: { modelValue, id: 'faculdade-verificacao' },
    attachTo: document.body,
  })
}

async function digitar(campo: ReturnType<typeof montar>, texto: string) {
  await campo.get('input').setValue(texto)
  vi.advanceTimersByTime(250)
  await flushPromises()
}

describe('CampoFaculdade', () => {
  const buscarFaculdadesFalso = vi.mocked(buscarFaculdades)

  beforeEach(() => {
    vi.useFakeTimers()
    buscarFaculdadesFalso.mockImplementation(async (busca = '') => {
      if (!busca.trim()) return [UFLA, USP]
      if (busca.toLowerCase().includes('unifal')) return [UNIFAL]
      if (busca.toLowerCase().includes('exemplo')) return [SEM_SIGLA]
      return []
    })
  })

  afterEach(() => {
    vi.useRealTimers()
    buscarFaculdadesFalso.mockReset()
    document.body.innerHTML = ''
  })

  it('mostra a faculdade escolhida como "Nome (SIGLA)" e liga o rótulo ao combobox', () => {
    const campo = montar(UFLA)

    const input = campo.get('input')
    expect(input.element.value).toBe('Universidade Federal de Lavras (UFLA)')
    expect(input.attributes('role')).toBe('combobox')
    expect(campo.get('label').attributes('for')).toBe('faculdade-verificacao')
  })

  it('sem sigla, mostra apenas o nome da faculdade', () => {
    const campo = montar(SEM_SIGLA)

    expect(campo.get('input').element.value).toBe('Faculdade Exemplo de Minas')
  })

  it('sem busca, ao focar sugere as faculdades com domínio cadastrado e anuncia ao leitor de tela', async () => {
    const campo = montar()
    const input = campo.get('input')

    await input.trigger('focus')
    await flushPromises()

    expect(buscarFaculdadesFalso).toHaveBeenCalledWith('')
    expect(input.attributes('aria-expanded')).toBe('true')
    expect(campo.findAll('[role="option"]').map((opcao) => opcao.text())).toEqual([
      'Universidade Federal de Lavras (UFLA)',
      'Universidade de São Paulo (USP)',
    ])
    expect(campo.get('[role="status"]').text()).toContain('2 faculdades encontradas')
  })

  it('busca pelo nome ou sigla após parar de digitar e anuncia quantas foram encontradas', async () => {
    const campo = montar()

    await campo.get('input').setValue('uni')
    await campo.get('input').setValue('unifal')
    vi.advanceTimersByTime(250)
    await flushPromises()

    expect(buscarFaculdadesFalso).toHaveBeenCalledTimes(1)
    expect(buscarFaculdadesFalso).toHaveBeenCalledWith('unifal')
    expect(campo.findAll('[role="option"]').map((opcao) => opcao.text())).toEqual([
      'Universidade Federal de Alfenas (UNIFAL-MG)',
    ])
    expect(campo.get('[role="status"]').text()).toContain('1 faculdade encontrada para "unifal"')
  })

  it('escolhe com as setas e Enter e emite a faculdade selecionada', async () => {
    const campo = montar()
    const input = campo.get('input')
    await input.trigger('focus')
    await flushPromises()

    await input.trigger('keydown', { key: 'ArrowDown' })
    expect(input.attributes('aria-activedescendant')).toBe('faculdade-verificacao-lista-55')

    await input.trigger('keydown', { key: 'ArrowUp' })
    expect(input.attributes('aria-activedescendant')).toBe('faculdade-verificacao-lista-592')

    await input.trigger('keydown', { key: 'Enter' })

    expect(campo.emitted('update:modelValue')).toEqual([[UFLA]])
    expect(input.element.value).toBe('Universidade Federal de Lavras (UFLA)')
    expect(input.attributes('aria-expanded')).toBe('false')
  })

  it('Esc fecha a lista e seta para baixo abre novamente', async () => {
    const campo = montar()
    const input = campo.get('input')
    await input.trigger('focus')
    await flushPromises()
    expect(input.attributes('aria-expanded')).toBe('true')

    await input.trigger('keydown', { key: 'Escape' })
    expect(input.attributes('aria-expanded')).toBe('false')

    await input.trigger('keydown', { key: 'ArrowDown' })
    await flushPromises()
    expect(input.attributes('aria-expanded')).toBe('true')
  })

  it('escolhe com um toque na opção', async () => {
    const campo = montar()
    await digitar(campo, 'unifal')

    await campo.findAll('[role="option"]')[0]!.trigger('click')

    expect(campo.emitted('update:modelValue')).toEqual([[UNIFAL]])
    expect(campo.get('input').element.value).toBe('Universidade Federal de Alfenas (UNIFAL-MG)')
  })

  it('apagar o texto limpa a escolha e volta a sugerir as faculdades cadastradas', async () => {
    const campo = montar(UFLA)

    await campo.get('input').setValue('')
    await flushPromises()

    expect(campo.emitted('update:modelValue')).toEqual([[null]])
    expect(buscarFaculdadesFalso).toHaveBeenCalledWith('')
    expect(campo.get('input').attributes('aria-expanded')).toBe('true')
  })

  it('ao sair sem escolher, volta para a faculdade escolhida antes', async () => {
    const campo = montar(UFLA)
    await digitar(campo, 'unifal')

    await campo.get('input').trigger('blur')

    expect(campo.get('input').element.value).toBe('Universidade Federal de Lavras (UFLA)')
    expect(campo.emitted('update:modelValue')).toBeUndefined()
  })

  it('avisa para leitor de tela quando nenhuma faculdade é encontrada', async () => {
    const campo = montar()

    await digitar(campo, 'xyz')

    expect(campo.get('[role="status"]').text()).toContain('Nenhuma faculdade encontrada para "xyz"')
    expect(campo.get('input').attributes('aria-expanded')).toBe('false')
  })
})
