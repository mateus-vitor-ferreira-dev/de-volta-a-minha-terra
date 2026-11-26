# Entrega 5 — Entrega final e pitch (01/12/2026)

Pacote final: 21 itens (enunciado, seção 18.2). Esta pasta reúne os documentos da E5 conforme ficam prontos.

## Análise de viabilidade (item 11 do pacote · seções 21 a 24 do relatório)

| Documento | O que tem |
|---|---|
| [`analise-de-viabilidade.md`](analise-de-viabilidade.md) | Viabilidade mercadológica (TAM/SAM/SOM, concorrência e adoção), técnica (arquitetura e release `v1.0.0`), operacional (autoatendimento, papéis da equipe, suporte e moderação) e financeira inicial (custos, break-even de 27 passageiros e cenários) |

- Tarefa: [#46](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/46) (Responsável: Gabriel Luis Moreira Cantanhede · [@gabrlcant](https://github.com/gabrlcant))

## Privacidade e LGPD (item 17 do pacote · seções 33 e 40 do relatório)

| Documento | O que tem |
|---|---|
| [`inventario-de-dados.md`](inventario-de-dados.md) | Quais dados pessoais o app e a pesquisa tratam, por quê, onde ficam, por quanto tempo e quem acessa |
| [`analise-lgpd.md`](analise-lgpd.md) | Bases legais, direitos do titular, segurança, riscos e pendências |
| [`politica-de-privacidade.md`](politica-de-privacidade.md) | Política de privacidade **simulada** que o usuário aceita no cadastro |
| [`termos-de-uso.md`](termos-de-uso.md) | Termos de uso **simulados** que o usuário aceita no cadastro |

- Tarefa: [#49](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/49) · Software relacionado: [#19](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/19) (termos, privacidade e exclusão de conta)
- Os documentos são **simulação acadêmica**: o empreendimento não existe juridicamente e nada aqui é parecer jurídico.

## Simulação financeira e comercial (item 18 do pacote · seções 24 e 34 a 38 do relatório)

| Documento | O que tem |
|---|---|
| [`simulacao-financeira.md`](simulacao-financeira.md) | Documento completo da simulação: viabilidade inicial, pesquisa tributária, precificação da [ADR 0007](../../docs/adr/0007-taxa-de-reserva-de-10-por-cento.md), primeira operação mês a mês, go-to-market e métricas |
| [`simulacao-financeira.xlsx`](simulacao-financeira.xlsx) | Planilha dinâmica com receitas, custos, impostos, 3 cenários e ponto de equilíbrio |
| [`fontes/montar-simulacao.py`](fontes/montar-simulacao.py) | Script em Python com openpyxl que gera a planilha do zero (`python fontes/montar-simulacao.py simulacao-financeira.xlsx`) |

- Tarefa: [#50](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/50) (Responsável: Gabriel Luis Moreira Cantanhede · [@gabrlcant](https://github.com/gabrlcant))
- Modelo de receita: [ADR 0007](../../docs/adr/0007-taxa-de-reserva-de-10-por-cento.md) (10% do valor da vaga com piso mínimo de R$ 2,00 por vaga reservada).
- A planilha calcula tudo ao abrir via Excel, LibreOffice ou Google Sheets.
- Conclusão da tarefa #50:
  - Regime tributário fundamentado no Simples Nacional (Anexo III a 6% sobre receita bruta de intermediação, com CNAE 6319-4/00 vedado ao MEI);
  - Custos fixos e de abertura pesquisados (JUCEMG digital R$ 414, Certificado e-CNPJ A1 R$ 180, consulta jurídica preliminar R$ 1.200 e contabilidade digital R$ 189/mês);
  - Tamanho de mercado estimado na UFLA (~4.000 alunos no raio de 300 km com retorno quinzenal);
  - Estratégia de entrada no mercado focada na rota piloto Lavras ⇄ Guapé e ativação direta de motoristas.
