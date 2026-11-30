import { flushPromises, mount } from '@vue/test-utils'
import { createPinia } from 'pinia'
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { defineComponent, onMounted } from 'vue'
import { createMemoryHistory, createRouter } from 'vue-router'

import PaginaAnunciarViagem from './PaginaAnunciarViagem.vue'

/** No lugar do autocompletar: a origem já vem Lavras e o destino, Guapé. */
const CampoCidadeFalso = defineComponent({
  props: { id: { type: String, required: true } },
  emits: ['update:modelValue'],
  setup(props, { emit }) {
    onMounted(() =>
      emit(
        'update:modelValue',
        props.id === 'origem'
          ? { id: 3138203, nome: 'Lavras', uf: 'MG' }
          : { id: 3128105, nome: 'Guapé', uf: 'MG' },
      ),
    )
    return () => null
  },
})

const fetchFalso = vi.fn<typeof fetch>()

function respostaJson(status: number, corpo: unknown): Response {
  return new Response(JSON.stringify(corpo), {
    status,
    headers: { 'Content-Type': 'application/json' },
  })
}

async function abrir(
  consumoKmPorLitro: number | null = 12.5,
  veiculoPerfil: {
    veiculoModelo?: string | null
    veiculoCor?: string | null
    veiculoPlaca?: string | null
  } = {},
) {
  fetchFalso.mockImplementation(async (entrada, opcoes) => {
    const url = String(entrada)
    if (url === '/api/usuarios/eu') {
      return respostaJson(200, { id: 7, consumoKmPorLitro, ...veiculoPerfil })
    }
    if (url === '/api/viagens' && opcoes?.method === 'POST') return respostaJson(201, { id: 5 })
    if (url === '/api/cidades/distancia?origem=3138203&destino=3128105')
      return respostaJson(200, { km: 142, estimada: true })
    return respostaJson(200, {})
  })
  const router = createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', name: 'inicio', component: { template: '<p />' } },
      { path: '/viagens/nova', name: 'anunciar-viagem', component: PaginaAnunciarViagem },
      {
        path: '/viagens/:id/publicada',
        name: 'viagem-publicada',
        component: { template: '<p />' },
      },
    ],
  })
  await router.push('/viagens/nova')
  const pagina = mount(PaginaAnunciarViagem, {
    global: { plugins: [createPinia(), router], stubs: { CampoCidade: CampoCidadeFalso } },
  })
  await flushPromises()
  await pagina.get('input[name="data"]').setValue('2099-12-01')
  await pagina.get('input[name="hora"]').setValue('17:00')
  await pagina.get('input[name="pontoDeEncontro"]').setValue('Portaria da UFLA')
  return Object.assign(pagina, { router })
}

async function calcular(pagina: Awaited<ReturnType<typeof abrir>>) {
  await pagina
    .findAll('button')
    .find((b) => b.text() === 'Calcular o valor justo')!
    .trigger('click')
  await pagina.get('input[name="distancia"]').setValue('300')
  await pagina.get('input[name="precoCombustivel"]').setValue('6,29')
  await pagina.get('input[name="pedagios"]').setValue('20')
}

function publicacoes() {
  return fetchFalso.mock.calls.filter(
    ([url, opcoes]) => url === '/api/viagens' && opcoes?.method === 'POST',
  )
}

describe('PaginaAnunciarViagem: calculadora do valor justo', () => {
  beforeEach(() => vi.stubGlobal('fetch', fetchFalso))

  afterEach(() => {
    vi.unstubAllGlobals()
    fetchFalso.mockReset()
  })

  it('usa o consumo do perfil e mostra a conta aberta do valor por passageiro', async () => {
    const pagina = await abrir()
    await calcular(pagina)

    expect(pagina.get<HTMLInputElement>('input[name="consumo"]').element.value).toBe('12,5')
    const texto = pagina.text()
    // 300 km ÷ 12,5 km/l = 24 l × R$ 6,29 = R$ 150,96, + R$ 20 = R$ 170,96 ÷ 4 pessoas
    expect(texto).toMatch(/Combustível\s*24,0 l × R\$\s6,29\s*R\$\s150,96/)
    expect(texto).toMatch(/Custo da viagem\s*R\$\s170,96/)
    expect(texto).toContain('Dividido por 4 pessoas (você e 3 passageiros)')
    expect(texto).toMatch(/R\$\s42,74 por passageiro/)
  })

  it('a conta acompanha as vagas do anúncio', async () => {
    const pagina = await abrir()
    await calcular(pagina)

    await pagina.get('button[aria-label="Uma vaga a menos"]').trigger('click')

    expect(pagina.text()).toContain('Dividido por 3 pessoas (você e 2 passageiros)')
    expect(pagina.text()).toMatch(/R\$\s56,99 por passageiro/)
  })

  it('"Usar" leva o valor sugerido para o anúncio', async () => {
    const pagina = await abrir()
    await calcular(pagina)

    await pagina
      .findAll('button')
      .find((b) => b.text().startsWith('Usar '))!
      .trigger('click')

    expect(pagina.get<HTMLInputElement>('input[name="valor"]').element.value).toBe('42,74')
  })

  it('acima do custo, o primeiro Publicar avisa e o segundo publica', async () => {
    const pagina = await abrir()
    await calcular(pagina)
    await pagina.get('input[name="valor"]').setValue('60,00')

    expect(pagina.text()).toMatch(/passa do custo calculado, de R\$\s42,74 por passageiro/)

    await pagina.get('form').trigger('submit')
    await flushPromises()
    expect(publicacoes()).toHaveLength(0)
    expect(pagina.get('[role="alert"]').text()).toContain('transporte remunerado')
    expect(pagina.get('button[type="submit"]').text()).toBe('Publicar mesmo assim')

    await pagina.get('form').trigger('submit')
    await flushPromises()
    expect(publicacoes()).toHaveLength(1)
    expect(pagina.router.currentRoute.value.fullPath).toBe('/viagens/5/publicada')
  })

  it('dentro do custo, publica direto e sem aviso', async () => {
    const pagina = await abrir()
    await calcular(pagina)
    await pagina.get('input[name="valor"]').setValue('40,00')

    expect(pagina.text()).not.toContain('passa do custo calculado')
    await pagina.get('form').trigger('submit')
    await flushPromises()
    expect(publicacoes()).toHaveLength(1)
    const corpo = JSON.parse(String(publicacoes()[0]![1]!.body))
    expect(corpo.pontoDeEncontro).toBe('Portaria da UFLA')
  })

  it('sem consumo no perfil, a conta espera a pessoa digitar', async () => {
    const pagina = await abrir(null)
    await calcular(pagina)

    expect(pagina.get<HTMLInputElement>('input[name="consumo"]').element.value).toBe('')
    expect(pagina.text()).toContain(
      'Preencha distância, consumo e preço do litro para ver a conta.',
    )
  })
})

describe('PaginaAnunciarViagem: erros dos campos', () => {
  beforeEach(() => vi.stubGlobal('fetch', fetchFalso))

  afterEach(() => {
    vi.unstubAllGlobals()
    fetchFalso.mockReset()
  })

  it('o erro de um campo some quando a pessoa o preenche', async () => {
    const pagina = await abrir()
    await pagina.get('input[name="hora"]').setValue('')
    await pagina.get('input[name="pontoDeEncontro"]').setValue('')
    await pagina.get('form').trigger('submit')
    await flushPromises()

    expect(pagina.text()).toContain('Informe a hora')
    expect(pagina.text()).toContain('Informe o ponto de encontro')

    await pagina.get('input[name="hora"]').setValue('07:00')
    await pagina.get('input[name="pontoDeEncontro"]').setValue('Praça Doutor Francisco Sales')

    expect(pagina.text()).not.toContain('Informe a hora')
    expect(pagina.text()).not.toContain('Informe o ponto de encontro')
    expect(publicacoes()).toHaveLength(0)
  })
})

describe('PaginaAnunciarViagem: distância e pedágios', () => {
  beforeEach(() => vi.stubGlobal('fetch', fetchFalso))

  afterEach(() => {
    vi.unstubAllGlobals()
    fetchFalso.mockReset()
  })

  it('a distância já vem estimada pela origem e pelo destino', async () => {
    const pagina = await abrir()

    const distancia = pagina.get<HTMLInputElement>('input[name="distancia"]')
    expect(distancia.element.value).toBe('142')
    expect(pagina.text()).toContain('Estimada entre Lavras (MG) e Guapé (MG)')
  })

  it('a distância digitada pelo motorista vale sobre a estimativa', async () => {
    const pagina = await abrir()

    await pagina.get('input[name="distancia"]').setValue('155')

    expect(pagina.text()).not.toContain('Estimada entre')
  })

  it('leva à rota no Google Maps para ver os pedágios', async () => {
    const pagina = await abrir()

    const link = pagina.findAll('a').find((a) => a.text().startsWith('Ver rota e pedágios'))
    const endereco = new URL(link!.attributes('href')!)
    expect(endereco.origin + endereco.pathname).toBe('https://www.google.com/maps/dir/')
    expect(endereco.searchParams.get('origin')).toBe('Lavras, MG')
    expect(endereco.searchParams.get('destination')).toBe('Guapé, MG')
    expect(link!.attributes('rel')).toContain('noopener')
  })
})

describe('PaginaAnunciarViagem: ponto de encontro e veículo padrão', () => {
  beforeEach(() => vi.stubGlobal('fetch', fetchFalso))

  afterEach(() => {
    vi.unstubAllGlobals()
    fetchFalso.mockReset()
  })

  it('pré-preenche o veículo salvo no perfil e permite trocar a regra do ponto de encontro', async () => {
    const pagina = await abrir(12.5, {
      veiculoModelo: 'Fiat Argo 1.0',
      veiculoCor: 'Prata',
      veiculoPlaca: 'ABC1D23',
    })

    expect(pagina.get<HTMLInputElement>('input[name="veiculoModelo"]').element.value).toBe(
      'Fiat Argo 1.0',
    )
    expect(pagina.get<HTMLInputElement>('input[name="veiculoCor"]').element.value).toBe('Prata')
    expect(pagina.get<HTMLInputElement>('input[name="veiculoPlaca"]').element.value).toBe('ABC1D23')
    expect(pagina.find('input[name="salvarVeiculoNoPerfil"]').exists()).toBe(false)

    await pagina.get('input[name="valor"]').setValue('25,00')
    const radioCombinavel = pagina
      .findAll<HTMLInputElement>('input[name="pontoDeEncontroFixo"]')
      .find((r) => r.element.value === 'false')!
    await radioCombinavel.setValue(true)
    await pagina.get('form').trigger('submit')
    await flushPromises()

    const corpo = JSON.parse(String(publicacoes()[0]![1]!.body))
    expect(corpo.pontoDeEncontroFixo).toBe(false)
    expect(corpo.veiculoModelo).toBe('Fiat Argo 1.0')
    expect(corpo.veiculoPlaca).toBe('ABC1D23')
    expect(corpo.salvarVeiculoNoPerfil).toBe(false)
  })

  it('sem veículo no perfil, oferece salvar como padrão e envia a placa normalizada', async () => {
    const pagina = await abrir(12.5)
    expect(pagina.find('input[name="salvarVeiculoNoPerfil"]').exists()).toBe(false)

    await pagina.get('input[name="veiculoModelo"]').setValue('Hyundai HB20')
    await pagina.get('input[name="veiculoCor"]').setValue('Branco')
    await pagina.get('input[name="veiculoPlaca"]').setValue('abc-1d23')
    await pagina.get('input[name="valor"]').setValue('25,00')

    expect(pagina.find('input[name="salvarVeiculoNoPerfil"]').exists()).toBe(true)
    await pagina.get('form').trigger('submit')
    await flushPromises()

    const corpo = JSON.parse(String(publicacoes()[0]![1]!.body))
    expect(corpo.veiculoModelo).toBe('Hyundai HB20')
    expect(corpo.veiculoCor).toBe('Branco')
    expect(corpo.veiculoPlaca).toBe('ABC1D23')
    expect(corpo.salvarVeiculoNoPerfil).toBe(true)
  })
})
