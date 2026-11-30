# Entrega 4 — MVP funcional e validação (10/11/2026)

Testes do MVP com pessoas do público-alvo, seguindo o Anexo C do enunciado e o plano de validação da [Entrega 3](../entrega-03/entrega-03.md) (seção 9.3). Tarefa: [#21](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/21).

- **Um arquivo por teste** em `testes/`: `teste-01.md`, `teste-02.md`…, com os 8 campos da seção 17.6 do enunciado, mais tempo, erros e pedidos de ajuda.
- **Consolidado:** as tarefas aplicadas e as métricas (taxa de conclusão, tempo, erros, pedidos de ajuda e intenção de reuso) entram no documento da Entrega 4 (`entrega-04.md`, [#45](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/45)).
- **Ética:** as mesmas regras das entrevistas, em [`../pesquisa/README.md`](../pesquisa/README.md). Nenhum teste pode ser inventado ou gerado por IA.

## Teste da taxa de reserva

O modelo de receita propõe que a empresa ganhe dinheiro com uma **taxa de reserva de 10% do valor da vaga, com mínimo de R$ 2,00, paga pelo passageiro** e somada ao valor da viagem ([ADR 0007](../../docs/adr/0007-taxa-de-reserva-de-10-por-cento.md); a Entrega 3 propunha R$ 2,00 fixos). Num trecho de R$ 30,00, a tela mostra R$ 3,00 por vaga; numa carona sem divisão de custos, R$ 2,00. Perguntar "você pagaria?" é evidência fraca. Por isso, na tarefa do passageiro, a tela de reserva **mostra a taxa** antes do botão de confirmar, e o facilitador observa o que a pessoa faz.

- **Como ligar:** no celular do participante, antes de dar a tarefa, abra o app com `?sessao=teste-da-taxa` no fim do endereço (`https://elgditmwh6ckrzqhgxqu5xne.49.12.249.23.sslip.io/?sessao=teste-da-taxa`; use esse endereço, e não o `devolta.digitalcodexa.com`, que não abre no Wi-Fi da UFLA). A taxa passa a aparecer na tela de reserva **só naquela aba**.
- **Como desligar:** no fim do teste, abra `?sessao=fim-do-teste` ou feche a aba. Confira que a taxa sumiu antes de devolver o celular.
- **Nada é cobrado.** A reserva funciona normalmente e o app não recebe nada. Quem usa o app fora do teste nunca vê a taxa.
- **Não explique a taxa antes.** Se a pessoa perguntar, responda: "faça como faria se fosse de verdade".
- **Anote o momento:** a pessoa continua, hesita (para, relê, pergunta) ou desiste? O que ela diz em voz alta?
- **Depois da tarefa, pergunte:** "Se essa taxa fosse cobrada de verdade, você reservaria por aqui ou voltaria para o grupo? Por quê?"
- **No fim, conte a verdade:** a taxa era parte do teste e nada foi cobrado. Isso fica registrado no arquivo do teste.
- **Critério de sucesso:** pelo menos 3 de 5 passageiros confirmam a reserva vendo a taxa, sem desistir.

O registro de cada teste segue [`testes/modelo.md`](testes/modelo.md).

## Documento da entrega

- [PDF entregue em 10/11](<Entrega 04 — MVP Funcional e Validação da Solução.pdf>), como foi enviado.
- [PDF revisado em 30/11](<Entrega 04 — MVP Funcional e Validação da Solução (revisada em 30-11).pdf>), gerado de [`entrega_04_mvp_funcional_e_validacao.md`](entrega_04_mvp_funcional_e_validacao.md). O Teste 01 segue a ficha registrada em [`testes/teste-01.md`](testes/teste-01.md), e a consolidação e os achados mudam com ele. O que mudou está na seção "Revisão de 30/11/2026" do documento.

Os testes automatizados do código ficam junto do código, em `backend/src/test/` e ao lado de cada arquivo do `frontend/src/`.
