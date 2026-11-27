import { flushPromises, mount } from '@vue/test-utils'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import { ErroDaApi } from '@/lib/api'

import { buscarViagens, type ResultadoDaBusca, type ViagemEncontrada } from '../busca'
import PaginaResultadosDaBusca from './PaginaResultadosDaBusca.vue'

vi.mock('../busca', async (original) => ({
  ...(await original<typeof import('../busca')>()),
  buscarViagens: vi.fn<typeof buscarViagens>(),
}))

const LAVRAS = { id: 3138203, nome: 'Lavras', uf: 'MG' }
const GUAPE = { id: 3128105, nome: 'Guapé', uf: 'MG' }

function viagem(id: number, partidaEm: string, alteracoes: Partial<ViagemEncontrada> = {}) {
  return {
    id,
    origem: LAVRAS,
    destino: GUAPE,
    partidaEm,
    vagasLivres: 3,
    temDivisaoDeCustos: true,
    precoCentavos: 2500,
    pontoDeEncontro: 'Portaria principal da UFLA',
    nomeDoMotorista: 'Ana Souza',
    cursoDoMotorista: 'Agronomia',
    cidadeNatalDoMotorista: GUAPE,
    verificacaoUniversitariaDoMotorista: null,
    motoristaId: 7,
    ...alteracoes,
  }
}

function resultado(alteracoes: Partial<ResultadoDaBusca>): ResultadoDaBusca {
  return {
    origem: LAVRAS,
    destino: GUAPE,
    data: '2026-10-16',
    soDaMinhaFaculdade: false,
    noDia: [],
    datasProximas: [],
    ...alteracoes,
  }
}

async function montar(query = '?origem=3138203&destino=3128105&data=2026-10-16') {
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/buscar', name: 'buscar', component: { render: () => null } },
      { path: '/buscar/resultados', name: 'resultados', component: PaginaResultadosDaBusca },
      { path: '/viagens/:id', name: 'viagem', component: { render: () => null } },
    ],
  })
  await router.push(`/buscar/resultados${query}`)
  const pagina = mount(PaginaResultadosDaBusca, { global: { plugins: [router] } })
  await flushPromises()
  return pagina
}

describe('PaginaResultadosDaBusca', () => {
  const buscarViagensFalso = vi.mocked(buscarViagens)

  afterEach(() => {
    buscarViagensFalso.mockReset()
  })

  it('busca com os parâmetros da URL e lista as viagens do dia com link para os detalhes', async () => {
    buscarViagensFalso.mockResolvedValue(
      resultado({
        noDia: [
          viagem(7, '2026-10-16T20:00:00Z'),
          viagem(8, '2026-10-16T22:00:00Z', {
            precoCentavos: 0,
            vagasLivres: 1,
            pontoDeEncontro: null,
          }),
        ],
      }),
    )

    const pagina = await montar()

    expect(buscarViagensFalso).toHaveBeenCalledWith({
      origem: 3138203,
      destino: 3128105,
      data: '2026-10-16',
    })
    expect(pagina.get('h1').text()).toBe('Lavras → Guapé')
    expect(pagina.text()).toContain('Sexta, 16/10')
    const cartoes = pagina.findAll('li')
    expect(cartoes).toHaveLength(2)
    expect(cartoes[0]?.text()).toContain('17:00')
    expect(cartoes[0]?.text()).toContain('Ana Souza')
    expect(cartoes[0]?.text()).toContain('3 vagas livres')
    expect(cartoes[0]?.text()).toContain('Portaria principal da UFLA')
    expect(cartoes[1]?.text()).toContain('Carona gratuita')
    expect(cartoes[1]?.text()).toContain('Última vaga')
    expect(cartoes[1]?.text()).not.toContain('Ponto de encontro')
    expect(cartoes[0]?.get('a').attributes('href')).toBe('/viagens/7')
    expect(pagina.text()).not.toContain('Nenhuma viagem')
  })

  it('sem viagem no dia, avisa e mostra as datas próximas com a data no cartão', async () => {
    buscarViagensFalso.mockResolvedValue(
      resultado({
        datasProximas: [viagem(5, '2026-10-15T20:00:00Z'), viagem(6, '2026-10-17T15:00:00Z')],
      }),
    )

    const pagina = await montar()

    expect(pagina.text()).toContain('Não encontramos viagens na sexta.')
    expect(pagina.text()).toContain('Confira as opções em datas próximas na mesma rota')
    const cartoes = pagina.findAll('li')
    expect(cartoes[0]?.text()).toContain('Quinta, 15/10')
    expect(cartoes[1]?.text()).toContain('Sábado, 17/10')
  })

  it('sem nada na rota, diz que nenhuma viagem foi encontrada', async () => {
    buscarViagensFalso.mockResolvedValue(resultado({}))

    const pagina = await montar()

    expect(pagina.text()).toContain('Nenhuma viagem encontrada')
    expect(pagina.findAll('li')).toHaveLength(0)
  })

  it('com a URL incompleta, não chama a API e oferece uma nova busca', async () => {
    const pagina = await montar('?origem=3138203')

    expect(buscarViagensFalso).not.toHaveBeenCalled()
    expect(pagina.get('[role="alert"]').text()).toContain('incompleto')
    expect(pagina.text()).toContain('Fazer nova busca')
  })

  it('mostra o filtro ativo quando a busca é só da mesma faculdade', async () => {
    buscarViagensFalso.mockResolvedValue(
      resultado({
        soDaMinhaFaculdade: true,
        noDia: [viagem(9, '2026-10-16T20:00:00Z')],
      }),
    )

    const pagina = await montar(
      '?origem=3138203&destino=3128105&data=2026-10-16&soDaMinhaFaculdade=true',
    )

    expect(buscarViagensFalso).toHaveBeenCalledWith({
      origem: 3138203,
      destino: 3128105,
      data: '2026-10-16',
      soDaMinhaFaculdade: true,
    })
    expect(pagina.text()).toContain('Só da minha faculdade')
    expect(pagina.text()).toContain('Ver viagens de todas as faculdades')
  })

  it('sem viagem da mesma faculdade, permite remover o filtro direto nos resultados', async () => {
    buscarViagensFalso
      .mockResolvedValueOnce(resultado({ soDaMinhaFaculdade: true }))
      .mockResolvedValueOnce(resultado({ noDia: [viagem(10, '2026-10-16T20:00:00Z')] }))

    const pagina = await montar(
      '?origem=3138203&destino=3128105&data=2026-10-16&soDaMinhaFaculdade=true',
    )

    expect(pagina.text()).toContain('Nenhuma viagem da sua faculdade')
    await pagina
      .findAll('button')
      .find((b) => b.text().includes('Ver viagens de todas as faculdades'))!
      .trigger('click')
    await flushPromises()

    expect(buscarViagensFalso).toHaveBeenLastCalledWith({
      origem: 3138203,
      destino: 3128105,
      data: '2026-10-16',
    })
    expect(pagina.findAll('li')).toHaveLength(1)
  })

  it('quando usuário sem selo abre link filtrado, avisa e permite buscar sem o filtro', async () => {
    buscarViagensFalso
      .mockRejectedValueOnce(
        new ErroDaApi(403, 'FACULDADE_NAO_VERIFICADA', 'Confirme seu e-mail universitário'),
      )
      .mockResolvedValueOnce(resultado({ noDia: [viagem(11, '2026-10-16T20:00:00Z')] }))

    const pagina = await montar(
      '?origem=3138203&destino=3128105&data=2026-10-16&soDaMinhaFaculdade=true',
    )

    expect(pagina.get('[role="alert"]').text()).toContain('e-mail universitário')
    await pagina
      .findAll('button')
      .find((b) => b.text().includes('Ver viagens de todas as faculdades'))!
      .trigger('click')
    await flushPromises()

    expect(buscarViagensFalso).toHaveBeenLastCalledWith({
      origem: 3138203,
      destino: 3128105,
      data: '2026-10-16',
    })
    expect(pagina.findAll('li')).toHaveLength(1)
  })

  it('mostra política do ponto, estado sem selo, tipo de confirmação e SLA nos cartões', async () => {
    buscarViagensFalso.mockResolvedValue(
      resultado({
        noDia: [
          viagem(12, '2026-10-16T20:00:00Z', {
            pontoDeEncontroFixo: true,
            tipoConfirmacao: 'IMEDIATA',
            tempoMedioRespostaMinutos: null,
          }),
          viagem(13, '2026-10-16T21:00:00Z', {
            pontoDeEncontroFixo: false,
            tipoConfirmacao: 'IMEDIATA',
            tempoMedioRespostaMinutos: 15,
          }),
        ],
      }),
    )

    const pagina = await montar()
    const cartoes = pagina.findAll('li')

    expect(cartoes[0]?.text()).toContain('Ponto fixo')
    expect(cartoes[0]?.text()).toContain('Sem selo universitário')
    expect(cartoes[0]?.text()).toContain('Reserva imediata')
    expect(cartoes[0]?.text()).toContain('Novo motorista')

    expect(cartoes[1]?.text()).toContain('Combinável com o motorista')
    expect(cartoes[1]?.text()).toContain('Costuma responder em até 15 min')
  })
})
