/**
 * Cliente HTTP da API. Front e API ficam na mesma origem (proxy /api), então o
 * cookie de sessão vai sozinho; aqui só repassamos o token CSRF do Spring Security.
 * Formato das rotas e dos erros: rotas-api/README.md.
 */
export class ErroDaApi extends Error {
  constructor(
    public readonly status: number,
    public readonly codigo: string,
    mensagem: string,
    /** Mensagem de cada campo inválido, quando o código é DADOS_INVALIDOS */
    public readonly campos: Record<string, string> = {},
  ) {
    super(mensagem)
  }
}

const METODOS_SEM_CSRF = ['GET', 'HEAD', 'OPTIONS']

function tokenCsrf(): string | undefined {
  return document.cookie
    .split('; ')
    .find((c) => c.startsWith('XSRF-TOKEN='))
    ?.split('=')[1]
}

/** Na primeira escrita da visita ainda não há cookie XSRF-TOKEN: GET /api/csrf cria um. */
async function garantirTokenCsrf(): Promise<string | undefined> {
  if (!tokenCsrf()) await fetch('/api/csrf')
  return tokenCsrf()
}

export async function api<T>(caminho: string, opcoes: RequestInit = {}): Promise<T> {
  const cabecalhos = new Headers(opcoes.headers)
  if (opcoes.body !== undefined) cabecalhos.set('Content-Type', 'application/json')
  const metodo = (opcoes.method ?? 'GET').toUpperCase()
  if (!METODOS_SEM_CSRF.includes(metodo)) {
    const csrf = await garantirTokenCsrf()
    if (csrf) cabecalhos.set('X-XSRF-TOKEN', decodeURIComponent(csrf))
  }

  const resposta = await fetch(`/api${caminho}`, { ...opcoes, headers: cabecalhos })
  if (!resposta.ok) {
    const erro = await resposta.json().catch(() => ({}))
    throw new ErroDaApi(
      resposta.status,
      erro.codigo ?? 'ERRO',
      erro.mensagem ?? resposta.statusText,
      erro.campos ?? {},
    )
  }
  return resposta.status === 204 ? (undefined as T) : resposta.json()
}
