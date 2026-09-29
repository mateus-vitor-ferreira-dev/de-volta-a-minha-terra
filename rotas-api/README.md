# 🧪 Rotas da API

Tudo o que é preciso para chamar cada rota da API no **Insomnia** ou no **Postman**: método, URL, cabeçalhos, corpo de exemplo e as respostas possíveis. Serve para testar uma rota enquanto ela é desenvolvida e para o front saber exatamente o que mandar e o que vai receber.

| Arquivo | O que tem |
|---|---|
| [`de-volta-a-minha-terra.postman_collection.json`](de-volta-a-minha-terra.postman_collection.json) | Coleção pronta para importar, no Insomnia ou no Postman |
| [`csrf.md`](csrf.md) | `GET /api/csrf`: o token que toda requisição de escrita precisa |
| [`usuarios.md`](usuarios.md) | Cadastro e usuário logado |
| [`sessoes.md`](sessoes.md) | Login e logout |
| [`cidades.md`](cidades.md) | Autocompletar dos municípios do IBGE |
| [`faculdades.md`](faculdades.md) | Faculdades de uma cidade, do e-MEC |
| [`_modelo.md`](_modelo.md) | Molde para documentar uma rota nova |

## ⚡ Começando em 1 minuto

1. Suba o banco e a API (veja [Rodando localmente](../README.md#-rodando-localmente)): a API fica em `http://localhost:8080`.
2. Importe a coleção:
   - **Insomnia:** *Import* → *From File* → escolha o `.json` desta pasta.
   - **Postman:** *Import* → arraste o `.json` desta pasta.
3. Rode as requisições **nesta ordem**:
   1. `Preparação › Obter token CSRF`: grava o token na variável `csrfToken` da coleção.
   2. `Conta e sessão › Cadastrar usuário` (ou `Entrar`, se a conta já existe): abre a sessão.
   3. Qualquer outra rota. O cookie da sessão vai sozinho.

## 🔐 Como a autenticação funciona

A API **não usa JWT nem `Authorization: Bearer`** ([ADR 0002](../docs/adr/0002-sessao-em-vez-de-jwt.md)). Ela usa dois cookies, que o Insomnia e o Postman guardam e reenviam sozinhos, como um navegador:

| Cookie | Quem cria | Para que serve |
|---|---|---|
| `XSRF-TOKEN` | `GET /api/csrf` | Proteção contra CSRF. O **mesmo valor** precisa ir no cabeçalho `X-XSRF-TOKEN` |
| `SESSION` | Cadastro e login | Identifica quem está logado. `HttpOnly`: o JavaScript do front não lê |

Na prática, cada requisição leva:

| Tipo de requisição | Cabeçalhos | Cookies |
|---|---|---|
| `GET` pública | nenhum | nenhum |
| `GET` autenticada | nenhum | `SESSION` |
| `POST`, `PATCH`, `PUT`, `DELETE` pública (cadastro, login) | `Content-Type: application/json` e `X-XSRF-TOKEN: {{csrfToken}}` | `XSRF-TOKEN` |
| `POST`, `PATCH`, `PUT`, `DELETE` autenticada | `Content-Type: application/json` (se tiver corpo) e `X-XSRF-TOKEN: {{csrfToken}}` | `XSRF-TOKEN` e `SESSION` |

> [!TIP]
> **Recebeu `403 CSRF_INVALIDO`?** Rode de novo o `Obter token CSRF`. Isso acontece quando o cookie `XSRF-TOKEN` foi apagado (limpou os cookies, trocou de ambiente) ou quando o script que grava a variável `csrfToken` não rodou. Nesse caso, copie o `token` da resposta e cole na variável `csrfToken` da coleção.
>
> **Recebeu `401 NAO_AUTENTICADO`?** Faça login de novo. A sessão acaba no logout ou depois de 7 dias sem uso.

### Variáveis da coleção

| Variável | Valor padrão | Observação |
|---|---|---|
| `baseUrl` | `http://localhost:8080` | Para testar pelo proxy do front, use `http://localhost:5173`. Em produção, a URL da Vercel |
| `csrfToken` | vazio | Preenchida pelo `Obter token CSRF` |

## ❌ Formato de erro

Todo erro tem o mesmo formato. `campos` só aparece em erro de validação:

```json
{
  "codigo": "DADOS_INVALIDOS",
  "mensagem": "Confira os campos destacados",
  "campos": { "email": "E-mail inválido" }
}
```

O front decide o que fazer pelo `codigo`, nunca pelo texto da `mensagem`.

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | Algum campo não passou na validação. Veja `campos` |
| 400 | `CORPO_INVALIDO` | O corpo não é um JSON válido |
| 401 | `NAO_AUTENTICADO` | Rota exige login e não há sessão válida |
| 401 | `CREDENCIAIS_INVALIDAS` | Login com e-mail ou senha errados |
| 403 | `CSRF_INVALIDO` | Faltou o cabeçalho `X-XSRF-TOKEN`, ou ele não bate com o cookie |
| 403 | `ACESSO_NEGADO` | Logado, mas sem permissão sobre o recurso |
| 404 | `NAO_ENCONTRADO` | Rota ou recurso inexistente |
| 405 | `METODO_NAO_PERMITIDO` | Método HTTP errado para a rota |
| 409 | `EMAIL_JA_CADASTRADO` | Cadastro com um e-mail que já tem conta |
| 423 | `CONTA_BLOQUEADA` | 5 senhas erradas seguidas: login bloqueado por 15 minutos (RNF02) |
| 500 | `ERRO_INTERNO` | Erro inesperado. O detalhe fica só no log da API |

Código novo entra nesta tabela no mesmo PR que o cria.

## ➕ Rota nova? Documente no mesmo PR

Rota criada ou alterada só está pronta quando esta pasta também foi atualizada:

1. Copie o [`_modelo.md`](_modelo.md) para `<recurso>.md` (ex.: `viagens.md`), ou acrescente a rota no arquivo do recurso, se ele já existe.
2. Adicione a requisição na coleção, dentro da pasta do recurso. O jeito mais fácil: monte a requisição no Insomnia ou no Postman, exporte a coleção como **Postman Collection v2.1** e substitua o `.json` desta pasta.
3. Os exemplos usam **dados fictícios**, nunca dados reais de ninguém (LGPD).
