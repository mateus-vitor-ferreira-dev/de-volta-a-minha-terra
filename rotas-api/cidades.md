# Cidades

Os 5.571 municípios do IBGE, carregados pela migration `V004__carregar_cidades_ibge.sql` (gerada por `backend/scripts/gerar-cidades-ibge.py`). Origem, destino, cidade natal e cidade de estudo apontam para cá. Código em `backend/src/main/kotlin/br/com/devoltaaminhaterra/cidade/`.

---

## GET `/api/cidades?busca=`

Autocompletar: devolve até 10 cidades cujo nome contém o trecho digitado.

| | |
|---|---|
| **Acesso** | público |
| **Requisitos** | RF03, RF05, RF10 |
| **Corpo** | nenhum |

### Cabeçalhos

Nenhum.

### Parâmetros

| Parâmetro | Onde | Tipo | Obrigatório | Exemplo |
|---|---|---|---|---|
| `busca` | consulta | texto, de 2 a 60 letras | sim | `lav` |

A busca não diferencia acento, maiúscula, hífen nem apóstrofo: `perdoes` acha Perdões e `alta floresta doeste` acha Alta Floresta D'Oeste.

A ordem dos resultados:

1. o nome exato;
2. os nomes que começam com o trecho;
3. os nomes com uma palavra que começa com o trecho (`belo` acha Campo Belo);
4. o resto.

Dentro de cada grupo, os nomes mais curtos vêm primeiro.

### Respostas

**200 OK**: lista vazia quando nada combina

```json
[
  { "id": 3138203, "nome": "Lavras", "uf": "MG" },
  { "id": 3526506, "nome": "Lavínia", "uf": "SP" },
  { "id": 3526605, "nome": "Lavrinhas", "uf": "SP" }
]
```

O `id` é o código do município no IBGE (7 dígitos). É ele que vai nos campos de cidade das outras rotas.

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | `busca` ausente, com menos de 2 ou mais de 60 letras |

### Exemplo com curl

```bash
curl -i "http://localhost:8080/api/cidades?busca=lav"
```
