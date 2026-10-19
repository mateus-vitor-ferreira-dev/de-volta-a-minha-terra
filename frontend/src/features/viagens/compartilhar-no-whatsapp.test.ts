import { describe, expect, it } from 'vitest'

import { montarLinkDoWhatsApp, montarMensagemDaViagem } from './compartilhar-no-whatsapp'

const LINK = 'https://devolta.app/viagens/42'

const VIAGEM = {
  origem: { id: 3138203, nome: 'Lavras', uf: 'MG' },
  destino: { id: 3128105, nome: 'Guapé', uf: 'MG' },
  // 17h em Brasília
  partidaEm: '2026-10-16T20:00:00Z',
  vagasLivres: 3,
  precoCentavos: 2500,
  pontoDeEncontro: 'Portaria da UFLA' as string | null,
}

describe('montarMensagemDaViagem', () => {
  it('traz rota, dia, hora, ponto de encontro, vagas livres, valor por pessoa e o link', () => {
    expect(montarMensagemDaViagem(VIAGEM, LINK)).toBe(
      'Vou de Lavras para Guapé na sexta, 16/10, às 17:00.\n' +
        'Saída: Portaria da UFLA.\n' +
        '3 vagas livres, R$\u00a025,00 por pessoa.\n' +
        `Reserve pelo link: ${LINK}`,
    )
  })

  it('sem ponto de encontro (viagem antiga), a linha da saída some', () => {
    const mensagem = montarMensagemDaViagem({ ...VIAGEM, pontoDeEncontro: null }, LINK)

    expect(mensagem).not.toContain('Saída')
    expect(mensagem).not.toContain('null')
  })

  it('não repete o ponto final que o motorista já digitou', () => {
    const mensagem = montarMensagemDaViagem({ ...VIAGEM, pontoDeEncontro: 'Posto Ipiranga.' }, LINK)

    expect(mensagem).toContain('Saída: Posto Ipiranga.\n')
  })

  it('avisa que a carona é gratuita e usa o singular', () => {
    const mensagem = montarMensagemDaViagem({ ...VIAGEM, vagasLivres: 1, precoCentavos: 0 }, LINK)

    expect(mensagem).toContain('1 vaga livre, carona gratuita.')
    expect(mensagem).not.toContain('R$')
  })

  it('usa "no" para sábado e domingo', () => {
    const mensagem = montarMensagemDaViagem({ ...VIAGEM, partidaEm: '2026-10-17T15:00:00Z' }, LINK)

    expect(mensagem).toContain('Guapé no sábado, 17/10, às 12:00.')
  })
})

describe('montarLinkDoWhatsApp', () => {
  it('abre o wa.me com a mensagem codificada', () => {
    expect(montarLinkDoWhatsApp('Oi, tudo bem?')).toBe('https://wa.me/?text=Oi%2C%20tudo%20bem%3F')
  })

  it('codifica acentos, quebras de linha e caracteres especiais sem perder nada', () => {
    const mensagem = montarMensagemDaViagem(
      {
        ...VIAGEM,
        origem: { id: 3162500, nome: 'São João del-Rei', uf: 'MG' },
        destino: { id: 3150539, nome: "Pingo-d'Água", uf: 'MG' },
      },
      'https://devolta.app/viagens/42?origem=a&b=c#topo',
    )
    const link = montarLinkDoWhatsApp(mensagem)
    const texto = link.slice('https://wa.me/?text='.length)

    expect(texto).toContain('S%C3%A3o%20Jo%C3%A3o%20del-Rei')
    expect(texto).toContain('%0A')
    // Nada que encerre o parâmetro text ou a URL antes da hora
    expect(texto).not.toMatch(/[\s&#?]/)
    expect(new URL(link).searchParams.get('text')).toBe(mensagem)
  })
})
