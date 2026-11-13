import type { InjectionKey } from 'vue'

/** Os dois textos que a pessoa aceita no cadastro. O id é também o nome da rota da página. */
export type TextoLegalId = 'termos' | 'privacidade'

export const TEXTOS_LEGAIS: Record<TextoLegalId, { titulo: string; versao: string }> = {
  termos: { titulo: 'Termos de uso', versao: 'Versão 1, de outubro de 2026' },
  privacidade: { titulo: 'Privacidade', versao: 'Versão 1, de outubro de 2026' },
}

/**
 * Dentro da janela do cadastro, o link de um texto para o outro troca o texto da janela em vez de
 * navegar, para a pessoa não sair do formulário que está preenchendo.
 */
export const ABRIR_TEXTO_LEGAL: InjectionKey<(id: TextoLegalId) => void> = Symbol('abrirTextoLegal')
