# CSRF

Token contra *cross-site request forgery*. Toda requisição que altera algo (`POST`, `PATCH`, `PUT`, `DELETE`) precisa mandar o token no cabeçalho `X-XSRF-TOKEN`, **inclusive cadastro e login**. Código em `backend/src/main/kotlin/br/com/devoltaaminhaterra/compartilhado/config/`.

---

## GET `/api/csrf`

Grava o cookie `XSRF-TOKEN` e devolve o mesmo valor no corpo.

| | |
|---|---|
| **Acesso** | público |
| **Requisitos** | RNF02 |
| **Corpo** | nenhum |

### Cabeçalhos

Nenhum.

### Respostas

**200 OK**

```json
{
  "nomeDoCabecalho": "X-XSRF-TOKEN",
  "token": "ca42a996-aa35-4f3f-b183-4b15419668c6"
}
```

Junto vem o cookie (sem `HttpOnly`, para o front conseguir ler):

```http
Set-Cookie: XSRF-TOKEN=ca42a996-aa35-4f3f-b183-4b15419668c6; Path=/
```

Na coleção, esta requisição grava o `token` na variável `{{csrfToken}}`, usada no cabeçalho das demais.

**No front:** não precisa ler o corpo. Chame a rota uma vez ao abrir o app e, em cada requisição de escrita, leia o cookie `XSRF-TOKEN` e mande o valor no cabeçalho `X-XSRF-TOKEN`. O token continua válido depois do login e do logout; só chame a rota de novo se o cookie sumir.

### Exemplo com curl

```bash
TOKEN=$(curl -s -c cookies.txt http://localhost:8080/api/csrf | jq -r .token)
```
