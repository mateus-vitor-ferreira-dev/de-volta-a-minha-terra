# Reservas

Reserva de vagas numa viagem (RF07), confirmada na hora, sem aprovação do motorista (RN06), e os contatos para combinar a viagem (RF08). Gravadas pela migration `V010__criar_tabela_reservas.sql`. Código em `backend/src/main/kotlin/br/com/devoltaaminhaterra/reserva/`.

**Sem overbooking (RN05):** a reserva trava a viagem (`select ... for update`) antes de contar as vagas livres. Quem disputa a última vaga espera em fila; o primeiro reserva e o seguinte recebe `409 SEM_VAGAS`. Teste: `ReservaControllerTest`, com Postgres de verdade.

**Contatos (RF08, RN07):** WhatsApp e chave Pix só saem para quem participa da viagem, o passageiro da reserva e o motorista, e só enquanto a reserva está `CONFIRMADA`. Cancelada ou removida, os contatos voltam `null`. Nenhuma outra rota da API devolve esses dados.

---

## POST `/api/viagens/{viagemId}/reservas`

Reserva vagas na viagem para o usuário logado. A reserva já sai `CONFIRMADA`.

| | |
|---|---|
| **Acesso** | autenticado |
| **Requisitos** | RF07, RN05, RN06 |
| **Corpo** | JSON |

### Cabeçalhos

| Cabeçalho | Valor | Obrigatório |
|---|---|---|
| `Content-Type` | `application/json` | sim |
| `X-XSRF-TOKEN` | `{{csrfToken}}` | sim |

Cookies: `SESSION` e `XSRF-TOKEN`.

### Corpo

```json
{ "vagas": 2 }
```

| Campo | Tipo | Obrigatório | Regras |
|---|---|---|---|
| `vagas` | número | sim | de 1 a 6, e no máximo as vagas livres da viagem |

### Regras

- A viagem precisa estar `PUBLICADA`, ainda não ter partido e ser de uma conta ativa.
- O motorista não reserva a própria viagem.
- Um passageiro tem no máximo uma reserva confirmada por viagem. Para mudar a quantidade, ele cancela e reserva de novo (RF12).
- O passageiro precisa ter **WhatsApp** no perfil: é por ele que o motorista combina o ponto de encontro (RF08). Sem ele, a API responde 422 e o front leva ao perfil.

### Respostas

**201 Created**: a reserva, já com os contatos, no formato do [`GET /api/reservas/{id}`](#get-apireservasid).

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | `vagas` faltando, menor que 1 ou maior que 6. Veja `campos` |
| 401 | `NAO_AUTENTICADO` | sem sessão |
| 403 | `CSRF_INVALIDO` | sem o cabeçalho `X-XSRF-TOKEN` |
| 404 | `NAO_ENCONTRADO` | viagem inexistente |
| 409 | `SEM_VAGAS` | mais vagas do que as livres. A mensagem diz quantas restam: "Não há vagas suficientes: só resta 1" ou "…: a viagem lotou" |
| 409 | `RESERVA_EXISTENTE` | o passageiro já tem reserva confirmada nesta viagem |
| 409 | `VIAGEM_PROPRIA` | quem reserva é o motorista da viagem |
| 409 | `VIAGEM_INDISPONIVEL` | viagem cancelada, que já partiu ou de conta removida |
| 422 | `WHATSAPP_OBRIGATORIO` | o passageiro não tem WhatsApp no perfil |

Exemplo de 409:

```json
{
  "codigo": "SEM_VAGAS",
  "mensagem": "Não há vagas suficientes: a viagem lotou"
}
```

### Exemplo com curl

```bash
curl -i -b cookies.txt -c cookies.txt \
  -X POST http://localhost:8080/api/viagens/42/reservas \
  -H "Content-Type: application/json" \
  -H "X-XSRF-TOKEN: $TOKEN" \
  -d '{"vagas":2}'
```

---

## GET `/api/viagens/{viagemId}/reservas/minha`

A reserva confirmada do usuário logado nesta viagem. A tela de detalhes usa para mostrar "Você reservou 2 vagas" em vez do botão de reservar.

| | |
|---|---|
| **Acesso** | autenticado |
| **Requisitos** | RF07 |

### Respostas

**200 OK**: a reserva, no formato do [`GET /api/reservas/{id}`](#get-apireservasid).

**204 No Content**: o usuário não tem reserva confirmada nesta viagem (ou a viagem não existe).

| Status | `codigo` | Quando |
|---|---|---|
| 401 | `NAO_AUTENTICADO` | sem sessão |

### Exemplo com curl

```bash
curl -i -b cookies.txt http://localhost:8080/api/viagens/42/reservas/minha
```

---

## GET `/api/reservas/{id}`

A reserva, para o passageiro que reservou ou para o motorista da viagem. É a tela "Reserva confirmada" (wireframe 06).

| | |
|---|---|
| **Acesso** | participante: o passageiro dono ou o motorista da viagem |
| **Requisitos** | RF07, RF08, RN07 |

### Parâmetros

| Parâmetro | Onde | Tipo | Observação |
|---|---|---|---|
| `id` | caminho | número | id da reserva |

### Respostas

**200 OK**

```json
{
  "id": 77,
  "vagas": 2,
  "status": "CONFIRMADA",
  "valorTotalCentavos": 5000,
  "criadoEm": "2026-10-16T15:00:00Z",
  "passageiro": {
    "id": 9,
    "nome": "Bruno Lima",
    "fotoUrl": null,
    "whatsapp": "35988887777"
  },
  "contatoDoMotorista": {
    "whatsapp": "35999990000",
    "chavePix": "ana-pix-ficticia"
  },
  "viagem": {
    "id": 42,
    "origem": { "id": 3138203, "nome": "Lavras", "uf": "MG" },
    "destino": { "id": 3128105, "nome": "Guapé", "uf": "MG" },
    "partidaEm": "2026-10-16T20:00:00Z",
    "vagasTotal": 3,
    "vagasLivres": 1,
    "temDivisaoDeCustos": true,
    "precoCentavos": 2500,
    "status": "PUBLICADA",
    "motorista": {
      "id": 7,
      "nome": "Ana Souza",
      "fotoUrl": null,
      "curso": "Engenharia Agrícola",
      "cidadeNatal": { "id": 3128105, "nome": "Guapé", "uf": "MG" }
    }
  }
}
```

| Campo | Tipo | Observação |
|---|---|---|
| `status` | texto | `CONFIRMADA`; `CANCELADA` e `REMOVIDA` chegam com o RF12 |
| `valorTotalCentavos` | número | `vagas` × `viagem.precoCentavos`; `0` na carona gratuita |
| `passageiro.whatsapp` | texto ou `null` | só dígitos, com DDD, para o motorista chamar; `null` se a reserva não está confirmada |
| `contatoDoMotorista` | objeto ou `null` | `null` se a reserva não está confirmada |
| `contatoDoMotorista.whatsapp` | texto ou `null` | só dígitos, com DDD. O front monta `https://wa.me/55<número>` |
| `contatoDoMotorista.chavePix` | texto ou `null` | `null` na carona gratuita (RN01) |
| `viagem` | objeto | a viagem como no [`GET /api/viagens/{id}`](../viagens/README.md#get-apiviagensid), sem contatos |

| Status | `codigo` | Quando |
|---|---|---|
| 401 | `NAO_AUTENTICADO` | sem sessão |
| 404 | `NAO_ENCONTRADO` | reserva inexistente **ou de outra pessoa**: a API não revela quem reservou o quê |

### Exemplo com curl

```bash
curl -i -b cookies.txt http://localhost:8080/api/reservas/77
```

---

## GET `/api/viagens/{viagemId}/passageiros`

Os passageiros confirmados da viagem, na ordem em que reservaram, com o WhatsApp de cada um. A tela de detalhes mostra a lista ao motorista.

| | |
|---|---|
| **Acesso** | só o motorista da viagem |
| **Requisitos** | RF08, RN07 |

### Respostas

**200 OK**

```json
[
  {
    "reservaId": 77,
    "vagas": 2,
    "passageiro": { "id": 9, "nome": "Bruno Lima", "fotoUrl": null, "whatsapp": "35988887777" }
  }
]
```

Lista vazia quando ninguém reservou. Reservas canceladas ou removidas não entram.

| Status | `codigo` | Quando |
|---|---|---|
| 401 | `NAO_AUTENTICADO` | sem sessão |
| 404 | `NAO_ENCONTRADO` | viagem inexistente **ou de outro motorista** |

### Exemplo com curl

```bash
curl -i -b cookies.txt http://localhost:8080/api/viagens/42/passageiros
```
