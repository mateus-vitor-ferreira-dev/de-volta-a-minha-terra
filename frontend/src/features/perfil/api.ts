import { api } from '@/lib/api'
import type { CidadeResumo } from '@/lib/cidades'
import type { SeloUniversitario } from '@/features/verificacao/api'
import type { TipoChavePix } from '@/lib/utils/chave-pix'

/** Perfil do próprio usuário (RF02). Detalhes em rotas-api/autenticacao/usuarios.md. */
export interface Perfil {
  id: number
  nome: string
  email: string
  fotoUrl: string | null
  whatsapp: string | null
  curso: string | null
  cidadeNatal: CidadeResumo | null
  /** Com a cidade natal, forma a rota que o início mostra */
  cidadeEstudo: CidadeResumo | null
  chavePix: string | null
  /** `null` em chave antiga, gravada antes de o perfil pedir o tipo */
  tipoChavePix: TipoChavePix | null
  /** Km por litro do carro; preenche a calculadora de divisão de custos */
  consumoKmPorLitro: number | null
  veiculoModelo?: string | null
  veiculoCor?: string | null
  veiculoPlaca?: string | null
  verificacaoUniversitaria: SeloUniversitario | null
}

/** Campo ausente não muda; `null` ou texto vazio apaga. */
export interface AtualizarPerfilEntrada {
  nome?: string
  fotoUrl?: string | null
  whatsapp?: string | null
  curso?: string | null
  cidadeNatalId?: number | null
  cidadeEstudoId?: number | null
  chavePix?: string | null
  /** Obrigatório quando há chave Pix */
  tipoChavePix?: TipoChavePix | null
  consumoKmPorLitro?: number | null
  veiculoModelo?: string | null
  veiculoCor?: string | null
  veiculoPlaca?: string | null
}

export function buscarPerfil(): Promise<Perfil> {
  return api<Perfil>('/usuarios/eu')
}

export function atualizarPerfil(entrada: AtualizarPerfilEntrada): Promise<Perfil> {
  return api<Perfil>('/usuarios/eu', { method: 'PATCH', body: JSON.stringify(entrada) })
}

/** Exclui a conta de quem está logado e encerra as sessões. A senha confirma o pedido. */
export function excluirConta(senha: string): Promise<void> {
  return api<void>('/usuarios/eu', { method: 'DELETE', body: JSON.stringify({ senha }) })
}
