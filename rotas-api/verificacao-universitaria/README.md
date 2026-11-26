# Verificação universitária

Solicitação por e-mail institucional, confirmação por link de uso único e selo público de estudante
(RF09). O estado fica nas tabelas `dominios_institucionais` e `verificacoes_universitarias`,
criadas pelas migrations V015, V016 e V018. A equipe cadastrou os domínios `ufla.br` e `usp.br`; as
demais faculdades do e-MEC também podem ser verificadas, pela regra descrita abaixo.

O token tem validade de 24 horas e é armazenado somente como hash. A confirmação não exige sessão:
o link enviado ao e-mail é a prova de acesso à caixa institucional.

## GET `/api/verificacoes-universitarias/faculdades`

Pública. Sem `busca`, sugere as faculdades com domínio cadastrado pela equipe. Com `?busca=` (até 60
letras), procura pelo nome ou pela sigla entre todas as faculdades do e-MEC, sem diferenciar acento,
e devolve até 50.

```json
[
  { "id": 592, "nome": "Universidade Federal de Lavras", "sigla": "UFLA" }
]
```

## POST `/api/verificacoes-universitarias`

Solicita confirmação. Exige sessão e CSRF.

```json
{
  "emailInstitucional": "aluna@ufla.br",
  "faculdadeId": 592,
  "curso": "Agronomia"
}
```

Regra do domínio do e-mail:

- **Domínio cadastrado, inclusive subdomínio** (`estudante.ufla.br` vale como `ufla.br`): precisa
  corresponder à faculdade escolhida (`FACULDADE_NAO_CORRESPONDE_AO_DOMINIO`).
- **Faculdade com domínio cadastrado pela equipe:** só os domínios dela valem.
- **Demais faculdades:** vale qualquer domínio `.br` que não seja de provedor de e-mail pessoal (BOL,
  UOL, Terra, Yahoo, Hotmail…); senão, `DOMINIO_INSTITUCIONAL_NAO_ACEITO`. Na confirmação, o domínio
  fica ligado à faculdade, e os próximos e-mails dele só valem para ela.

Se válido, a API grava a solicitação pendente e coloca o e-mail na fila de saída.

**202 Accepted**

```json
{
  "mensagem": "Enviamos um link de confirmação para seu e-mail institucional. O link expira em 24 horas."
}
```

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | e-mail, faculdade ou curso inválidos |
| 401 | `NAO_AUTENTICADO` | sem sessão |
| 409 | `EMAIL_INSTITUCIONAL_EM_USO` | e-mail já associado a outra conta |
| 409 | `USUARIO_JA_VERIFICADO` | perfil já verificado |
| 422 | `DOMINIO_INSTITUCIONAL_NAO_ACEITO` | domínio não habilitado |
| 400 | `FACULDADE_NAO_CORRESPONDE_AO_DOMINIO` | faculdade não corresponde ao e-mail |

O envio usa o agendador de e-mails existente e o `JavaMailSender` do Spring. Para usar o SMTP do
Resend em produção, configure `SPRING_MAIL_HOST=smtp.resend.com`, `SPRING_MAIL_PORT=587`,
`SPRING_MAIL_USERNAME=resend`, `SPRING_MAIL_PASSWORD` com a API key, `SPRING_MAIL_PROPERTIES_MAIL_SMTP_AUTH=true`,
`SPRING_MAIL_PROPERTIES_MAIL_SMTP_STARTTLS_ENABLE=true` e `EMAIL_REMETENTE` com um remetente
verificado no Resend. Não grave a API key no repositório.

## POST `/api/verificacoes-universitarias/confirmacao`

Confirma o token recebido por e-mail. Pública, com proteção CSRF.

```json
{ "token": "token-do-link" }
```

**200 OK**

```json
{
  "faculdadeId": 592,
  "faculdadeNome": "Universidade Federal de Lavras",
  "faculdadeSigla": "UFLA",
  "curso": "Agronomia"
}
```

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `TOKEN_DE_VERIFICACAO_INVALIDO` | token desconhecido, reutilizado ou solicitação não pendente |
| 410 | `TOKEN_DE_VERIFICACAO_EXPIRADO` | mais de 24 horas desde a solicitação |

Após a confirmação, o selo aparece no perfil, nos anúncios e nas reservas. A busca
[`GET /api/viagens`](../viagens/README.md#get-apiviagens) aceita `soDaMinhaFaculdade=true` para
restringir resultados a motoristas verificados no mesmo domínio institucional do passageiro.
