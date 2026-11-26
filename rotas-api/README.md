# 🧪 Rotas da API

Tudo o que é preciso para chamar cada rota da API no **Insomnia** ou no **Postman**: método, URL, cabeçalhos, corpo de exemplo e as respostas possíveis. Serve para testar uma rota enquanto ela é desenvolvida e para o front saber exatamente o que mandar e o que vai receber.

Uma pasta por assunto. Cada uma tem a documentação das rotas e uma coleção só daquele assunto, para importar no Insomnia ou no Postman.

| Pasta | Rotas | Precisa de login? |
|---|---|---|
| [`autenticacao/`](autenticacao/) | CSRF, cadastro, login, logout e usuário logado | Cadastro e login não; as outras, sim |
| [`cidades/`](cidades/) | Autocompletar dos municípios do IBGE | Não |
| [`faculdades/`](faculdades/) | Faculdades de uma cidade, do e-MEC | Não |
| [`verificacao-universitaria/`](verificacao-universitaria/) | Domínios aceitos, solicitação e confirmação de verificação universitária | Solicitação, sim; faculdades e confirmação, não |
| [`viagens/`](viagens/) | Anunciar viagem única, buscar viagens, minhas viagens, detalhes da viagem e divisão de custos | Anunciar, minhas viagens e divisão de custos, sim; a busca e os detalhes, não |
| [`minha-rota/`](minha-rota/) | As próximas viagens nos dois sentidos da rota da pessoa | Sim |
| [`reservas/`](reservas/) | Reservar vagas, minha reserva na viagem, detalhes da reserva com WhatsApp e Pix, passageiros da viagem, minhas reservas e cancelamentos | Sim |

[`_modelo.md`](_modelo.md) é o molde para documentar uma rota nova.

## ⚡ Começando em 1 minuto

1. Suba o banco e a API (veja [Rodando localmente](../README.md#-rodando-localmente)): a API fica em `http://localhost:8080`.
2. Importe a coleção do assunto que vai testar, o arquivo `.postman_collection.json` dentro da pasta dele:
   - **Insomnia:** *Import* → *From File*. Dá para escolher vários arquivos de uma vez.
   - **Postman:** *Import* → arraste os arquivos.
3. Rotas públicas (cidades, faculdades) funcionam direto. Para as que exigem login, rode na coleção **Autenticação**, nesta ordem:
   1. `Obter token CSRF`: grava o token na variável `csrfToken`.
   2. `Cadastrar usuário` (ou `Entrar`, se a conta já existe): abre a sessão.
   3. Qualquer rota que precise de login. O cookie da sessão vai sozinho, inclusive para as outras coleções.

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
> **Recebeu `403 CSRF_INVALIDO`?** Rode de novo o `Obter token CSRF`. Isso acontece quando o cookie `XSRF-TOKEN` foi apagado (limpou os cookies, trocou de ambiente) ou quando o script que grava a variável `csrfToken` não rodou. Nesse caso, copie o `token` da resposta e cole na variável `csrfToken` da coleção Autenticação.
>
> **Recebeu `401 NAO_AUTENTICADO`?** Faça login de novo. A sessão acaba no logout ou depois de 7 dias sem uso.

### Variáveis das coleções

| Variável | Valor padrão | Observação |
|---|---|---|
| `baseUrl` | `http://localhost:8080` | Para testar pelo proxy do front, use `http://localhost:5173`. Em produção, a URL pública do servidor |
| `csrfToken` | vazio | Só na coleção Autenticação. Preenchida pelo `Obter token CSRF`. Uma coleção de assunto novo com escrita (POST, PATCH, DELETE) precisa da mesma variável |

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
| 400 | `DADOS_INVALIDOS` | Algum campo ou parâmetro não passou na validação. Veja `campos`, quando houver |
| 400 | `CORPO_INVALIDO` | O corpo não é um JSON válido |
| 400 | `FACULDADE_NAO_CORRESPONDE_AO_DOMINIO` | A faculdade selecionada não corresponde ao domínio do e-mail |
| 400 | `TOKEN_DE_VERIFICACAO_INVALIDO` | Token de confirmação desconhecido, já utilizado ou não pendente |
| 401 | `NAO_AUTENTICADO` | Rota exige login e não há sessão válida |
| 401 | `CREDENCIAIS_INVALIDAS` | Login com e-mail ou senha errados |
| 403 | `CSRF_INVALIDO` | Faltou o cabeçalho `X-XSRF-TOKEN`, ou ele não bate com o cookie |
| 403 | `ACESSO_NEGADO` | Logado, mas sem permissão sobre o recurso |
| 403 | `FACULDADE_NAO_VERIFICADA` | O filtro "só da minha faculdade" exige selo universitário confirmado |
| 404 | `NAO_ENCONTRADO` | Rota ou recurso inexistente |
| 405 | `METODO_NAO_PERMITIDO` | Método HTTP errado para a rota |
| 409 | `EMAIL_JA_CADASTRADO` | Cadastro com um e-mail que já tem conta |
| 409 | `EMAIL_INSTITUCIONAL_EM_USO` | E-mail institucional já associado a outra conta |
| 409 | `USUARIO_JA_VERIFICADO` | Perfil já tem verificação universitária ativa |
| 410 | `TOKEN_DE_VERIFICACAO_EXPIRADO` | Link de verificação universitária expirou |
| 422 | `CHAVE_PIX_OBRIGATORIA` | Viagem com divisão de custos anunciada por quem não tem chave Pix no perfil |
| 422 | `DOMINIO_INSTITUCIONAL_NAO_ACEITO` | O domínio do e-mail não está habilitado para verificação |
| 423 | `CONTA_BLOQUEADA` | 5 senhas erradas seguidas: login bloqueado por 15 minutos (RNF02) |
| 500 | `ERRO_INTERNO` | Erro inesperado. O detalhe fica só no log da API |

Código novo entra nesta tabela no mesmo PR que o cria.

## ➕ Rota nova? Documente no mesmo PR

Rota criada ou alterada só está pronta quando esta pasta também foi atualizada:

1. **Assunto que já tem pasta:** acrescente a rota no `.md` da pasta e a requisição na coleção dela.
2. **Assunto novo** (ex.: viagens): crie a pasta `viagens/` com um `README.md`, copiado do [`_modelo.md`](_modelo.md), e a coleção `viagens.postman_collection.json`. Acrescente a pasta na tabela do começo deste arquivo.
3. Para a coleção, o jeito mais fácil é montar as requisições no Insomnia ou no Postman e exportar como **Postman Collection v2.1**.
4. Os exemplos usam **dados fictícios**, nunca dados reais de ninguém (LGPD).
