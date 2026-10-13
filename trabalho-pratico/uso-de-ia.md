# Registro do uso de Inteligência Artificial

O enunciado (seção 23) permite IA como apoio e exige declarar o uso no relatório final, na seção **"Uso de Inteligência Artificial"**. Este arquivo é o registro contínuo: **toda vez que alguém usar IA no trabalho, acrescenta uma linha aqui**, no mesmo PR.

> [!CAUTION]
> **É proibido usar IA para fabricar entrevistas, participantes, respostas de questionários, dados, depoimentos ou resultados de testes** (seção 23). Isso zera o trabalho (seção 24). IA pode ajudar a *organizar* e *analisar* o que pessoas reais disseram; nunca a *produzir* o que elas teriam dito.

## Registro

| Data | Quem | Ferramenta | Finalidade | Onde foi usada | Revisão humana | Limitações percebidas |
|---|---|---|---|---|---|---|
| 29/09/2026 | Mateus | Claude Code (Anthropic) | Estruturar requisitos, prioridade MoSCoW e padrões do projeto a partir da descrição da ideia | `docs/requisitos.md` | Mateus revisou e ajustou o escopo (revisões 2 e 3) | Os requisitos partem de suposições do grupo: são **hipóteses** até a validação da Entrega 2 |
| 29/09/2026 | Mateus | Claude Code (Anthropic) | Propor a arquitetura e criar a estrutura inicial do software (backend, frontend, CI) | `docs/arquitetura.md`, `backend/`, `frontend/`, `.github/` | Mateus escolheu a stack; código revisado por PR e validado pelo CI | Arquitetura pensada antes da validação; pode mudar com as evidências |
| 29/09/2026 | Mateus | Claude Code (Anthropic) | Organizar o board, as issues e o guia do trabalho a partir do enunciado | Board, `trabalho-pratico/README.md` | Divisão de tarefas é sugestão, a ser confirmada pelo grupo | — |
| 29/09/2026 | Mateus | Claude Code (Anthropic) | Buscar evidências secundárias na web e redigir a Entrega 1 | `trabalho-pratico/documentos/entrega-01/` | Cada dado tem fonte com link; dados que não puderam ser confirmados foram descartados | Algumas fontes são de imprensa ou de 2020/2015; o grupo deve conferir os links antes do envio |
| 05/10/2026 | Mateus | Claude Code (Anthropic) | Montar o inventário de dados a partir das migrations e da arquitetura, e redigir a análise de LGPD, a política de privacidade e os termos de uso simulados | `trabalho-pratico/documentos/entrega-05/` | Mateus revisa antes do merge; campos de controlador, encarregado e prazos ficaram `[a definir]` para decisão do grupo | Não é parecer jurídico; referências legais (LGPD, Marco Civil, resolução da ANPD) devem ser conferidas |
| 13/10/2026 | Mateus | Claude Code (Anthropic) | Transcrever a planilha do questionário a partir de capturas de tela, escrever o script de contagem e gráficos, pesquisar concorrentes na web e redigir o documento da Entrega 2 a partir das fichas e das respostas | `trabalho-pratico/documentos/entrega-02/`, `trabalho-pratico/pesquisa/questionario/` | O grupo confere a transcrição contra a planilha, a classificação das hipóteses e a decisão antes do envio | A IA não gerou respostas nem participantes; a classificação das hipóteses e os perfis são interpretação e precisam do aval do grupo; preços e dados de concorrentes podem mudar e devem ser conferidos nos links |
