import { nextTick } from 'vue'
import type { RouteLocationNormalized } from 'vue-router'

declare module 'vue-router' {
  interface RouteMeta {
    /** Nome da tela na aba e no histórico do navegador, e o que o leitor de tela anuncia */
    titulo?: string
  }
}

const NOME_DO_APP = 'De volta à minha terra'

/** "Buscar carona — De volta à minha terra"; o início fica só com o nome do app. */
export function tituloDaAba(destino: Pick<RouteLocationNormalized, 'meta'>): string {
  return destino.meta.titulo ? `${destino.meta.titulo} — ${NOME_DO_APP}` : NOME_DO_APP
}

/**
 * Depois de trocar de tela: atualiza o título da aba e leva o foco ao título da tela nova. Sem isso,
 * quem usa leitor de tela continua no link que clicou e não fica sabendo que a tela mudou. Na
 * primeira carga o foco fica onde o navegador põe, no começo da página.
 */
export async function aposNavegar(
  destino: RouteLocationNormalized,
  origem: RouteLocationNormalized,
) {
  document.title = tituloDaAba(destino)
  if (origem.matched.length === 0 || destino.path === origem.path) return

  await nextTick()
  const titulo = document.querySelector<HTMLElement>('h1')
  if (!titulo) return
  titulo.setAttribute('tabindex', '-1')
  titulo.focus({ preventScroll: true })
}
