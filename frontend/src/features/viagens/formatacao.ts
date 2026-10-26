import { formatarCentavos } from '@/lib/utils/moeda'

import type { Viagem } from './api'

/** "3 vagas, R$ 25,00 por pessoa" ou "1 vaga, sem divisão de custos" */
export function descreverVagasEValor(viagem: Pick<Viagem, 'vagasTotal' | 'precoCentavos'>): string {
  const vagas = viagem.vagasTotal === 1 ? '1 vaga' : `${viagem.vagasTotal} vagas`
  const valor =
    viagem.precoCentavos > 0
      ? `${formatarCentavos(viagem.precoCentavos)} por pessoa`
      : 'sem divisão de custos'
  return `${vagas}, ${valor}`
}

/** "1 vaga", "3 vagas" */
export function descreverVagas(quantidade: number): string {
  return quantidade === 1 ? '1 vaga' : `${quantidade} vagas`
}

/** Valor por passageiro do cartão: "R$ 25,00" ou "Carona gratuita" */
export function descreverValor(precoCentavos: number): string {
  return precoCentavos > 0 ? formatarCentavos(precoCentavos) : 'Carona gratuita'
}

/**
 * Quanto do carro já está reservado, para o motorista ver na lista sem abrir cada viagem:
 * "Nenhuma vaga reservada ainda", "1 de 3 vagas reservadas" ou "Lotada: 3 de 3 vagas".
 */
export function descreverOcupacao(viagem: Pick<Viagem, 'vagasTotal' | 'vagasLivres'>): string {
  const reservadas = viagem.vagasTotal - viagem.vagasLivres
  const total = descreverVagas(viagem.vagasTotal)
  if (reservadas === 0) return 'Nenhuma vaga reservada ainda'
  if (viagem.vagasLivres === 0) return `Lotada: ${reservadas} de ${total}`
  return `${reservadas} de ${total} reservadas`
}
