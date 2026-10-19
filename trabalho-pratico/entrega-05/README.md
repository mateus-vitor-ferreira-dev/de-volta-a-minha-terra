# Entrega 5 — Entrega final e pitch (01/12/2026)

Pacote final: 21 itens (enunciado, seção 18.2). Esta pasta reúne os documentos da E5 conforme ficam prontos.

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
| [`simulacao-financeira.xlsx`](simulacao-financeira.xlsx) | Receita da taxa de reserva, custos, impostos, três cenários, os 12 meses da primeira operação e o ponto de equilíbrio |
| [`fontes/montar-simulacao.py`](fontes/montar-simulacao.py) | Script que monta a planilha do zero (`python3 fontes/montar-simulacao.py simulacao-financeira.xlsx`, precisa do openpyxl) |

- Tarefa: [#50](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/50) · Modelo de receita: [Entrega 3, seção 3.3](../entrega-03/entrega-03.md)
- **Edite só as células azuis** da aba Suposições. Passageiros e crescimento são **suposições**, e os valores marcados como PROVISÓRIO (contador, abertura da empresa, consulta jurídica) ainda precisam de orçamento real.
- A planilha não traz os resultados gravados: o Excel, o Google Sheets ou o LibreOffice calculam tudo ao abrir. A visualização do GitHub mostra as células vazias.
- Falta para a #50: confirmar o regime tributário com um contador, os orçamentos provisórios, o tamanho do público na UFLA e a estratégia de entrada no mercado.
