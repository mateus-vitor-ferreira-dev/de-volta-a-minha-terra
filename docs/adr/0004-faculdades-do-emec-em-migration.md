# 0004 — Faculdades do e-MEC carregadas por migration

- **Data:** 29/09/2026
- **Status:** aceita

## Contexto
A verificação universitária (RF09) e o filtro "só da minha faculdade" (RF05) precisam saber quais faculdades existem em cada cidade. O e-MEC, cadastro oficial do MEC, não tem API pública para consulta ao vivo, mas o MEC publica em dados abertos a lista de instituições e a de cursos de graduação, as duas com o código IBGE do município, o mesmo `id` da tabela `cidades`.

## Decisão
Carregar as faculdades em `V007__carregar_faculdades_emec.sql`, gerado por `backend/scripts/gerar-faculdades-emec.py` a partir dos dois CSVs do MEC:

- `faculdades`: instituições com situação ativa; o `id` é o código do e-MEC.
- `faculdades_cidades`: cidades onde cada faculdade tem curso presencial em atividade (mais a sede), com a quantidade de cursos, que ordena a lista.

Os CSVs são baixados à mão (o site bloqueia download automático) e ficam fora do Git: o de cursos passa de 200 MB.

## Consequências
- Mais uma exceção explícita à regra de seeds, com a mesma justificativa do ADR 0003: dados públicos de referência, sem dado pessoal, necessários em todos os ambientes.
- A lista fica parada no dia da geração. Faculdade nova só aparece quando alguém gera o SQL de novo, numa migration nova.
- Cursos a distância ficam de fora: não dizem onde o estudante mora.
- O domínio do e-mail institucional (ex.: `ufla.br`) não vem do e-MEC; continua na tabela `dominios_institucionais`.
