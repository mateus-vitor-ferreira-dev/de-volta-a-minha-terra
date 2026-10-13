# Sessões

Login e logout. A sessão fica guardada no banco e é identificada pelo cookie `SESSION` ([ADR 0002](../../docs/adr/0002-sessao-em-vez-de-jwt.md)). Código em `backend/src/main/kotlin/br/com/devoltaaminhaterra/sessao/`.

---

## POST `/api/sessoes`

Login: confere e-mail e senha e abre a sessão.

| | |
|---|---|
| **Acesso** | público |
| **Requisitos** | RF01, RNF02 |
| **Corpo** | JSON |

### Cabeçalhos

| Cabeçalho | Valor | Obrigatório |
|---|---|---|
| `Content-Type` | `application/json` | sim |
| `X-XSRF-TOKEN` | `{{csrfToken}}` | sim |

Cookies: `XSRF-TOKEN`.

### Corpo

```json
{
  "email": "ana.souza@email.com",
  "senha": "senha-segura"
}
```

| Campo | Tipo | Obrigatório | Regras |
|---|---|---|---|
| `email` | texto | sim | sem diferenciar maiúsculas |
| `senha` | texto | sim | — |

### Respostas

**200 OK**

```json
{
  "id": 1,
  "nome": "Ana Souza",
  "email": "ana.souza@email.com"
}
```

```http
Set-Cookie: SESSION=YmU5MjE5MGUtN2ZjNC00Zjk5LWEyMjMtZGM3NjU4OTVhNTFl; Path=/; HttpOnly; SameSite=Lax
```

**401 Unauthorized**: e-mail inexistente e senha errada recebem **a mesma** resposta, para não revelar quem tem conta

```json
{
  "codigo": "CREDENCIAIS_INVALIDAS",
  "mensagem": "E-mail ou senha incorretos"
}
```

**423 Locked**: a 5ª senha errada seguida bloqueia o login da conta por 15 minutos, mesmo com a senha certa (RNF02)

```json
{
  "codigo": "CONTA_BLOQUEADA",
  "mensagem": "Muitas tentativas de login. Tente novamente em 15 min"
}
```

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | e-mail ou senha em branco |
| 401 | `CREDENCIAIS_INVALIDAS` | e-mail ou senha errados |
| 403 | `CSRF_INVALIDO` | faltou o `X-XSRF-TOKEN` |
| 423 | `CONTA_BLOQUEADA` | 5 senhas erradas seguidas; a mensagem diz quantos minutos faltam |

Um login certo zera a contagem de senhas erradas.

### Exemplo com curl

```bash
curl -i -b cookies.txt -c cookies.txt \
  -X POST http://localhost:8080/api/sessoes \
  -H "Content-Type: application/json" \
  -H "X-XSRF-TOKEN: $TOKEN" \
  -d '{"email":"ana.souza@email.com","senha":"senha-segura"}'
```

---

## DELETE `/api/sessoes/atual`

Logout: apaga a sessão no banco. O cookie `SESSION` antigo deixa de valer na hora.

| | |
|---|---|
| **Acesso** | autenticado |
| **Requisitos** | RF01 |
| **Corpo** | nenhum |

### Cabeçalhos

| Cabeçalho | Valor | Obrigatório |
|---|---|---|
| `X-XSRF-TOKEN` | `{{csrfToken}}` | sim |

Cookies: `SESSION` e `XSRF-TOKEN`.

### Respostas

**204 No Content**: sem corpo.

| Status | `codigo` | Quando |
|---|---|---|
| 401 | `NAO_AUTENTICADO` | não havia sessão |
| 403 | `CSRF_INVALIDO` | faltou o `X-XSRF-TOKEN` |

### Exemplo com curl

```bash
curl -i -b cookies.txt -c cookies.txt \
  -X DELETE http://localhost:8080/api/sessoes/atual \
  -H "X-XSRF-TOKEN: $TOKEN"
```
