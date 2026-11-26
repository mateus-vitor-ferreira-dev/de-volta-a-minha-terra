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

Devolve o perfil do usuário da sessão atual. Serve para o front saber se há alguém logado ao abrir o app e para preencher a tela Meu perfil. Traz WhatsApp e chave Pix porque quem lê é o próprio dono; para os outros, esses dados só aparecem depois da reserva (RN07).

| | |
|---|---|
| **Acesso** | autenticado |
| **Requisitos** | RF01, RF02, RN07 |
| **Corpo** | nenhum |

### Cabeçalhos

Nenhum. Cookies: `SESSION`.

### Respostas

**200 OK**

```json
{
  "id": 1,
  "nome": "Ana Souza",
  "email": "ana.souza@email.com",
  "fotoUrl": "https://exemplo.com/fotos/ana.jpg",
  "whatsapp": "35999991234",
  "curso": "Engenharia Ambiental",
  "cidadeNatal": { "id": 3149903, "nome": "Perdões", "uf": "MG" },
  "chavePix": "ana.souza@email.com",
  "tipoChavePix": "EMAIL",
  "consumoKmPorLitro": 12.5
}
```

Campo opcional que a pessoa ainda não preencheu vem como `null` (`fotoUrl`, `whatsapp`, `curso`, `cidadeNatal`, `cidadeEstudo`, `chavePix`, `tipoChavePix` e `consumoKmPorLitro`). `tipoChavePix` também vem `null` em chave gravada antes de o perfil pedir o tipo..

| Status | `codigo` | Quando |
|---|---|---|
| 401 | `NAO_AUTENTICADO` | sem sessão, sessão encerrada ou expirada |

### Exemplo com curl

```bash
curl -i -b cookies.txt http://localhost:8080/api/usuarios/eu
```

---

## PATCH `/api/usuarios/eu`

Edita o perfil do usuário da sessão atual: nome, foto, WhatsApp, curso, cidade natal e chave Pix. Devolve o perfil atualizado, no mesmo formato do `GET`.

**Para mudar e apagar campos** (no estilo do JSON Merge Patch):

- campo **ausente** do corpo não muda;
- campo com **`null` ou texto vazio** (`""`) apaga o valor guardado;
- o `nome` não pode ser apagado: `null` ou texto em branco devolvem 400.

| | |
|---|---|
| **Acesso** | autenticado |
| **Requisitos** | RF02, RN07 |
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
  "nome": "Ana Souza",
  "fotoUrl": "https://exemplo.com/fotos/ana.jpg",
  "whatsapp": "35999991234",
  "curso": "Engenharia Ambiental",
  "cidadeNatalId": 3149903,
  "chavePix": "ana.souza@email.com",
  "tipoChavePix": "EMAIL",
  "consumoKmPorLitro": 12.5
}
```

Todos os campos são opcionais: mande só os que mudaram ou o formulário inteiro.

| Campo | Tipo | Obrigatório | Regras |
|---|---|---|---|
| `nome` | texto | não | não pode ficar em branco; até 120 caracteres. Espaços em volta são removidos |
| `fotoUrl` | texto | não | link que começa com `http://` ou `https://`, até 500 caracteres. Só o link: não há envio de arquivo |
| `whatsapp` | texto | não | só dígitos, com DDD: de 10 a 13 dígitos (ex.: `35999991234` ou `5535999991234`), sem máscara, espaço ou `+` |
| `curso` | texto | não | texto livre, até 120 caracteres |
| `cidadeNatalId` | número | não | código do IBGE de uma cidade de `GET /api/cidades` |
| `chavePix` | texto | não | Até 140 caracteres, com ou sem máscara. É conferida pelo tipo e gravada no formato dos bancos: CPF e CNPJ só com dígitos (e dígitos verificadores válidos), celular como `+55DDD9XXXXXXXX`, e-mail e chave aleatória em minúsculas. Texto vazio apaga a chave e o tipo |
| `tipoChavePix` | texto | com `chavePix` | `CPF`, `CNPJ`, `EMAIL`, `TELEFONE` ou `ALEATORIA` |
| `cidadeEstudoId` | número | não | código IBGE da cidade onde a pessoa estuda; pode ser a mesma da natal. Com as duas, diferentes, o início mostra a [rota](../minha-rota/README.md) |
| `consumoKmPorLitro` | número | não | km por litro do carro na estrada, de 1 a 50, com até uma casa decimal (`12.5`). Preenche a calculadora do valor justo ao anunciar |

### Respostas

**200 OK**: o perfil atualizado, igual ao do `GET /api/usuarios/eu`.

**400 Bad Request**: um ou mais campos inválidos

```json
{
  "codigo": "DADOS_INVALIDOS",
  "mensagem": "Confira os campos destacados",
  "campos": {
    "nome": "Informe o nome",
    "whatsapp": "Informe o WhatsApp com DDD, só números"
  }
}
```

**400 Bad Request**: cidade natal que não existe

```json
{
  "codigo": "CIDADE_NAO_ENCONTRADA",
  "mensagem": "Cidade natal não encontrada. Escolha uma cidade da lista"
}
```

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | campo inválido; veja `campos`. Nada é gravado |
| 400 | `CIDADE_NAO_ENCONTRADA` | `cidadeNatalId` não é o código de uma cidade do IBGE. Nada é gravado |
| 400 | `CORPO_INVALIDO` | o corpo não é JSON |
| 401 | `NAO_AUTENTICADO` | sem sessão, sessão encerrada ou expirada |
| 403 | `CSRF_INVALIDO` | faltou o `X-XSRF-TOKEN` |

### Exemplo com curl

```bash
# apaga o curso e troca a cidade natal; os outros campos ficam como estão
curl -i -b cookies.txt -c cookies.txt \
  -X PATCH http://localhost:8080/api/usuarios/eu \
  -H "Content-Type: application/json" \
  -H "X-XSRF-TOKEN: $TOKEN" \
  -d '{"curso":"","cidadeNatalId":3138203}'
```

---

## DELETE `/api/usuarios/eu`

Exclui a conta de quem está logado. Não se desfaz, por isso pede a senha.

| | |
|---|---|
| **Acesso** | autenticado |
| **Corpo** | JSON |

### Cabeçalhos

| Cabeçalho | Valor | Obrigatório |
|---|---|---|
| `Content-Type` | `application/json` | sim |
| `X-XSRF-TOKEN` | `{{csrfToken}}` | sim |

Cookies: `SESSION` e `XSRF-TOKEN`.

### Corpo

```json
{ "senha": "senha-atual" }
```

### O que acontece

1. As viagens futuras que a pessoa ia dirigir são canceladas, com as reservas confirmadas delas.
2. As reservas futuras dela como passageira são canceladas e as vagas voltam para as viagens.
3. Nome, e-mail, WhatsApp, chave Pix, foto, curso e cidades são apagados. O nome vira "Conta excluída", e o e-mail vira um endereço inexistente, o que libera o original para uma conta nova.
4. Todas as sessões são encerradas, em todos os aparelhos.

A linha do usuário fica no banco: as viagens e reservas antigas continuam no histórico de quem viajou junto, sem dados pessoais.

### Respostas

**204 No Content**, e a sessão atual é encerrada.

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | senha faltando (`campos.senha`: "Digite sua senha para confirmar") ou errada ("Senha incorreta") |
| 401 | `NAO_AUTENTICADO` | sem sessão |
| 403 | `CSRF_INVALIDO` | sem o cabeçalho `X-XSRF-TOKEN` |

### Exemplo com curl

```bash
curl -i -b cookies.txt -X DELETE http://localhost:8080/api/usuarios/eu \
  -H "Content-Type: application/json" -H "X-XSRF-TOKEN: $TOKEN" -d '{"senha":"senha-atual"}'
```

