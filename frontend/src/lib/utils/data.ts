/**
 * Datas e horas na tela. A API trafega instantes em UTC; quem usa lê e digita no horário de
 * Brasília, o fuso de todas as rotas atendidas.
 */
export const FUSO_DO_APP = 'America/Sao_Paulo'

const diaDaSemana = new Intl.DateTimeFormat('pt-BR', { timeZone: FUSO_DO_APP, weekday: 'long' })
const diaEMes = new Intl.DateTimeFormat('pt-BR', {
  timeZone: FUSO_DO_APP,
  day: '2-digit',
  month: '2-digit',
})
const horaEMinuto = new Intl.DateTimeFormat('pt-BR', {
  timeZone: FUSO_DO_APP,
  hour: '2-digit',
  minute: '2-digit',
  hourCycle: 'h23',
})
const dataIso = new Intl.DateTimeFormat('en-CA', {
  timeZone: FUSO_DO_APP,
  year: 'numeric',
  month: '2-digit',
  day: '2-digit',
})

/** "sexta", "sábado": o dia da semana sem o "-feira" */
function nomeDoDiaDaSemana(data: Date): string {
  return diaDaSemana.format(data).split('-')[0] ?? ''
}

/** "Sexta, 16/10" */
export function formatarDia(instante: string | Date): string {
  const data = new Date(instante)
  const semana = nomeDoDiaDaSemana(data)
  return `${semana.charAt(0).toUpperCase() + semana.slice(1)}, ${diaEMes.format(data)}`
}

/** "17:00" */
export function formatarHora(instante: string | Date): string {
  return horaEMinuto.format(new Date(instante))
}

/** "Sexta, 16/10, às 17:00" */
export function formatarPartida(instante: string | Date): string {
  return `${formatarDia(instante)}, às ${formatarHora(instante)}`
}

/**
 * Uma data do calendário ("2026-10-16", sem hora) como instante: meio-dia em Brasília, longe da
 * virada do dia em qualquer fuso, para formatar com as funções acima.
 */
export function dataParaInstante(data: string): Date {
  return new Date(`${data}T15:00:00Z`)
}

/** "na sexta", "no sábado": para frases como "Nenhuma viagem na sexta" */
export function descreverDiaDaSemana(data: string): string {
  const semana = nomeDoDiaDaSemana(dataParaInstante(data))
  return `${semana === 'sábado' || semana === 'domingo' ? 'no' : 'na'} ${semana}`
}

/** "sexta, 16/10, às 17:00": a partida no meio de uma frase, como na mensagem do WhatsApp. */
export function formatarPartidaNaFrase(instante: string | Date): string {
  const data = new Date(instante)
  const semana = diaDaSemana.format(data).split('-')[0] ?? ''
  return `${semana}, ${diaEMes.format(data)}, às ${horaEMinuto.format(data)}`
}

/** "na sexta, 16/10, às 17:00", mas "no sábado" e "no domingo": a partida dentro de uma frase. */
export function formatarPartidaComPreposicao(instante: string | Date): string {
  const partida = formatarPartidaNaFrase(instante)
  return `${/^(sábado|domingo)/.test(partida) ? 'no' : 'na'} ${partida}`
}

/** A data de hoje em Brasília, no formato do input de data ("2026-10-16"). */
export function hojeNoFuso(agora: Date = new Date()): string {
  return dataIso.format(agora)
}
