import { flushPromises, mount } from '@vue/test-utils'
import { createPinia } from 'pinia'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import type { Viagem } from '../api'
import PaginaDetalhesDaViagem from './PaginaDetalhesDaViagem.vue'

const VIAGEM: Viagem = {
  id: 42,
  origem: { id: 3138203, nome: 'Lavras', uf: 'MG' },
  destino: { id: 3128105, nome: 'Guapé', uf: 'MG' },
  partidaEm: '2099-10-16T20:00:00Z',
  vagasTotal: 3,
  vagasLivres: 2,
  temDivisaoDeCustos: true,
  precoCentavos: 2500,
  pontoDeEncontro: 'Portaria da UFLA',
  status: 'PUBLICADA',
  motorista: {
    id: 7,
    nome: 'Ana Souza',
    fotoUrl: null,
    curso: 'Engenharia Agrícola',
    cidadeNatal: { id: 3128105, nome: 'Guapé', uf: 'MG' },
    verificacaoUniversitaria: null,
  },
}

function respostaJson(status: number, corpo: unknown): Response {
  return new Response(JSON.stringify(corpo), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}

const fetchFalso = vi.fn<typeof fetch>()

/** A API responde a viagem e, para /usuarios/eu, quem está logado (ou 401). */
function responder(
  viagem: Viagem | null,
  usuarioLogado: { id: number } | null = null,
  passageiros: unknown[] = [],
) {
  fetchFalso.mockImplementation(async (entrada) => {
    const url = String(entrada)
    if (url === '/api/usuarios/eu') {
      return usuarioLogado
        ? respostaJson(200, { ...usuarioLogado, nome: 'Bruno', email: 'bruno@email.com' })
        : respostaJson(401, { codigo: 'NAO_AUTENTICADO' })
    }
    if (url === '/api/viagens/42/passageiros') return respostaJson(200, passageiros)
    return viagem
      ? respostaJson(200, viagem)
      : respostaJson(404, { codigo: 'NAO_ENCONTRADO', mensagem: 'Viagem não encontrada' })
  })
}

async function abrir() {
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', name: 'inicio', component: { template: '<p />' } },
      { path: '/entrar', name: 'entrar', component: { template: '<p />' } },
      { path: '/perfil', name: 'perfil', component: { template: '<p />' } },
      { path: '/reservas/:id', name: 'reserva', component: { template: '<p />' } },
      {
        path: '/viagens/:id(\\d+)',
        name: 'viagem',
        component: PaginaDetalhesDaViagem,
        props: true,
      },
    ],
  })
  await router.push('/viagens/42')
  const pagina = mount(PaginaDetalhesDaViagem, {
    props: { id: '42' },
    global: { plugins: [createPinia(), router] },
  })
  await flushPromises()
  return Object.assign(pagina, { router })
}

/** Como `responder`, mas o POST da reserva devolve `respostaDaReserva`. */
function responderComReserva(
  respostaDaReserva: () => Response,
  viagens: Viagem[] = [VIAGEM],
  minhaReserva: { id: number; vagas: number } | null = null,
) {
  let carregamentos = 0
  fetchFalso.mockImplementation(async (entrada, opcoes) => {
    const url = String(entrada)
    if (url === '/api/usuarios/eu') {
      return respostaJson(200, { id: 9, nome: 'Bruno', email: 'bruno@email.com' })
    }
    if (url === '/api/viagens/42/reservas' && opcoes?.method === 'POST') return respostaDaReserva()
    if (url === '/api/viagens/42/reservas/minha') {
      return minhaReserva ? respostaJson(200, minhaReserva) : new Response(null, { status: 204 })
    }
    if (url === '/api/viagens/42') {
      return respostaJson(200, viagens[Math.min(carregamentos++, viagens.length - 1)])
    }
    return respostaJson(200, {})
  })
}

function pedidosDeReserva() {
  return fetchFalso.mock.calls.filter(([url]) => String(url) === '/api/viagens/42/reservas')
}

describe('PaginaDetalhesDaViagem', () => {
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

  it('mostra rota, motorista, vagas livres e valor, sem WhatsApp nem Pix', async () => {
    responder(VIAGEM)
    const texto = (await abrir()).text()

    expect(texto).toContain('Lavras')
    expect(texto).toContain('Guapé')
    expect(texto).toContain('Ana Souza')
    expect(texto).toContain('Engenharia Agrícola')
    expect(texto).toContain('De: Guapé (MG)')
    expect(texto).toContain('2 de 3')
    expect(texto).toContain('R$ 25,00')
    expect(texto).toContain('WhatsApp e Pix do motorista aparecem depois da reserva.')
    expect(texto).toContain('Ponto de encontro')
    expect(texto).toContain('Portaria da UFLA')
  })

  it('omite curso e cidade natal que o motorista não preencheu', async () => {
    responder({ ...VIAGEM, motorista: { ...VIAGEM.motorista, curso: null, cidadeNatal: null } })
    const texto = (await abrir()).text()

    expect(texto).toContain('Ana Souza')
    expect(texto).not.toContain('De:')
    expect(texto).not.toContain('null')
  })

  it('viagem antiga, sem ponto de encontro, manda combinar pelo WhatsApp', async () => {
    responder({ ...VIAGEM, pontoDeEncontro: null })
    const texto = (await abrir()).text()

    expect(texto).toContain('Ainda não informado. Combine com o motorista pelo WhatsApp.')
    expect(texto).not.toContain('null')
  })

  it('mostra "Carona gratuita" quando não há divisão de custos', async () => {
    responder({ ...VIAGEM, temDivisaoDeCustos: false, precoCentavos: 0 })

    expect((await abrir()).text()).toContain('Carona gratuita')
  })

  it('sem login, "Reservar vaga" leva ao login e volta para a viagem', async () => {
    responder(VIAGEM)
    const pagina = await abrir()

    const reservar = pagina.findAll('a').find((link) => link.text() === 'Reservar vaga')
    expect(reservar?.attributes('href')).toBe('/entrar?voltarPara=/viagens/42')
  })

  it('com login, reserva 1 vaga e leva à reserva confirmada', async () => {
    responderComReserva(() => respostaJson(201, { id: 77 }))
    const pagina = await abrir()

    await pagina.get('form').trigger('submit')
    await flushPromises()

    const [, opcoes] = pedidosDeReserva()[0]!
    expect(JSON.parse(String(opcoes?.body))).toEqual({ vagas: 1 })
    expect(pagina.router.currentRoute.value.fullPath).toBe('/reservas/77')
  })

  it('fora da sessão de teste, não mostra taxa nenhuma', async () => {
    responderComReserva(() => respostaJson(201, { id: 77 }))
    const pagina = await abrir()

    expect(pagina.text()).not.toContain('Taxa de reserva')
  })

  it('na sessão de teste, mostra a taxa por vaga, mas reserva sem cobrar nada', async () => {
    sessionStorage.setItem('sessao-de-teste-da-taxa', '1')
    responderComReserva(() => respostaJson(201, { id: 77 }))
    const pagina = await abrir()

    expect(pagina.text()).toContain('Taxa de reserva')
    // 10% de R$ 25,00 por vaga
    expect(pagina.text()).toMatch(/Taxa de reserva\s*R\$\s2,50/)
    await pagina.get('button[aria-label="Uma vaga a mais"]').trigger('click')
    expect(pagina.text()).toMatch(/Taxa de reserva\s*R\$\s5,00/)

    await pagina.get('form').trigger('submit')
    await flushPromises()
    const [, opcoes] = pedidosDeReserva()[0]!
    expect(JSON.parse(String(opcoes?.body))).toEqual({ vagas: 2 })
    sessionStorage.clear()
  })

  it('escolhe quantas vagas até o limite das livres e mostra o total', async () => {
    responderComReserva(() => respostaJson(201, { id: 77 }))
    const pagina = await abrir()

    const mais = pagina.get('button[aria-label="Uma vaga a mais"]')
    await mais.trigger('click')
    await mais.trigger('click')

    // 2 vagas livres: não passa de 2
    expect(pagina.get('output').text()).toBe('2')
    expect(mais.attributes('disabled')).toBeDefined()
    expect(pagina.text()).toMatch(/R\$\s50,00/)
    expect(pagina.get('button[type="submit"]').text()).toBe('Reservar 2 vagas')

    await pagina.get('form').trigger('submit')
    await flushPromises()
    expect(JSON.parse(String(pedidosDeReserva()[0]![1]?.body))).toEqual({ vagas: 2 })
  })

  it('com 1 vaga livre não mostra a escolha de quantidade', async () => {
    responderComReserva(() => respostaJson(201, { id: 77 }), [{ ...VIAGEM, vagasLivres: 1 }])
    const pagina = await abrir()

    expect(pagina.text()).not.toContain('Quantas vagas?')
    expect(pagina.get('button[type="submit"]').text()).toBe('Reservar vaga')
  })

  it('quando outra pessoa leva a vaga antes, avisa e recarrega a viagem', async () => {
    responderComReserva(
      () =>
        respostaJson(409, {
          codigo: 'SEM_VAGAS',
          mensagem: 'Não há vagas suficientes: a viagem lotou',
        }),
      [VIAGEM, { ...VIAGEM, vagasLivres: 0 }],
    )
    const pagina = await abrir()

    await pagina.get('form').trigger('submit')
    await flushPromises()

    expect(pagina.text()).toContain('Esta viagem está lotada')
    expect(pagina.text()).toContain('0 de 3')
    expect(pagina.router.currentRoute.value.fullPath).toBe('/viagens/42')
  })

  it('sem WhatsApp no perfil, leva a cadastrar antes de reservar', async () => {
    responderComReserva(() =>
      respostaJson(422, { codigo: 'WHATSAPP_OBRIGATORIO', mensagem: 'Cadastre seu WhatsApp' }),
    )
    const pagina = await abrir()

    await pagina.get('form').trigger('submit')
    await flushPromises()

    const link = pagina.findAll('a').find((a) => a.text() === 'Cadastrar WhatsApp no perfil')
    expect(link?.attributes('href')).toBe('/perfil')
  })

  it('quem já reservou vê a reserva em vez do botão de reservar', async () => {
    responderComReserva(() => respostaJson(201, { id: 77 }), [VIAGEM], { id: 77, vagas: 2 })
    const pagina = await abrir()

    expect(pagina.text()).toContain('Você reservou 2 vagas nesta viagem.')
    const link = pagina.findAll('a').find((a) => a.text() === 'Ver minha reserva')
    expect(link?.attributes('href')).toBe('/reservas/77')
    expect(pagina.text()).not.toContain('Quantas vagas?')
  })

  it('motorista vê que a viagem é dele e não pode reservar', async () => {
    responder(VIAGEM, { id: 7 })
    const pagina = await abrir()

    expect(pagina.text()).toContain('Esta viagem é sua')
    expect(pagina.text()).not.toContain('Quantas vagas?')
    expect(pagina.text()).toContain('Ninguém reservou ainda')
  })

  it('motorista vê os passageiros confirmados com o WhatsApp de cada um', async () => {
    responder({ ...VIAGEM, vagasLivres: 0 }, { id: 7 }, [
      {
        reservaId: 77,
        vagas: 2,
        passageiro: { id: 9, nome: 'Bruno Lima', fotoUrl: null, whatsapp: '35988887777' },
      },
      {
        reservaId: 78,
        vagas: 1,
        passageiro: { id: 10, nome: 'Carla Dias', fotoUrl: null, whatsapp: null },
      },
    ])
    const pagina = await abrir()

    // Lotada, mas o motorista continua vendo quem vai
    expect(pagina.text()).toContain('Passageiros confirmados')
    expect(pagina.text()).toContain('Bruno Lima')
    expect(pagina.text()).toContain('2 vagas')
    expect(pagina.text()).toContain('Carla Dias')
    expect(pagina.text()).toContain('Este passageiro tirou o WhatsApp do perfil.')
    const links = pagina.findAll('a[href^="https://wa.me/55"]')
    expect(links).toHaveLength(1)
    expect(new URL(links[0]!.attributes('href')!).pathname).toBe('/5535988887777')
  })

  it('motorista cancela a viagem depois de confirmar, e a tela mostra que cancelou', async () => {
    fetchFalso.mockImplementation(async (entrada, opcoes) => {
      const url = String(entrada)
      if (url === '/api/usuarios/eu')
        return respostaJson(200, { id: 7, nome: 'Ana', email: 'a@e.com' })
      if (url === '/api/viagens/42/passageiros') return respostaJson(200, [])
      if (url === '/api/viagens/42/cancelamento' && opcoes?.method === 'POST') {
        return respostaJson(200, { ...VIAGEM, status: 'CANCELADA' })
      }
      return respostaJson(200, VIAGEM)
    })
    const pagina = await abrir()

    await pagina
      .findAll('button')
      .find((b) => b.text() === 'Cancelar viagem')!
      .trigger('click')
    const dialogo = pagina
      .findAll('dialog')
      .find((d) => d.text().includes('Cancelar esta viagem?'))!
    expect(dialogo.attributes('open')).toBeDefined()
    expect(dialogo.text()).toContain('todas as reservas dela são canceladas')
    await dialogo.get('form').trigger('submit')
    await flushPromises()

    expect(pagina.text()).toContain('Você cancelou esta viagem.')
    expect(pagina.findAll('button').some((b) => b.text() === 'Cancelar viagem')).toBe(false)
    expect(pagina.text()).toContain('Nenhum passageiro confirmado.')
  })

  it('motorista remove um passageiro depois de confirmar', async () => {
    const bruno = {
      reservaId: 77,
      vagas: 2,
      passageiro: { id: 9, nome: 'Bruno Lima', fotoUrl: null, whatsapp: '35988887777' },
    }
    fetchFalso.mockImplementation(async (entrada, opcoes) => {
      const url = String(entrada)
      if (url === '/api/usuarios/eu')
        return respostaJson(200, { id: 7, nome: 'Ana', email: 'a@e.com' })
      if (url === '/api/viagens/42/passageiros') return respostaJson(200, [bruno])
      if (url === '/api/viagens/42/reservas/77' && opcoes?.method === 'DELETE') {
        return new Response(null, { status: 204 })
      }
      return respostaJson(200, VIAGEM)
    })
    const pagina = await abrir()

    await pagina
      .findAll('button')
      .find((b) => b.text() === 'Remover da viagem')!
      .trigger('click')
    const dialogo = pagina.findAll('dialog').find((d) => d.text().includes('Remover Bruno Lima'))!
    await dialogo.get('form').trigger('submit')
    await flushPromises()

    expect(fetchFalso).toHaveBeenCalledWith(
      '/api/viagens/42/reservas/77',
      expect.objectContaining({ method: 'DELETE' }),
    )
    const lista = pagina.get('section[aria-labelledby="titulo-passageiros"]')
    expect(lista.findAll('li')).toHaveLength(0)
    expect(pagina.text()).not.toContain('Bruno Lima')
  })

  it('passageiro não vê a lista de passageiros', async () => {
    responder(VIAGEM, { id: 9 })
    const pagina = await abrir()

    expect(pagina.text()).not.toContain('Passageiros confirmados')
    expect(fetchFalso.mock.calls.some(([url]) => String(url).endsWith('/passageiros'))).toBe(false)
  })

  it('viagem lotada avisa e não oferece reserva', async () => {
    responder({ ...VIAGEM, vagasLivres: 0 })
    const pagina = await abrir()

    expect(pagina.text()).toContain('Esta viagem está lotada')
    expect(pagina.text()).toContain('0 de 3')
    expect(pagina.text()).not.toContain('Reservar vaga')
    expect(pagina.find('button').exists()).toBe(false)
  })

  it('compartilha no WhatsApp com a mensagem e o link desta viagem', async () => {
    responder(VIAGEM)
    const pagina = await abrir()

    const compartilhar = pagina.get('a[href^="https://wa.me/?text="]')
    expect(compartilhar.text()).toContain('Compartilhar no WhatsApp')
    const mensagem = new URL(compartilhar.attributes('href')!).searchParams.get('text')
    expect(mensagem).toContain('Vou de Lavras para Guapé')
    expect(mensagem).toContain(`${window.location.origin}/viagens/42`)
  })

  it('viagem inexistente mostra uma mensagem amigável', async () => {
    responder(null)
    const pagina = await abrir()

    expect(pagina.text()).toContain('Viagem não encontrada')
    expect(pagina.text()).toContain('Ir para o início')
  })

  it('exibe política de ponto, selo não verificado, confirmação, SLA e resumo pré-reserva', async () => {
    const viagemComDetalhes: Viagem = {
      ...VIAGEM,
      pontoDeEncontroFixo: false,
      tipoConfirmacao: 'IMEDIATA',
      veiculoModelo: 'Fiat Argo',
      veiculoCor: 'Prata',
      veiculoPlaca: 'ABC1D23',
      motorista: { ...VIAGEM.motorista, tempoMedioRespostaMinutos: 15 },
    }
    responderComReserva(() => respostaJson(201, { id: 77 }), [viagemComDetalhes])
    const pagina = await abrir()
    const texto = pagina.text()

    expect(texto).toContain('Combinável com o motorista')
    expect(texto).toContain('Sem selo universitário')
    expect(texto).toContain('Reserva imediata')
    expect(texto).toContain('Costuma responder em até 15 min')
    expect(texto).toContain('Fiat Argo · Prata')
    // Placa não aparece antes da reserva confirmada para o passageiro
    expect(texto).not.toContain('ABC1D23')
    const resumo = pagina.get('[aria-label="Resumo antes de confirmar"]').text()
    expect(resumo).toContain('Portaria da UFLA')
    expect(resumo).toContain('Combinável com o motorista')
    expect(resumo).toContain('Reserva imediata')
  })
})
