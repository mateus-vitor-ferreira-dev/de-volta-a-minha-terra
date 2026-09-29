# <Recurso>

<!--
Molde para documentar as rotas de um recurso. Copie para <recurso>.md (ex.: viagens.md),
apague estes comentários e repita o bloco "## MÉTODO /api/..." para cada rota.
Exemplos sempre com dados fictícios.
-->

Uma frase sobre o recurso. Código em `backend/src/main/kotlin/br/com/devoltaaminhaterra/<pacote>/`.

---

## MÉTODO `/api/<rota>`

O que a rota faz, em uma frase.

| | |
|---|---|
| **Acesso** | público · autenticado · dono · participante |
| **Requisitos** | RFxx, RNxx |
| **Corpo** | JSON · nenhum |

### Cabeçalhos

| Cabeçalho | Valor | Obrigatório |
|---|---|---|
| `Content-Type` | `application/json` | se tiver corpo |
| `X-XSRF-TOKEN` | `{{csrfToken}}` | em POST, PATCH, PUT e DELETE |

Cookies: `SESSION` se a rota exige login; `XSRF-TOKEN` junto com o cabeçalho `X-XSRF-TOKEN`.

### Parâmetros

<!-- Apague a seção se a rota não tem parâmetros de caminho ou de consulta. -->

| Parâmetro | Onde | Tipo | Obrigatório | Exemplo |
|---|---|---|---|---|
| `id` | caminho | número | sim | `42` |
| `data` | consulta | data `AAAA-MM-DD` | não | `2026-10-03` |

### Corpo

```json
{
  "campo": "valor de exemplo"
}
```

| Campo | Tipo | Obrigatório | Regras |
|---|---|---|---|
| `campo` | texto | sim | até 120 caracteres |

### Respostas

**200 OK** (ou 201 Created, 204 No Content)

```json
{
  "id": 1
}
```

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | ... |
| 401 | `NAO_AUTENTICADO` | sem sessão |

### Exemplo com curl

```bash
curl -i -b cookies.txt -c cookies.txt \
  -X MÉTODO http://localhost:8080/api/<rota> \
  -H "Content-Type: application/json" \
  -H "X-XSRF-TOKEN: $TOKEN" \
  -d '{"campo":"valor de exemplo"}'
```
