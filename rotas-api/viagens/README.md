# Viagens

Viagens anunciadas pelos motoristas (RF03), gravadas pela migration `V009__criar_tabela_viagens.sql`. Vagas livres não são gravadas: saem das reservas. Código em `backend/src/main/kotlin/br/com/devoltaaminhaterra/viagem/`.

**Horário:** a API recebe `data` e `hora` no horário de Brasília, como a pessoa digitou, e devolve `partidaEm` em UTC (ISO 8601). Ex.: `"data": "2026-10-16", "hora": "17:00"` vira `"partidaEm": "2026-10-16T20:00:00Z"`.

---

## POST `/api/viagens`

Anuncia uma viagem única. O motorista é o usuário logado.

| | |
|---|---|
| **Acesso** | autenticado |
| **Requisitos** | RF03, RN02, RN04 |
| **Corpo** | JSON |

### Cabeçalhos

| Cabeçalho | Valor | Obrigatório |
|---|---|---|
| `Content-Type` | `application/json` | sim |
| `X-XSRF-TOKEN` | `{{csrfToken}}` | sim |

Cookies: `SESSION` e `XSRF-TOKEN`.

### Corpo

```json
{
  "origemCidadeId": 3138203,
  "destinoCidadeId": 3128105,
  "data": "2026-10-16",
  "hora": "17:00",
  "vagasTotal": 3,
  "temDivisaoDeCustos": true,
  "precoCentavos": 2500
}
```

| Campo | Tipo | Obrigatório | Regras |
|---|---|---|---|
| `origemCidadeId` | número | sim | código IBGE de uma cidade (veja [`cidades/`](../cidades/)) |
| `destinoCidadeId` | número | sim | código IBGE; diferente da origem |
| `data` | data `AAAA-MM-DD` | sim | horário de Brasília |
| `hora` | hora `HH:MM` | sim | horário de Brasília; data e hora juntas precisam estar no futuro |
| `vagasTotal` | número | sim | de 1 a 6 |
| `temDivisaoDeCustos` | booleano | sim | `false` = carona gratuita |
| `precoCentavos` | número | com divisão de custos | valor **por passageiro**, em centavos, de 1 a 100000 (R$ 1.000,00). Sem divisão de custos é ignorado e gravado como 0 |

Com divisão de custos, o motorista precisa ter **chave Pix** cadastrada no perfil, porque é por ela que os passageiros pagam (RN01). Sem a chave, a API responde 422 e o front leva ao perfil.

### Respostas

**201 Created**

```json
{
  "id": 42,
  "origem": { "id": 3138203, "nome": "Lavras", "uf": "MG" },
  "destino": { "id": 3128105, "nome": "Guapé", "uf": "MG" },
  "partidaEm": "2026-10-16T20:00:00Z",
  "vagasTotal": 3,
  "temDivisaoDeCustos": true,
  "precoCentavos": 2500
}
```

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | campo faltando ou inválido, cidade inexistente, origem igual ao destino, partida que já passou, valor ausente com divisão de custos. Veja `campos` |
| 400 | `CORPO_INVALIDO` | JSON inválido, ou data/hora fora do formato |
| 401 | `NAO_AUTENTICADO` | sem sessão |
| 403 | `CSRF_INVALIDO` | sem o cabeçalho `X-XSRF-TOKEN` |
| 422 | `CHAVE_PIX_OBRIGATORIA` | com divisão de custos, mas o motorista não tem chave Pix no perfil |

Exemplo de 400:

```json
{
  "codigo": "DADOS_INVALIDOS",
  "mensagem": "Confira os campos destacados",
  "campos": { "destinoCidadeId": "O destino precisa ser diferente da origem" }
}
```

### Exemplo com curl

```bash
curl -i -b cookies.txt -c cookies.txt \
  -X POST http://localhost:8080/api/viagens \
  -H "Content-Type: application/json" \
  -H "X-XSRF-TOKEN: $TOKEN" \
  -d '{"origemCidadeId":3138203,"destinoCidadeId":3128105,"data":"2026-10-16","hora":"17:00","vagasTotal":3,"temDivisaoDeCustos":true,"precoCentavos":2500}'
```

---

## GET `/api/viagens/minhas`

As viagens publicadas pelo usuário logado que ainda não partiram, da mais próxima à mais distante ("Minhas viagens").

| | |
|---|---|
| **Acesso** | autenticado |
| **Requisitos** | RF03 |
| **Corpo** | nenhum |

### Cabeçalhos

Nenhum. Cookie: `SESSION`.

### Respostas

**200 OK**: lista vazia quando não há viagens futuras. Cada item tem o mesmo formato da resposta do `POST`.

```json
[
  {
    "id": 42,
    "origem": { "id": 3138203, "nome": "Lavras", "uf": "MG" },
    "destino": { "id": 3128105, "nome": "Guapé", "uf": "MG" },
    "partidaEm": "2026-10-16T20:00:00Z",
    "vagasTotal": 3,
    "temDivisaoDeCustos": true,
    "precoCentavos": 2500
  }
]
```

| Status | `codigo` | Quando |
|---|---|---|
| 401 | `NAO_AUTENTICADO` | sem sessão |

### Exemplo com curl

```bash
curl -i -b cookies.txt http://localhost:8080/api/viagens/minhas
```

---

## GET `/api/viagens/{id}`

Resumo de uma viagem: rota, partida, vagas e valor. **Não** traz WhatsApp nem Pix do motorista (RN07). Os detalhes completos (motorista, vagas restantes) chegam com o RF06.

| | |
|---|---|
| **Acesso** | público |
| **Requisitos** | RF03, RN07 |
| **Corpo** | nenhum |

### Parâmetros

| Parâmetro | Onde | Tipo | Obrigatório | Exemplo |
|---|---|---|---|---|
| `id` | caminho | número | sim | `42` |

### Respostas

**200 OK**: o mesmo formato da resposta do `POST`.

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | `id` não é um número |
| 404 | `NAO_ENCONTRADO` | viagem inexistente |

### Exemplo com curl

```bash
curl -i http://localhost:8080/api/viagens/42
```
