import {
  validarPlaca,
  VEICULO_COR_MAXIMO,
  VEICULO_MODELO_MAXIMO,
} from '@/features/perfil/validacao'
import type { CidadeResumo } from '@/lib/cidades'
import { reaisParaCentavos } from '@/lib/utils/moeda'

/** Regras do anúncio de viagem. O servidor revalida tudo; aqui é só para avisar antes. */

export const VAGAS_MINIMO = 1
export const VAGAS_MAXIMO = 6
export const PRECO_MAXIMO_CENTAVOS = 100_000
export const PONTO_DE_ENCONTRO_MAXIMO = 200

export type FrequenciaFormulario = 'UNICA' | 'SEMANAL' | 'QUINZENAL'

export interface FormularioDeViagem {
  origem: CidadeResumo | null
  destino: CidadeResumo | null
  data: string
  hora: string
  vagasTotal: number
  temDivisaoDeCustos: boolean
  /** Valor por passageiro como a pessoa digitou, em reais */
  valor: string
  pontoDeEncontro: string
  pontoDeEncontroFixo?: boolean
  veiculoModelo?: string
  veiculoCor?: string
  veiculoPlaca?: string
  salvarVeiculoNoPerfil?: boolean
  frequencia?: FrequenciaFormulario
}

/** Os mesmos nomes dos campos da API, para os erros do servidor caírem no campo certo. */
export type CampoDaViagem =
  | 'origemCidadeId'
  | 'destinoCidadeId'
  | 'data'
  | 'hora'
  | 'pontoDeEncontro'
  | 'vagasTotal'
  | 'precoCentavos'
  | 'veiculoModelo'
  | 'veiculoCor'
  | 'veiculoPlaca'

export type ErrosDaViagem = Partial<Record<CampoDaViagem, string>>

/** `hoje` é a data de hoje em Brasília ("2026-10-16"), para recusar data que já passou. */
export function validarAnuncio(formulario: FormularioDeViagem, hoje: string): ErrosDaViagem {
  const erros: ErrosDaViagem = {}
  if (!formulario.origem) erros.origemCidadeId = 'Escolha a cidade de origem na lista'
  if (!formulario.destino) erros.destinoCidadeId = 'Escolha a cidade de destino na lista'
  else if (formulario.origem?.id === formulario.destino.id) {
    erros.destinoCidadeId = 'O destino precisa ser diferente da origem'
  }

  if (!formulario.data) erros.data = 'Informe a data'
  else if (formulario.data < hoje) erros.data = 'Escolha uma data a partir de hoje'
  if (!formulario.hora) erros.hora = 'Informe a hora'

  if (!formulario.pontoDeEncontro.trim()) erros.pontoDeEncontro = 'Informe o ponto de encontro'
  else if (formulario.pontoDeEncontro.trim().length > PONTO_DE_ENCONTRO_MAXIMO) {
    erros.pontoDeEncontro = `O ponto de encontro pode ter no máximo ${PONTO_DE_ENCONTRO_MAXIMO} caracteres`
  }

  if (formulario.vagasTotal < VAGAS_MINIMO || formulario.vagasTotal > VAGAS_MAXIMO) {
    erros.vagasTotal = `As vagas vão de ${VAGAS_MINIMO} a ${VAGAS_MAXIMO}`
  }

  if (formulario.temDivisaoDeCustos) {
    const centavos = reaisParaCentavos(formulario.valor)
    if (!formulario.valor.trim()) {
      erros.precoCentavos = 'Informe o valor por passageiro'
    } else if (centavos === undefined) {
      erros.precoCentavos = 'Digite um valor como 25,00'
    } else if (centavos <= 0) {
      erros.precoCentavos = 'O valor por passageiro precisa ser maior que zero'
    } else if (centavos > PRECO_MAXIMO_CENTAVOS) {
      erros.precoCentavos = 'O valor por passageiro pode ser no máximo R$ 1.000,00'
    }
  }

  if ((formulario.veiculoModelo ?? '').trim().length > VEICULO_MODELO_MAXIMO) {
    erros.veiculoModelo = `O modelo do veículo pode ter no máximo ${VEICULO_MODELO_MAXIMO} caracteres`
  }
  if ((formulario.veiculoCor ?? '').trim().length > VEICULO_COR_MAXIMO) {
    erros.veiculoCor = `A cor do veículo pode ter no máximo ${VEICULO_COR_MAXIMO} caracteres`
  }
  const erroPlaca = validarPlaca(formulario.veiculoPlaca ?? '')
  if (erroPlaca) erros.veiculoPlaca = erroPlaca

  return erros
}
