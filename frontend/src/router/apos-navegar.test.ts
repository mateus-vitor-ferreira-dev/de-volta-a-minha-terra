import { afterEach, describe, expect, it } from 'vitest'
import type { RouteLocationNormalized } from 'vue-router'

import { aposNavegar, tituloDaAba } from './apos-navegar'

function rota(path: string, titulo?: string, primeiraCarga = false): RouteLocationNormalized {
  return {
    path,
    meta: { titulo },
    matched: primeiraCarga ? [] : [{}],
  } as unknown as RouteLocationNormalized
}

describe('aposNavegar', () => {
  afterEach(() => {
    document.body.innerHTML = ''
  })

  it('põe o nome da tela na aba, e só o nome do app no início', () => {
    expect(tituloDaAba(rota('/buscar', 'Buscar carona'))).toBe(
      'Buscar carona — De volta à minha terra',
    )
    expect(tituloDaAba(rota('/'))).toBe('De volta à minha terra')
  })

  it('leva o foco ao título da tela nova', async () => {
    document.body.innerHTML = '<a href="/buscar">Buscar</a><h1>Buscar carona</h1>'
    document.querySelector('a')!.focus()

    await aposNavegar(rota('/buscar', 'Buscar carona'), rota('/'))

    expect(document.activeElement?.tagName).toBe('H1')
    expect(document.title).toBe('Buscar carona — De volta à minha terra')
  })

  it('na primeira carga e quando só a consulta muda, não mexe no foco', async () => {
    document.body.innerHTML = '<input><h1>Resultados</h1>'
    document.querySelector('input')!.focus()

    await aposNavegar(rota('/buscar/resultados', 'Resultados'), rota('/', undefined, true))
    expect(document.activeElement?.tagName).toBe('INPUT')

    await aposNavegar(rota('/buscar/resultados', 'Resultados'), rota('/buscar/resultados'))
    expect(document.activeElement?.tagName).toBe('INPUT')
  })
})
