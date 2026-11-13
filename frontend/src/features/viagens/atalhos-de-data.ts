import { dataParaInstante, formatarDia } from '@/lib/utils/data'

/**
 * Atalhos de data da busca: hoje, amanhã e o próximo fim de semana. Quem estuda longe volta para
 * casa na sexta e retorna no domingo (Entrega 2: 38% a cada 15 dias), e a data é a dor nº 1.
 */
export interface AtalhoDeData {
  /** "Hoje", "Amanhã", "Sex": curto, para os cinco caberem numa linha do celular */
  rotulo: string
  /** "Sexta, 30/10": o que o leitor de tela fala */
  descricao: string
  /** "30/10" */
  diaEMes: string
  /** "2026-10-30" */
  data: string
}

const SEXTA = 5
const SABADO = 6
const DOMINGO = 0
const FIM_DE_SEMANA = [SEXTA, SABADO, DOMINGO]

function somarDias(data: string, dias: number): string {
  const instante = new Date(`${data}T12:00:00Z`)
  instante.setUTCDate(instante.getUTCDate() + dias)
  return instante.toISOString().slice(0, 10)
}

function diaDaSemana(data: string): number {
  return new Date(`${data}T12:00:00Z`).getUTCDay()
}

/**
 * Hoje, amanhã e as sextas, sábados e domingos dos 6 dias seguintes, na ordem do calendário: cada
 * dia da semana aparece uma vez só. `hoje` vem de `hojeNoFuso()`, já no horário de Brasília.
 */
export function atalhosDeData(hoje: string): AtalhoDeData[] {
  const atalho = (data: string, rotulo?: string): AtalhoDeData => {
    const descricao = formatarDia(dataParaInstante(data))
    const [semana = '', diaEMes = ''] = descricao.split(', ')
    return {
      rotulo: rotulo ?? semana.slice(0, 3),
      descricao: rotulo ? `${rotulo}, ${diaEMes}` : descricao,
      diaEMes,
      data,
    }
  }
  const atalhos = [atalho(hoje, 'Hoje'), atalho(somarDias(hoje, 1), 'Amanhã')]
  for (let dias = 2; dias <= 7; dias++) {
    const data = somarDias(hoje, dias)
    if (FIM_DE_SEMANA.includes(diaDaSemana(data))) atalhos.push(atalho(data))
  }
  return atalhos
}
