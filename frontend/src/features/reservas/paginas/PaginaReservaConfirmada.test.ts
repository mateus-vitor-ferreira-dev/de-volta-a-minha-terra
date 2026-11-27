import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import { useSessao } from '@/features/autenticacao/composables/useSessao'

import type { Reserva } from '../api'
import PaginaReservaConfirmada from './PaginaReservaConfirmada.vue'

const RESERVA: Reserva = {
  id: 77,
  vagas: 2,
  status: 'CONFIRMADA',
  valorTotalCentavos: 5000,
  criadoEm: '2026-10-01T12:00:00Z',
  passageiro: {
    id: 9,
    nome: 'Bruno Lima',
    fotoUrl: null,
    whatsapp: '35988887777',
    verificacaoUniversitaria: null,
  },
  contatoDoMotorista: { whatsapp: '35999990000', chavePix: 'ana-pix-ficticia' },
  viagem: {
    id: 42,
    origem: { id: 3138203, nome: 'Lavras', uf: 'MG' },
    destino: { id: 3128105, nome: 'Guapé', uf: 'MG' },
    partidaEm: '2099-10-16T20:00:00Z',
    vagasTotal: 3,
    vagasLivres: 1,
    temDivisaoDeCustos: true,
    precoCentavos: 2500,
    pontoDeEncontro: 'Portaria da UFLA',
    status: 'PUBLICADA',
    motorista: {
      id: 7,
      nome: 'Ana Souza',
      fotoUrl: null,
      curso: null,
      cidadeNatal: null,
      verificacaoUniversitaria: null,
    },
  },
}

const fetchFalso = vi.fn<typeof fetch>()

function responder(status: number, corpo: unknown) {
  fetchFalso.mockResolvedValue(
    new Response(JSON.stringify(corpo), {
      status,
      headers: { 'Content-Type': 'application/json' },
    }),
  )
}

/** Abre a tela com `usuarioId` logado: 9 é o passageiro, 7 o motorista. */
async function abrir(usuarioId = 9) {
  const pinia = createPinia()
  setActivePinia(pinia)
  useSessao().usuario = { id: usuarioId, nome: 'Quem', email: 'quem@email.com' } as never
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', name: 'inicio', component: { template: '<p />' } },
      { path: '/reservas', name: 'minhas-reservas', component: { template: '<p />' } },
      { path: '/reservas/:id', name: 'reserva', component: PaginaReservaConfirmada, props: true },
    ],
  })
  await router.push('/reservas/77')
  const pagina = mount(PaginaReservaConfirmada, {
    props: { id: '77' },
    global: { plugins: [pinia, router] },
  })
  await flushPromises()
  return pagina
}

function linkDoWhatsApp(pagina: Awaited<ReturnType<typeof abrir>>) {
  return pagina.find('a[href^="https://wa.me/"]')
}

describe('PaginaReservaConfirmada', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', fetchFalso)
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

  it('confirma a vaga com a rota, o motorista e o valor total', async () => {
    responder(200, RESERVA)
    const texto = (await abrir()).text()

    expect(fetchFalso).toHaveBeenCalledWith('/api/reservas/77', expect.anything())
    expect(texto).toContain('Sua vaga está garantida')
    expect(texto).toContain('2 vagas reservadas com Ana Souza')
    expect(texto).toContain('Lavras')
    expect(texto).toContain('Valor a pagar ao motorista')
    expect(texto).toMatch(/R\$\s50,00/)
  })

  it('mostra a chave Pix e copia com um toque', async () => {
    const escrever = vi.fn<(texto: string) => Promise<void>>().mockResolvedValue(undefined)
    vi.stubGlobal('navigator', { clipboard: { writeText: escrever } })
    responder(200, RESERVA)
    const pagina = await abrir()

    expect(pagina.text()).toContain('ana-pix-ficticia')
    const copiar = pagina.findAll('button').find((botao) => botao.text() === 'Copiar')!
    await copiar.trigger('click')
    await flushPromises()

    expect(escrever).toHaveBeenCalledWith('ana-pix-ficticia')
    expect(copiar.text()).toBe('Copiada')
  })

  it('chama o motorista no WhatsApp com o 55 e a mensagem da reserva', async () => {
    responder(200, RESERVA)
    const link = linkDoWhatsApp(await abrir())

    expect(link.text()).toContain('Chamar no WhatsApp')
    const url = new URL(link.attributes('href')!)
    expect(url.pathname).toBe('/5535999990000')
    expect(url.searchParams.get('text')).toContain('Oi, Ana! Reservei 2 vagas na sua viagem')
  })

  it('carona gratuita mostra "Carona gratuita" e esconde a chave Pix', async () => {
    responder(200, {
      ...RESERVA,
      vagas: 1,
      valorTotalCentavos: 0,
      contatoDoMotorista: { whatsapp: '35999990000', chavePix: null },
    })
    const pagina = await abrir()

    expect(pagina.text()).toContain('1 vaga reservada')
    expect(pagina.text()).toContain('Carona gratuita')
    expect(pagina.text()).not.toContain('Chave Pix')
    expect(linkDoWhatsApp(pagina).exists()).toBe(true)
  })

  it('o motorista vê a reserva com o WhatsApp do passageiro, sem o próprio Pix', async () => {
    responder(200, RESERVA)
    const pagina = await abrir(7)

    expect(pagina.text()).toContain('Reserva de Bruno Lima')
    expect(pagina.text()).toContain('Valor a receber')
    expect(pagina.text()).not.toContain('ana-pix-ficticia')
    const url = new URL(linkDoWhatsApp(pagina).attributes('href')!)
    expect(url.pathname).toBe('/5535988887777')
    expect(url.searchParams.get('text')).toContain('Oi, Bruno! Vi sua reserva')
  })

  it('reserva que não está mais confirmada não mostra contatos', async () => {
    responder(200, {
      ...RESERVA,
      status: 'CANCELADA',
      contatoDoMotorista: null,
      passageiro: { ...RESERVA.passageiro, whatsapp: null },
    })
    const pagina = await abrir()

    expect(pagina.text()).toContain('Você cancelou esta reserva')
    expect(pagina.text()).not.toContain('Chave Pix')
    expect(pagina.text()).not.toContain('Valor a pagar')
    expect(linkDoWhatsApp(pagina).exists()).toBe(false)
    expect(pagina.text()).not.toContain('Cancelar reserva')
    expect(pagina.find('a[href="/reservas"]').text()).toBe('Ver minhas reservas')
  })

  it('o passageiro cancela a reserva depois de confirmar', async () => {
    fetchFalso.mockImplementation(async (url, opcoes) => {
      const corpo =
        String(url) === '/api/reservas/77/cancelamento' && opcoes?.method === 'POST'
          ? { ...RESERVA, status: 'CANCELADA', contatoDoMotorista: null }
          : RESERVA
      return new Response(JSON.stringify(corpo), {
        status: 200,
        headers: { 'Content-Type': 'application/json' },
      })
    })
    const pagina = await abrir()

    await pagina
      .findAll('button')
      .find((b) => b.text() === 'Cancelar reserva')!
      .trigger('click')
    const dialogo = pagina.get('dialog')
    expect(dialogo.attributes('open')).toBeDefined()
    expect(dialogo.text()).toContain('Cancelar esta reserva?')
    expect(dialogo.text()).toContain('As vagas voltam para a viagem')
    // Nada muda até a pessoa confirmar
    expect(fetchFalso).not.toHaveBeenCalledWith('/api/reservas/77/cancelamento', expect.anything())

    await dialogo.get('form').trigger('submit')
    await flushPromises()

    expect(fetchFalso).toHaveBeenCalledWith(
      '/api/reservas/77/cancelamento',
      expect.objectContaining({ method: 'POST' }),
    )
    expect(pagina.text()).toContain('Você cancelou esta reserva')
    expect(linkDoWhatsApp(pagina).exists()).toBe(false)
  })

  it('o motorista não vê o botão de cancelar a reserva do passageiro', async () => {
    responder(200, RESERVA)

    expect((await abrir(7)).text()).not.toContain('Cancelar reserva')
  })

  it('reserva de outra pessoa ou inexistente mostra que não foi encontrada', async () => {
    responder(404, { codigo: 'NAO_ENCONTRADO', mensagem: 'Reserva não encontrada' })

    expect((await abrir()).text()).toContain('Não encontramos esta reserva.')
  })

  it('exibe link para o chat da viagem apenas enquanto a reserva está confirmada', async () => {
    responder(200, RESERVA)
    const paginaConfirmada = await abrir()
    const linkChat = paginaConfirmada.findAll('a').find((a) => a.text() === 'Abrir chat da viagem')
    expect(linkChat?.attributes('href')).toBe('/viagens/42/chat')

    responder(200, { ...RESERVA, status: 'CANCELADA', contatoDoMotorista: null })
    const paginaCancelada = await abrir()
    expect(paginaCancelada.text()).not.toContain('Abrir chat da viagem')
  })
})
