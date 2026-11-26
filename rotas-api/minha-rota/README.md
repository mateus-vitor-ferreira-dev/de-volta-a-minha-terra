# Minha rota

As caronas da rota de quem está logado, para abrir o app e já ver "sexta para casa, domingo de volta". A rota é a cidade natal e a cidade onde a pessoa estuda, as duas no perfil (`cidadeNatalId` e `cidadeEstudoId` no [`PATCH /api/usuarios/eu`](../autenticacao/usuarios.md)). Código em `backend/src/main/kotlin/br/com/devoltaaminhaterra/rota/`.

---

## GET `/api/minha-rota/viagens`

As próximas viagens com vaga nos dois sentidos da rota, nos próximos 30 dias, até 5 por sentido, da partida mais próxima à mais distante. As viagens da própria pessoa ficam de fora, porque estão em "Minhas viagens".

| | |
|---|---|
| **Acesso** | autenticado |

### Respostas

**200 OK**

```json
{
  "cidadeNatal": { "id": 3128105, "nome": "Guapé", "uf": "MG" },
  "cidadeEstudo": { "id": 3138203, "nome": "Lavras", "uf": "MG" },
  "paraCasa": [
    {
      "id": 42,
      "origem": { "id": 3138203, "nome": "Lavras", "uf": "MG" },
      "destino": { "id": 3128105, "nome": "Guapé", "uf": "MG" },
      "partidaEm": "2026-10-23T20:00:00Z",
      "vagasLivres": 1,
      "temDivisaoDeCustos": true,
      "precoCentavos": 2500,
      "pontoDeEncontro": "Portaria principal da UFLA",
      "nomeDoMotorista": "Ana Souza",
      "cursoDoMotorista": "Agronomia",
      "cidadeNatalDoMotorista": { "id": 3128105, "nome": "Guapé", "uf": "MG" },
      "motoristaId": 7
    }
  ],
  "deVolta": []
}
```

| Campo | Observação |
|---|---|
| `paraCasa` | da cidade onde estuda para a natal |
| `deVolta` | da cidade natal para a cidade onde estuda |
| viagens | no formato da [busca](../viagens/README.md#get-apiviagens) |

Sem as duas cidades no perfil, a resposta continua 200, com a cidade que faltar `null` e as duas listas vazias: o início convida a cadastrar a rota.

| Status | `codigo` | Quando |
|---|---|---|
| 401 | `NAO_AUTENTICADO` | sem sessão |

### Exemplo com curl

```bash
curl -i -b cookies.txt http://localhost:8080/api/minha-rota/viagens
```
