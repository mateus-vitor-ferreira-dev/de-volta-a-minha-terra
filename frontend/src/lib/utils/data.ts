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

/** "Sexta, 16/10 · 17:00" */
export function formatarPartida(instante: string | Date): string {
  const data = new Date(instante)
  const semana = diaDaSemana.format(data).split('-')[0] ?? ''
  const semanaComMaiuscula = semana.charAt(0).toUpperCase() + semana.slice(1)
  return `${semanaComMaiuscula}, ${diaEMes.format(data)} · ${horaEMinuto.format(data)}`
}

/** A data de hoje em Brasília, no formato do input de data ("2026-10-16"). */
export function hojeNoFuso(agora: Date = new Date()): string {
  return dataIso.format(agora)
}
