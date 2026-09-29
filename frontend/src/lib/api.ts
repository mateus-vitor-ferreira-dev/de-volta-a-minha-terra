/**
 * Cliente HTTP da API. Front e API ficam na mesma origem (proxy /api), então o
 * cookie de sessão vai sozinho; aqui só repassamos o token CSRF do Spring Security.
 */
export class ErroDaApi extends Error {
  constructor(
    public readonly status: number,
    public readonly codigo: string,
    mensagem: string,
  ) {
    super(mensagem)
  }
}

function tokenCsrf(): string | undefined {
  return document.cookie
    .split('; ')
    .find((c) => c.startsWith('XSRF-TOKEN='))
    ?.split('=')[1]
}

export async function api<T>(caminho: string, opcoes: RequestInit = {}): Promise<T> {
  const cabecalhos = new Headers(opcoes.headers)
  if (opcoes.body !== undefined) cabecalhos.set('Content-Type', 'application/json')
  const csrf = tokenCsrf()
  if (csrf) cabecalhos.set('X-XSRF-TOKEN', decodeURIComponent(csrf))

  const resposta = await fetch(`/api${caminho}`, { ...opcoes, headers: cabecalhos })
  if (!resposta.ok) {
    const erro = await resposta.json().catch(() => ({}))
    throw new ErroDaApi(
      resposta.status,
      erro.codigo ?? 'ERRO',
      erro.mensagem ?? resposta.statusText,
    )
  }
  return resposta.status === 204 ? (undefined as T) : resposta.json()
}
