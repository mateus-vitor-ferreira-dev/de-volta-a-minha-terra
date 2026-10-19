import { formatarPartidaComPreposicao } from '@/lib/utils/data'
import { formatarCentavos } from '@/lib/utils/moeda'

import type { Viagem } from './api'

type ViagemParaCompartilhar = Pick<
  Viagem,
  'origem' | 'destino' | 'partidaEm' | 'vagasLivres' | 'precoCentavos' | 'pontoDeEncontro'
>

/**
 * Mensagem pronta para o grupo de carona (RF18): rota, dia e hora em Brasília, ponto de encontro,
 * vagas livres, valor por pessoa (ou carona gratuita) e o link da viagem. Nunca leva contato do
 * motorista (RN07).
 *
 * Vou de Lavras para Guapé na sexta, 16/10, às 17:00.
 * Saída: Portaria da UFLA.
 * 3 vagas livres, R$ 25,00 por pessoa.
 * Reserve pelo link: https://.../viagens/42
 */
export function montarMensagemDaViagem(
  viagem: ViagemParaCompartilhar,
  linkDaViagem: string,
): string {
  const vagas = viagem.vagasLivres === 1 ? '1 vaga livre' : `${viagem.vagasLivres} vagas livres`
  const valor =
    viagem.precoCentavos > 0
      ? `${formatarCentavos(viagem.precoCentavos)} por pessoa`
      : 'carona gratuita'
  const partida = formatarPartidaComPreposicao(viagem.partidaEm)
  return [
    `Vou de ${viagem.origem.nome} para ${viagem.destino.nome} ${partida}.`,
    // Viagem anterior ao campo não tem ponto: a linha some em vez de sair "Saída: null"
    ...(viagem.pontoDeEncontro ? [`Saída: ${viagem.pontoDeEncontro.replace(/\.$/, '')}.`] : []),
    `${vagas}, ${valor}.`,
    `Reserve pelo link: ${linkDaViagem}`,
  ].join('\n')
}

/** Abre o WhatsApp (app ou web) com a mensagem, para a pessoa escolher o grupo. Sem API paga. */
export function montarLinkDoWhatsApp(mensagem: string): string {
  return `https://wa.me/?text=${encodeURIComponent(mensagem)}`
}
