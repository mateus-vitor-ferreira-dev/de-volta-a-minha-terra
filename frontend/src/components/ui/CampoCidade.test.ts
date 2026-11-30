import { flushPromises, mount } from '@vue/test-utils'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'

import { buscarCidades, type CidadeResumo } from '@/lib/cidades'

import CampoCidade from './CampoCidade.vue'

vi.mock('@/lib/cidades', async (original) => ({
  ...(await original<typeof import('@/lib/cidades')>()),
  buscarCidades: vi.fn<typeof buscarCidades>(),
}))

const LAVRAS: CidadeResumo = { id: 3138203, nome: 'Lavras', uf: 'MG' }
const LAVRAS_DO_SUL: CidadeResumo = { id: 4311304, nome: 'Lavras do Sul', uf: 'RS' }
const PERDOES: CidadeResumo = { id: 3149903, nome: 'Perdões', uf: 'MG' }

function montar(modelValue: CidadeResumo | null = null) {
  return mount(CampoCidade, {
    props: { modelValue, rotulo: 'Cidade natal', id: 'cidade-natal' },
    attachTo: document.body,
  })
}

async function digitar(campo: ReturnType<typeof montar>, texto: string) {
  await campo.get('input').setValue(texto)
  vi.advanceTimersByTime(250)
  await flushPromises()
}

describe('CampoCidade', () => {
  const buscarCidadesFalso = vi.mocked(buscarCidades)

  beforeEach(() => {
    vi.useFakeTimers()
    buscarCidadesFalso.mockResolvedValue([LAVRAS, LAVRAS_DO_SUL])
  })

  afterEach(() => {
    vi.useRealTimers()
    buscarCidadesFalso.mockReset()
    document.body.innerHTML = ''
  })

  it('mostra a cidade escolhida como "Nome (UF)" e liga o rótulo ao campo', () => {
    const campo = montar(PERDOES)

    const input = campo.get('input')
    expect(input.element.value).toBe('Perdões (MG)')
    expect(input.attributes('role')).toBe('combobox')
    expect(campo.get('label').attributes('for')).toBe('cidade-natal')
  })

  it('só busca a partir de 2 letras e espera a pessoa parar de digitar', async () => {
    const campo = montar()

    await digitar(campo, 'l')
    expect(buscarCidadesFalso).not.toHaveBeenCalled()

    await campo.get('input').setValue('la')
    await campo.get('input').setValue('lav')
    vi.advanceTimersByTime(250)
    await flushPromises()

    expect(buscarCidadesFalso).toHaveBeenCalledTimes(1)
    expect(buscarCidadesFalso).toHaveBeenCalledWith('lav')
    expect(campo.get('input').attributes('aria-expanded')).toBe('true')
    expect(campo.findAll('[role="option"]').map((opcao) => opcao.text())).toEqual([
      'Lavras (MG)',
      'Lavras do Sul (RS)',
    ])
  })

  it('escolhe com as setas e Enter e emite a cidade', async () => {
    const campo = montar()
    await digitar(campo, 'lav')
    const input = campo.get('input')

    await input.trigger('keydown', { key: 'ArrowDown' })
    expect(input.attributes('aria-activedescendant')).toBe('cidade-natal-lista-4311304')

    await input.trigger('keydown', { key: 'Enter' })

    expect(campo.emitted('update:modelValue')).toEqual([[LAVRAS_DO_SUL]])
    expect(input.element.value).toBe('Lavras do Sul (RS)')
    expect(input.attributes('aria-expanded')).toBe('false')
  })

  it('escolhe com um toque na opção', async () => {
    const campo = montar()
    await digitar(campo, 'lav')

    await campo.findAll('[role="option"]')[0]!.trigger('click')

    expect(campo.emitted('update:modelValue')).toEqual([[LAVRAS]])
  })

  it('apagar o texto limpa a cidade', async () => {
    const campo = montar(LAVRAS)

    await campo.get('input').setValue('')

    expect(campo.emitted('update:modelValue')).toEqual([[null]])
  })

  it('ao sair sem escolher, volta para a cidade atual', async () => {
    const campo = montar(LAVRAS)
    await digitar(campo, 'perd')

    await campo.get('input').trigger('blur')

    expect(campo.get('input').element.value).toBe('Lavras (MG)')
    expect(campo.emitted('update:modelValue')).toBeUndefined()
  })

  it('avisa quando nenhuma cidade é encontrada', async () => {
    buscarCidadesFalso.mockResolvedValue([])
    const campo = montar()

    await digitar(campo, 'xyz')

    expect(campo.text()).toContain('Nenhuma cidade encontrada')
    expect(campo.get('input').attributes('aria-expanded')).toBe('false')
  })

  it('Esc fecha a lista de sugestões', async () => {
    const campo = montar()
    await digitar(campo, 'lav')
    const input = campo.get('input')
    expect(input.attributes('aria-expanded')).toBe('true')

    await input.trigger('keydown', { key: 'Escape' })

    expect(input.attributes('aria-expanded')).toBe('false')
  })
})
