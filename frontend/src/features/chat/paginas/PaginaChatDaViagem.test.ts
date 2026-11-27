import { flushPromises, mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { createMemoryHistory, createRouter } from 'vue-router'

import { useSessao } from '@/features/autenticacao/composables/useSessao'

import PaginaChatDaViagem from './PaginaChatDaViagem.vue'

const VIAGEM = {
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
}

const fetchFalso = vi.fn<typeof fetch>()

function respostaJson(status: number, corpo: unknown): Response {
  return new Response(JSON.stringify(corpo), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}

async function abrir(usuarioId = 9) {
  const pinia = createPinia()
  setActivePinia(pinia)
  useSessao().usuario = { id: usuarioId, nome: 'Bruno Lima', email: 'bruno@email.com' } as never
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/viagens/:id', name: 'viagem', component: { template: '<p />' } },
      {
        path: '/viagens/:id/chat',
        name: 'chat-viagem',
        component: PaginaChatDaViagem,
        props: true,
      },
    ],
  })
  await router.push('/viagens/42/chat')
  const pagina = mount(PaginaChatDaViagem, {
    props: { id: '42' },
    global: { plugins: [pinia, router] },
  })
  await flushPromises()
  return pagina
}

describe('PaginaChatDaViagem', () => {
  beforeEach(() => {
    vi.useFakeTimers()
    vi.stubGlobal('fetch', fetchFalso)
  })

  afterEach(() => {
    vi.useRealTimers()
    vi.unstubAllGlobals()
    fetchFalso.mockReset()
  })

  it('carrega as mensagens da viagem e permite enviar uma nova mensagem', async () => {
    fetchFalso.mockImplementation(async (entrada, opcoes) => {
      const url = String(entrada)
      if (url === '/api/viagens/42') return respostaJson(200, VIAGEM)
      if (url === '/api/viagens/42/mensagens' && opcoes?.method === 'POST') {
        return respostaJson(201, {
          id: 2,
          autorId: 9,
          autorNome: 'Bruno Lima',
          autorFotoUrl: null,
          papelAutor: 'PASSAGEIRO',
          conteudo: 'Chego às 16h55!',
          criadoEm: '2026-10-16T19:30:00Z',
        })
      }
      return respostaJson(200, {
        viagemId: 42,
        podeEnviar: true,
        mensagens: [
          {
            id: 1,
            autorId: 7,
            autorNome: 'Ana Souza',
            autorFotoUrl: null,
            papelAutor: 'MOTORISTA',
            conteudo: 'Nos encontramos na portaria principal.',
            criadoEm: '2026-10-16T19:00:00Z',
          },
        ],
      })
    })

    const pagina = await abrir(9)

    expect(pagina.text()).toContain('Ana Souza')
    expect(pagina.text()).toContain('Motorista')
    expect(pagina.text()).toContain('Nos encontramos na portaria principal.')

    await pagina.get('input[name="conteudo"]').setValue('Chego às 16h55!')
    await pagina.get('form').trigger('submit')
    await flushPromises()

    expect(pagina.text()).toContain('Você')
    expect(pagina.text()).toContain('Chego às 16h55!')
    expect(pagina.get<HTMLInputElement>('input[name="conteudo"]').element.value).toBe('')
  })

  it('mostra aviso de acesso negado quando a pessoa não participa da viagem', async () => {
    fetchFalso.mockImplementation(async (entrada) => {
      if (String(entrada) === '/api/viagens/42') return respostaJson(200, VIAGEM)
      return respostaJson(404, { codigo: 'NAO_ENCONTRADO', mensagem: 'Conversa não encontrada' })
    })

    const pagina = await abrir(99)

    expect(pagina.text()).toContain('Chat indisponível')
    expect(pagina.find('form').exists()).toBe(false)
  })

  it('quando a viagem foi cancelada, bloqueia o envio de novas mensagens', async () => {
    fetchFalso.mockImplementation(async (entrada) => {
      if (String(entrada) === '/api/viagens/42') return respostaJson(200, VIAGEM)
      return respostaJson(200, { viagemId: 42, podeEnviar: false, mensagens: [] })
    })

    const pagina = await abrir(7)

    expect(pagina.text()).toContain('Esta viagem foi cancelada e não aceita novas mensagens.')
    expect(pagina.find('form').exists()).toBe(false)
  })
})
