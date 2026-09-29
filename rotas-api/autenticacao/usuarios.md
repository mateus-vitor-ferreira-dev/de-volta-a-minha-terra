# Usuários

Conta de quem usa a plataforma. Motorista e passageiro são papéis do mesmo usuário. Código em `backend/src/main/kotlin/br/com/devoltaaminhaterra/usuario/`.

---

## POST `/api/usuarios`

Cadastra a conta e **já deixa o usuário logado**: a resposta traz o cookie `SESSION`.

| | |
|---|---|
| **Acesso** | público |
| **Requisitos** | RF01, RNF01, RNF02 |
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
  "nome": "Ana Souza",
  "email": "ana.souza@email.com",
  "senha": "senha-segura",
  "aceitouTermos": true
}
```

| Campo | Tipo | Obrigatório | Regras |
|---|---|---|---|
| `nome` | texto | sim | não pode ficar em branco; até 120 caracteres |
| `email` | texto | sim | e-mail válido, até 254 caracteres; qualquer domínio. É guardado em minúsculas |
| `senha` | texto | sim | de 8 a 72 caracteres. Guardada só como hash BCrypt |
| `aceitouTermos` | booleano | sim | precisa ser `true` (termos de uso e política de privacidade, RNF01) |

### Respostas

**201 Created**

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

**400 Bad Request**: um ou mais campos inválidos

```json
{
  "codigo": "DADOS_INVALIDOS",
  "mensagem": "Confira os campos destacados",
  "campos": {
    "email": "E-mail inválido",
    "senha": "A senha precisa ter de 8 a 72 caracteres",
    "aceitouTermos": "É preciso aceitar os termos de uso e a política de privacidade"
  }
}
```

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | campo inválido; veja `campos` |
| 400 | `CORPO_INVALIDO` | o corpo não é JSON |
| 403 | `CSRF_INVALIDO` | faltou o `X-XSRF-TOKEN` |
| 409 | `EMAIL_JA_CADASTRADO` | já existe conta com o e-mail, sem diferenciar maiúsculas |

### Exemplo com curl

```bash
curl -i -b cookies.txt -c cookies.txt \
  -X POST http://localhost:8080/api/usuarios \
  -H "Content-Type: application/json" \
  -H "X-XSRF-TOKEN: $TOKEN" \
  -d '{"nome":"Ana Souza","email":"ana.souza@email.com","senha":"senha-segura","aceitouTermos":true}'
```

---

## GET `/api/usuarios/eu`

Devolve o usuário da sessão atual. Serve para o front saber se há alguém logado ao abrir o app. O perfil completo (foto, WhatsApp, Pix, rota) entra com o RF02.

| | |
|---|---|
| **Acesso** | autenticado |
| **Requisitos** | RF01, RF02 |
| **Corpo** | nenhum |

### Cabeçalhos

Nenhum. Cookies: `SESSION`.

### Respostas

**200 OK**

```json
{
  "id": 1,
  "nome": "Ana Souza",
  "email": "ana.souza@email.com"
}
```

| Status | `codigo` | Quando |
|---|---|---|
| 401 | `NAO_AUTENTICADO` | sem sessão, sessão encerrada ou expirada |

### Exemplo com curl

```bash
curl -i -b cookies.txt http://localhost:8080/api/usuarios/eu
```
