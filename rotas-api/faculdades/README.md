# Faculdades

Instituições de ensino superior do cadastro e-MEC e as cidades onde cada uma tem cursos presenciais. Elas são carregadas pela migration `V007__carregar_faculdades_emec.sql`, gerada por `backend/scripts/gerar-faculdades-emec.py` ([ADR 0004](../../docs/adr/0004-faculdades-do-emec-em-migration.md)). Código em `backend/src/main/kotlin/br/com/devoltaaminhaterra/faculdade/`.

---

## GET `/api/faculdades?cidadeId=&busca=`

Faculdades com curso presencial em atividade na cidade, ou sediadas nela. Vêm primeiro as que têm mais cursos ali. No máximo 50.

| | |
|---|---|
| **Acesso** | público |
| **Requisitos** | RF05, RF09 |
| **Corpo** | nenhum |

### Cabeçalhos

Nenhum.

### Parâmetros

| Parâmetro | Onde | Tipo | Obrigatório | Exemplo |
|---|---|---|---|---|
| `cidadeId` | consulta | número: código IBGE da cidade, o `id` de `GET /api/cidades` | sim | `3138203` |
| `busca` | consulta | texto, até 60 letras; filtra por nome ou sigla, sem diferenciar acento | não | `ufla` |

### Respostas

**200 OK**: lista vazia quando a cidade não tem faculdade

```json
[
  { "id": 592, "nome": "Universidade Federal de Lavras", "sigla": "UFLA" },
  { "id": 3372, "nome": "Centro Universitário de Lavras", "sigla": "UNILAVRAS" },
  { "id": 825, "nome": "Faculdade Presbiteriana Gammon", "sigla": "FAGAMMON" },
  { "id": 3754, "nome": "Faculdades Integradas Adventistas de Minas Gerais", "sigla": "FADMINAS" }
]
```

O `id` é o código da instituição no e-MEC. A `sigla` pode vir `null`.

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | sem `cidadeId`, ou `busca` com mais de 60 letras |

### Exemplo com curl

```bash
curl -i "http://localhost:8080/api/faculdades?cidadeId=3138203"
curl -i "http://localhost:8080/api/faculdades?cidadeId=3550308&busca=usp"
```
