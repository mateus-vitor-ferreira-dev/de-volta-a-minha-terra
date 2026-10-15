import { formatarCentavos } from '@/lib/utils/moeda'

import type { Viagem } from './api'

/** "3 vagas · R$ 25,00 por pessoa" ou "1 vaga · sem divisão de custos" */
export function descreverVagasEValor(viagem: Pick<Viagem, 'vagasTotal' | 'precoCentavos'>): string {
  const vagas = viagem.vagasTotal === 1 ? '1 vaga' : `${viagem.vagasTotal} vagas`
  const valor =
    viagem.precoCentavos > 0
      ? `${formatarCentavos(viagem.precoCentavos)} por pessoa`
      : 'sem divisão de custos'
  return `${vagas} · ${valor}`
}
