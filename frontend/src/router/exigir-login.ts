import type { RouteLocationNormalized, RouteLocationRaw } from 'vue-router'

import { useSessao } from '@/features/autenticacao/composables/useSessao'

declare module 'vue-router' {
  interface RouteMeta {
    /** A página só abre com sessão; sem ela, vai para Entrar e volta depois do login. */
    exigeLogin?: boolean
  }
}

/** Guarda global das rotas com `meta: { exigeLogin: true }`. */
export async function exigirLogin(
  destino: RouteLocationNormalized,
): Promise<true | RouteLocationRaw> {
  if (!destino.meta.exigeLogin) return true

  const sessao = useSessao()
  if (!sessao.usuario) {
    try {
      await sessao.carregar()
    } catch {
      // Sem conexão com a API: a tela de Entrar mostra o erro quando a pessoa tentar
    }
  }
  if (sessao.usuario) return true
  return { name: 'entrar', query: { voltarPara: destino.fullPath } }
}
