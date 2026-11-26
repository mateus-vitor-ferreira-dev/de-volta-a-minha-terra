# Viagens

> Cancelar a viagem (`POST /api/viagens/{id}/cancelamento`) fica junto dos outros cancelamentos, em [`reservas/`](../reservas/README.md#cancelamentos).

Viagens anunciadas pelos motoristas (RF03) e a busca por rota e data (RF05), gravadas pela migration `V009__criar_tabela_viagens.sql`. Vagas livres não são gravadas: saem das reservas. Código em `backend/src/main/kotlin/br/com/devoltaaminhaterra/viagem/`.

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
  "precoCentavos": 2500,
  "pontoDeEncontro": "Portaria principal da UFLA"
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
| `pontoDeEncontro` | texto | sim | onde o motorista pega os passageiros, até 200 caracteres; espaços em volta são removidos. **É público** (aparece nos detalhes da viagem), então o front pede um lugar público, nunca o endereço de casa |

O motorista precisa ter **WhatsApp** no perfil, porque é por ele que os passageiros combinam a viagem depois de reservar (RF08). Com divisão de custos, precisa também da **chave Pix**, porque é por ela que os passageiros pagam (RN01). Sem um ou outro, a API responde 422 e o front leva ao perfil.

### Respostas

**201 Created**: a viagem publicada, no formato do [`GET /api/viagens/{id}`](#get-apiviagensid) (campos explicados lá).

```json
{
  "id": 42,
  "origem": { "id": 3138203, "nome": "Lavras", "uf": "MG" },
  "destino": { "id": 3128105, "nome": "Guapé", "uf": "MG" },
  "partidaEm": "2026-10-16T20:00:00Z",
  "vagasTotal": 3,
  "vagasLivres": 3,
  "temDivisaoDeCustos": true,
  "precoCentavos": 2500,
  "pontoDeEncontro": "Portaria principal da UFLA",
  "status": "PUBLICADA",
  "motorista": {
    "id": 7,
    "nome": "Ana Souza",
    "fotoUrl": null,
    "curso": "Engenharia Agrícola",
    "cidadeNatal": { "id": 3128105, "nome": "Guapé", "uf": "MG" }
  }
}
```

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | campo faltando ou inválido, cidade inexistente, origem igual ao destino, partida que já passou, valor ausente com divisão de custos. Veja `campos` |
| 400 | `CORPO_INVALIDO` | JSON inválido, ou data/hora fora do formato |
| 401 | `NAO_AUTENTICADO` | sem sessão |
| 403 | `CSRF_INVALIDO` | sem o cabeçalho `X-XSRF-TOKEN` |
| 422 | `CHAVE_PIX_OBRIGATORIA` | com divisão de custos, mas o motorista não tem chave Pix no perfil |
| 422 | `WHATSAPP_OBRIGATORIO` | o motorista não tem WhatsApp no perfil |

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
  -d '{"origemCidadeId":3138203,"destinoCidadeId":3128105,"data":"2026-10-16","hora":"17:00","vagasTotal":3,"temDivisaoDeCustos":true,"precoCentavos":2500,"pontoDeEncontro":"Portaria principal da UFLA"}'
```

---

## GET `/api/viagens`

Busca viagens por rota e data. Se não houver viagem com vaga na data pedida, traz as da mesma rota de **até 2 dias antes e 2 dias depois** (as datas próximas), em vez de uma lista vazia.

| | |
|---|---|
| **Acesso** | público (quem chega pelo link do grupo procura antes de ter conta) |
| **Requisitos** | RF05, RN07 |
| **Corpo** | nenhum |

### Parâmetros

| Parâmetro | Onde | Tipo | Obrigatório | Exemplo |
|---|---|---|---|---|
| `origem` | query | número | sim | `3138203` (código IBGE, veja [`cidades/`](../cidades/)) |
| `destino` | query | número | sim | `3128105`; diferente da origem |
| `data` | query | data `AAAA-MM-DD` | sim | `2026-10-16`, no horário de Brasília |
| `soDaMinhaFaculdade` | query | booleano | não | `true`; exige sessão e verificação universitária confirmada |

### Regras

- Só entram viagens `PUBLICADA`, com vaga livre e que ainda não partiram, da rota exata (o sentido contrário é outra rota).
- O dia é o dia **de Brasília**: uma viagem às 23h do dia 16 (`2026-10-17T02:00:00Z`) é do dia 16.
- `noDia`: as viagens da data pedida, por horário.
- `datasProximas`: só quando `noDia` vem vazia; as viagens de 2 dias antes até 2 dias depois, excluindo a data solicitada, por data e horário, sem as que já partiram. Com viagem no dia, vem vazia.
- As duas vazias: nenhuma viagem encontrada.
- `soDaMinhaFaculdade=true`: exige passageiro logado e verificado; limita tanto `noDia` quanto `datasProximas` a motoristas verificados no mesmo domínio institucional. O padrão é `false`.
- Vagas livres = vagas totais menos as reservas confirmadas. Enquanto a reserva (RF07) não existe, são as vagas totais.
- Do motorista, só o que já é público nos detalhes: nome, curso, cidade natal e selo universitário confirmado. **Nunca** WhatsApp, Pix ou e-mail (RN07).

### Respostas

**200 OK**: com viagem no dia.

```json
{
  "origem": { "id": 3138203, "nome": "Lavras", "uf": "MG" },
  "destino": { "id": 3128105, "nome": "Guapé", "uf": "MG" },
  "data": "2026-10-16",
  "soDaMinhaFaculdade": false,
  "noDia": [
    {
      "id": 42,
      "origem": { "id": 3138203, "nome": "Lavras", "uf": "MG" },
      "destino": { "id": 3128105, "nome": "Guapé", "uf": "MG" },
      "partidaEm": "2026-10-16T20:00:00Z",
      "vagasLivres": 3,
      "temDivisaoDeCustos": true,
      "precoCentavos": 2500,
      "pontoDeEncontro": "Portaria principal da UFLA",
      "nomeDoMotorista": "Ana Souza",
      "cursoDoMotorista": "Agronomia",
      "cidadeNatalDoMotorista": { "id": 3128105, "nome": "Guapé", "uf": "MG" },
      "verificacaoUniversitariaDoMotorista": null,
      "motoristaId": 7
    }
  ],
  "datasProximas": []
}
```

**200 OK**: sem viagem no dia, com viagem nas datas próximas.

```json
{
  "origem": { "id": 3138203, "nome": "Lavras", "uf": "MG" },
  "destino": { "id": 3128105, "nome": "Guapé", "uf": "MG" },
  "data": "2026-10-16",
  "soDaMinhaFaculdade": false,
  "noDia": [],
  "datasProximas": [
    {
      "id": 41,
      "origem": { "id": 3138203, "nome": "Lavras", "uf": "MG" },
      "destino": { "id": 3128105, "nome": "Guapé", "uf": "MG" },
      "partidaEm": "2026-10-15T20:00:00Z",
      "vagasLivres": 2,
      "temDivisaoDeCustos": false,
      "precoCentavos": 0,
      "pontoDeEncontro": "Rodoviária de Lavras",
      "nomeDoMotorista": "Bruno Lima",
      "cursoDoMotorista": null,
      "cidadeNatalDoMotorista": null,
      "verificacaoUniversitariaDoMotorista": {
        "faculdadeId": 592,
        "faculdadeNome": "Universidade Federal de Lavras",
        "faculdadeSigla": "UFLA",
        "curso": "Agronomia"
      },
      "motoristaId": 9
    }
  ]
}
```

| Campo | Observação |
|---|---|
| `origem`, `destino` | as cidades da busca; vêm mesmo sem nenhuma viagem, para a tela mostrar a rota |
| `data` | a data pedida |
| `noDia[]`, `datasProximas[]` | `partidaEm` em UTC; `precoCentavos` por passageiro (0 = carona gratuita) |
| `pontoDeEncontro` | `null` nas viagens anunciadas antes de o campo existir |
| `cursoDoMotorista`, `cidadeNatalDoMotorista` | `null` quando o motorista não preencheu no perfil. Servem para escolher por afinidade sem abrir cada viagem |
| `verificacaoUniversitariaDoMotorista` | selo público do motorista, ou `null` quando não confirmou um e-mail institucional |
| `motoristaId` | para o front não oferecer a própria viagem a quem a anunciou |

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | parâmetro faltando, cidade inexistente, origem igual ao destino ou data fora do formato. Veja `campos` (`origem`, `destino`, `data`) |
| 401 | `NAO_AUTENTICADO` | `soDaMinhaFaculdade=true` sem sessão |
| 403 | `FACULDADE_NAO_VERIFICADA` | `soDaMinhaFaculdade=true` sem verificação universitária confirmada |

Exemplo de 400:

```json
{
  "codigo": "DADOS_INVALIDOS",
  "mensagem": "Confira os campos destacados",
  "campos": {
    "destino": "O destino precisa ser diferente da origem",
    "data": "Data inválida. Use o formato AAAA-MM-DD"
  }
}
```

### Exemplo com curl

```bash
curl -i "http://localhost:8080/api/viagens?origem=3138203&destino=3128105&data=2026-10-16"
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
    "vagasLivres": 3,
    "temDivisaoDeCustos": true,
    "precoCentavos": 2500,
    "pontoDeEncontro": "Portaria principal da UFLA",
    "status": "PUBLICADA",
    "motorista": {
      "id": 7,
      "nome": "Ana Souza",
      "fotoUrl": null,
      "curso": "Engenharia Agrícola",
      "cidadeNatal": { "id": 3128105, "nome": "Guapé", "uf": "MG" }
    }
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

Detalhes de uma viagem (RF06): rota, partida, vagas livres, valor e quem leva. É o que a tela de detalhes mostra e o que abre o link compartilhado no WhatsApp (RF18), por isso é público. **Nunca** traz e-mail, WhatsApp nem Pix do motorista (RN07): esses só aparecem para quem tem reserva confirmada.

| | |
|---|---|
| **Acesso** | público |
| **Requisitos** | RF06, RF18, RN07 |
| **Corpo** | nenhum |

### Parâmetros

| Parâmetro | Onde | Tipo | Obrigatório | Exemplo |
|---|---|---|---|---|
| `id` | caminho | número | sim | `42` |

### Respostas

**200 OK**

```json
{
  "id": 42,
  "origem": { "id": 3138203, "nome": "Lavras", "uf": "MG" },
  "destino": { "id": 3128105, "nome": "Guapé", "uf": "MG" },
  "partidaEm": "2026-10-16T20:00:00Z",
  "vagasTotal": 3,
  "vagasLivres": 3,
  "temDivisaoDeCustos": true,
  "precoCentavos": 2500,
  "pontoDeEncontro": "Portaria principal da UFLA",
  "status": "PUBLICADA",
  "motorista": {
    "id": 7,
    "nome": "Ana Souza",
    "fotoUrl": "https://exemplo.com/ana.jpg",
    "curso": "Engenharia Agrícola",
    "cidadeNatal": { "id": 3128105, "nome": "Guapé", "uf": "MG" }
  }
}
```

| Campo | Tipo | Observação |
|---|---|---|
| `vagasLivres` | número | calculado, nunca gravado: `vagasTotal` menos as vagas das reservas confirmadas (veja [`reservas/`](../reservas/)). `0` = lotada |
| `pontoDeEncontro` | texto ou `null` | onde o motorista pega os passageiros; `null` só nas viagens anunciadas antes do campo existir |
| `status` | texto | `PUBLICADA`, `CANCELADA` ou `CONCLUIDA` |
| `motorista.fotoUrl`, `motorista.curso`, `motorista.cidadeNatal` | texto / objeto ou `null` | `null` quando o motorista não preencheu no perfil; a tela omite o campo |

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | `id` não é um número |
| 404 | `NAO_ENCONTRADO` | viagem inexistente |

### Exemplo com curl

```bash
curl -i http://localhost:8080/api/viagens/42
```

---

## GET `/api/divisao-de-custos`

O valor justo por passageiro e a conta aberta: o custo do trajeto (combustível e pedágios) dividido por todos no carro, **motorista incluído**.

```
(distância ÷ consumo × preço do litro + pedágios) ÷ (vagas + 1)
```

Tudo em centavos, arredondado ao centavo mais próximo (meio centavo sobe). O front faz a mesma conta enquanto a pessoa digita (`frontend/src/features/viagens/divisao-de-custos.ts`); as duas têm os mesmos casos de teste.

| | |
|---|---|
| **Acesso** | autenticado |

### Parâmetros

| Parâmetro | Tipo | Obrigatório | Regras |
|---|---|---|---|
| `distanciaKm` | inteiro | sim | de 1 a 5.000 |
| `consumo` | número | sim | km/l, de 1 a 50 |
| `precoCombustivelCentavos` | inteiro | sim | preço do litro, de 100 a 2.000 (R$ 1,00 a R$ 20,00) |
| `pedagiosCentavos` | inteiro | não | total do trajeto, de 0 a 100.000; sem ele, conta zero |
| `vagas` | inteiro | sim | de 1 a 6 |

### Respostas

**200 OK** para `distanciaKm=300&consumo=12.5&precoCombustivelCentavos=629&pedagiosCentavos=2000&vagas=3`:

```json
{
  "litros": 24.0,
  "combustivelCentavos": 15096,
  "pedagiosCentavos": 2000,
  "totalCentavos": 17096,
  "pessoas": 4,
  "valorPorPessoaCentavos": 4274
}
```

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | parâmetro faltando ou fora da faixa. Veja `campos` |
| 401 | `NAO_AUTENTICADO` | sem sessão |

Na tela de anunciar, um valor por passageiro acima do sugerido mostra um aviso, e o primeiro "Publicar" só avisa de novo. O segundo publica: a API não recusa o valor, porque a decisão é do motorista.

### Exemplo com curl

```bash
curl -i -b cookies.txt "http://localhost:8080/api/divisao-de-custos?distanciaKm=300&consumo=12.5&precoCombustivelCentavos=629&pedagiosCentavos=2000&vagas=3"
```
