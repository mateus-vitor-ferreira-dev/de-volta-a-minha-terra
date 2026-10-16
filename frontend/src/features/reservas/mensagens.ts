import type { Viagem } from '@/features/viagens/api'
import { formatarPartidaComPreposicao } from '@/lib/utils/data'

type ViagemDaMensagem = Pick<Viagem, 'origem' | 'destino' | 'partidaEm'>

function primeiroNome(nome: string): string {
  return nome.trim().split(/\s+/)[0] ?? nome
}

function descreverTrecho(viagem: ViagemDaMensagem): string {
  return `de ${viagem.origem.nome} para ${viagem.destino.nome} ${formatarPartidaComPreposicao(viagem.partidaEm)}`
}

/**
 * Primeira mensagem do passageiro para o motorista, depois de reservar (RF08):
 * "Oi, Ana! Reservei 2 vagas na sua viagem de Lavras para Guapé na sexta, 23/10, às 17:00, pelo
 * De volta à minha terra. Onde a gente se encontra?"
 */
export function mensagemParaOMotorista(
  nomeDoMotorista: string,
  vagas: number,
  viagem: ViagemDaMensagem,
): string {
  const reservei = vagas === 1 ? 'Reservei 1 vaga' : `Reservei ${vagas} vagas`
  return (
    `Oi, ${primeiroNome(nomeDoMotorista)}! ${reservei} na sua viagem ${descreverTrecho(viagem)}, ` +
    'pelo De volta à minha terra. Onde a gente se encontra?'
  )
}

/**
 * Mensagem do motorista para um passageiro confirmado (RF08):
 * "Oi, Bruno! Vi sua reserva na minha viagem de Lavras para Guapé na sexta, 23/10, às 17:00."
 */
export function mensagemParaOPassageiro(
  nomeDoPassageiro: string,
  viagem: ViagemDaMensagem,
): string {
  return `Oi, ${primeiroNome(nomeDoPassageiro)}! Vi sua reserva na minha viagem ${descreverTrecho(viagem)}.`
}
