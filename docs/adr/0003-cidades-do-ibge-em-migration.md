# 0003 — Cidades do IBGE carregadas por migration

- **Data:** 29/09/2026
- **Status:** aceita

## Contexto
Os padrões do projeto (requisitos, seção 11.5) mandam dados iniciais para *seeds*, separados das migrations. As 5.570 cidades do IBGE, porém, são dados públicos de referência exigidos em **todos** os ambientes, inclusive produção.

## Decisão
Carregar as cidades em `V004__carregar_cidades_ibge.sql`, gerado por um script versionado (`backend/scripts/gerar-cidades-ibge.py`, só biblioteca padrão do Python) a partir da API de localidades do IBGE.

## Consequências
- Exceção única e explícita à regra de seeds; dados pessoais continuam proibidos em migrations e seeds.
- Atualizar a lista de cidades exige uma nova migration.
- A carga era a `V002`. Virou `V004` porque o login (usuários e sessões) entrou antes dela, e o Flyway não aplica uma versão menor que a última já aplicada.
