import { describe, expect, it } from 'vitest'

import { mensagemParaOMotorista, mensagemParaOPassageiro } from './mensagens'

const VIAGEM = {
  origem: { id: 3138203, nome: 'Lavras', uf: 'MG' },
  destino: { id: 3128105, nome: 'Guapé', uf: 'MG' },
  // Sexta, 23/10, 17h em Brasília
  partidaEm: '2026-10-23T20:00:00Z',
}

describe('mensagens do WhatsApp da reserva', () => {
  it('o passageiro se apresenta ao motorista pelo primeiro nome', () => {
    expect(mensagemParaOMotorista('Ana Souza', 2, VIAGEM)).toBe(
      'Oi, Ana! Reservei 2 vagas na sua viagem de Lavras para Guapé na sexta, 23/10, às 17:00, ' +
        'pelo De volta à minha terra. Onde a gente se encontra?',
    )
    expect(mensagemParaOMotorista('Ana', 1, VIAGEM)).toContain('Reservei 1 vaga na sua viagem')
  })

  it('o motorista chama o passageiro', () => {
    expect(mensagemParaOPassageiro('Bruno Lima', VIAGEM)).toBe(
      'Oi, Bruno! Vi sua reserva na minha viagem de Lavras para Guapé na sexta, 23/10, às 17:00.',
    )
  })

  it('sábado e domingo levam "no"', () => {
    const sabado = { ...VIAGEM, partidaEm: '2026-10-24T20:00:00Z' }
    expect(mensagemParaOPassageiro('Bruno', sabado)).toContain('no sábado, 24/10')
  })
})
