import type { LocationQuery } from 'vue-router'

/**
 * Taxa de reserva exibida só nas sessões de teste da Entrega 4: o modelo de receita propõe R$ 2,00
 * por vaga, e o teste observa se o passageiro reserva mesmo vendo a taxa. Nada é cobrado.
 *
 * O facilitador liga a sessão abrindo qualquer tela com `?sessao=teste-da-taxa` no celular do
 * participante, e desliga com `?sessao=fim-do-teste` (ou fechando a aba). A marca fica só naquela
 * aba (sessionStorage): quem usa o app fora do teste nunca vê a taxa.
 */
export const TAXA_DE_TESTE_CENTAVOS_POR_VAGA = 200

const CHAVE = 'sessao-de-teste-da-taxa'

/** Liga ou desliga a sessão de teste conforme a URL. Chamado a cada troca de tela. */
export function registrarSessaoDeTeste(query: LocationQuery) {
  try {
    if (query.sessao === 'teste-da-taxa') sessionStorage.setItem(CHAVE, '1')
    else if (query.sessao === 'fim-do-teste') sessionStorage.removeItem(CHAVE)
  } catch {
    // Navegador sem sessionStorage (aba anônima restrita): a taxa simplesmente não aparece
  }
}

export function sessaoDeTesteAtiva(): boolean {
  try {
    return sessionStorage.getItem(CHAVE) === '1'
  } catch {
    return false
  }
}
