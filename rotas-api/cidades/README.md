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

---

## GET `/api/cidades/distancia?origem=&destino=`

Distância de estrada **estimada** entre duas cidades, para a calculadora do valor justo do anúncio já começar preenchida.

| | |
|---|---|
| **Acesso** | autenticado |
| **Requisitos** | RF03 |
| **Corpo** | nenhum |

### Cabeçalhos

Nenhum. Cookie: `SESSION`.

### Parâmetros

| Parâmetro | Onde | Tipo | Obrigatório | Exemplo |
|---|---|---|---|---|
| `origem` | consulta | código IBGE da cidade | sim | `3138203` |
| `destino` | consulta | código IBGE da cidade | sim | `3106200` |

A conta não usa serviço de rotas: é a distância em linha reta entre as sedes dos municípios vezes 1,3, o quanto as estradas costumam desviar dela. Erra uns 10 a 20% em rotas com muita serra ou volta; por isso a tela mostra o número como estimativa e o motorista pode trocar. As coordenadas vêm da migration `V013__adicionar_coordenadas_em_cidades.sql`, gerada por `backend/scripts/gerar-coordenadas-cidades.py`.

### Respostas

**200 OK**

```json
{ "km": 242, "estimada": true }
```

`km` vem `null` quando falta a coordenada de uma das cidades; a tela deixa o motorista digitar. Mesma cidade na origem e no destino dá `0`.

| Status | `codigo` | Quando |
|---|---|---|
| 400 | `DADOS_INVALIDOS` | `origem` ou `destino` ausente ou não numérico |
| 401 | `NAO_AUTENTICADO` | sem sessão |
| 404 | `CIDADE_NAO_ENCONTRADA` | código que não é de um município |

### Exemplo com curl

```bash
curl -i -b cookies.txt "http://localhost:8080/api/cidades/distancia?origem=3138203&destino=3106200"
```
