# 0007 — Taxa de reserva de 10% do valor da vaga, com mínimo de R$ 2,00

- **Data:** 28/10/2026
- **Status:** aceita · substitui a taxa fixa de R$ 2,00 por vaga da Entrega 3 (seção 3.3); o resto do modelo de receita continua valendo

## Contexto
A Entrega 3 propôs que a empresa ganhe dinheiro com uma **taxa fixa de R$ 2,00 por vaga reservada**, paga pelo passageiro à plataforma, separada da divisão de custos e devolvida se o motorista cancelar. O valor fixo foi escolhido para deixar claro que se paga pelo serviço de achar e garantir a vaga, e não pela viagem.

Antes dos testes da Entrega 4, o grupo revisou o valor. R$ 2,00 fica entre 3% e 7% de um trecho de R$ 30 a R$ 60, o caso mais comum nas entrevistas, e a receita não acompanha trechos mais longos. Usuários relatam pagar de 15% a 20% à BlaBlaCar, a referência mais próxima.

## Decisão
A taxa passa a ser **10% do valor da vaga, com mínimo de R$ 2,00 por vaga**:

1. **Somada** ao que o passageiro paga, nunca descontada da parte do motorista. O Pix da viagem continua indo direto ao motorista, sem passar pela plataforma (RN01).
2. **Mínimo de R$ 2,00:** a carona sem divisão de custos, e a muito barata, também usa o serviço de achar e garantir a vaga. Até R$ 20,00 por vaga vale o mínimo; acima disso, os 10%.
3. Arredondada para o centavo, cobrada só na reserva confirmada e devolvida se o motorista cancelar ou remover o passageiro, como antes.
4. O MVP continua **sem cobrar**: a taxa só aparece na tela de reserva das sessões de teste da Entrega 4 (`frontend/src/features/reservas/taxa-de-teste.ts`).

## Consequências
- **Mais receita por reserva:** num trecho de R$ 30 a R$ 60, a taxa vai de R$ 3,00 a R$ 6,00 por vaga, ainda bem abaixo dos 15% a 20% da BlaBlaCar.
- **Mais distância do grupo de WhatsApp**, que é grátis. É o que o teste da Entrega 4 mede: se a pessoa continua, hesita ou desiste ao ver a taxa.
- **Risco legal a avaliar:** com percentual, a receita da plataforma cresce quando o motorista cobra mais. Isso aproxima a taxa do valor da viagem, e a fronteira com transporte remunerado entra na consulta jurídica antes do lançamento público, junto com a regra de que a taxa é somada e não descontada do motorista.
- **Simulação financeira:** a receita por reserva passa a depender do valor médio da vaga (`trabalho-pratico/entrega-05/simulacao-financeira.xlsx`).
- **Se a taxa assustar no teste:** voltar a um valor menor, cobrar só na primeira reserva do mês ou reforçar as receitas complementares (parceria com a universidade ou o DCE), como já previa a Entrega 3.
