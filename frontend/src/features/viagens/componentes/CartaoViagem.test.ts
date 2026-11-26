import { mount } from '@vue/test-utils'
import { describe, expect, it } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import type { ViagemEncontrada } from '../busca'
import CartaoViagem from './CartaoViagem.vue'

const LAVRAS = { id: 3138203, nome: 'Lavras', uf: 'MG' }
const GUAPE = { id: 3128105, nome: 'Guapé', uf: 'MG' }

function viagem(alteracoes: Partial<ViagemEncontrada> = {}): ViagemEncontrada {
  return {
    id: 1,
    origem: LAVRAS,
    destino: GUAPE,
    // 17:30 em Brasília
    partidaEm: '2026-10-16T20:30:00Z',
    vagasLivres: 3,
    temDivisaoDeCustos: true,
    precoCentavos: 3500,
    pontoDeEncontro: 'Portaria principal da UFLA',
    nomeDoMotorista: 'Ana Souza',
    cursoDoMotorista: 'Agronomia',
    cidadeNatalDoMotorista: GUAPE,
    verificacaoUniversitariaDoMotorista: null,
    motoristaId: 7,
    ...alteracoes,
  }
}

function montar(alteracoes: Partial<ViagemEncontrada> = {}, mostrarData = false) {
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [{ path: '/viagens/:id', name: 'viagem', component: { render: () => null } }],
  })
  return mount(CartaoViagem, {
    props: { viagem: viagem(alteracoes), mostrarData },
    global: { plugins: [router] },
  })
}

describe('CartaoViagem', () => {
  it('mostra hora, valor, ponto de encontro, quem leva e as vagas', () => {
    const texto = montar().text()

    expect(texto).toContain('17:30')
    expect(texto).toContain('R$ 35,00')
    expect(texto).toContain('Portaria principal da UFLA')
    expect(texto).toContain('Ana Souza')
    expect(texto).toContain('Agronomia, de Guapé (MG)')
    expect(texto).toContain('3 vagas livres')
  })

  it('mostra o ponto de encontro abaixo do nome do motorista', () => {
    const texto = montar().text()

    expect(texto.indexOf('Ana Souza')).toBeLessThan(texto.indexOf('Portaria principal da UFLA'))
  })

  it('mostra o ponto de encontro inteiro, sem reticências', () => {
    const ponto = 'a'.repeat(200)
    const texto = montar({ pontoDeEncontro: ponto }).text()

    expect(texto).toContain(ponto)
    expect(texto).not.toContain('…')
  })

  it('leva aos detalhes da viagem', () => {
    expect(montar().find('a').attributes('href')).toBe('/viagens/1')
  })

  it('avisa quando resta a última vaga', () => {
    const texto = montar({ vagasLivres: 1 }).text()

    expect(texto).toContain('Última vaga')
    expect(texto).not.toContain('vagas livres')
  })

  it('sem curso, cidade natal e ponto de encontro mostra só o nome', () => {
    const pagina = montar({
      cursoDoMotorista: null,
      cidadeNatalDoMotorista: null,
      pontoDeEncontro: null,
    })

    expect(pagina.text()).toContain('Ana Souza')
    expect(pagina.text()).not.toContain('Agronomia')
    expect(pagina.text()).not.toContain(' de ')
    expect(pagina.text()).not.toContain('Ponto de encontro')
  })

  it('só com o curso não sobra vírgula', () => {
    expect(montar({ cidadeNatalDoMotorista: null }).text()).not.toContain('Agronomia,')
  })

  it('nas datas próximas mostra o dia no topo', () => {
    expect(montar({}, true).text()).toContain('Sexta, 16/10')
    expect(montar().text()).not.toContain('Sexta, 16/10')
  })

  it('mostra o selo do motorista quando ele tem verificação universitária', () => {
    const texto = montar({
      verificacaoUniversitariaDoMotorista: {
        faculdadeId: 592,
        faculdadeNome: 'Universidade Federal de Lavras',
        faculdadeSigla: 'UFLA',
        curso: 'Agronomia',
      },
    }).text()

    expect(texto).toContain('Estudante · Universidade Federal de Lavras')
  })
})
