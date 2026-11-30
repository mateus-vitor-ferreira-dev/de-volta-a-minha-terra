---
projeto: De volta à minha terra
tipo: entrega 5 — roteiro do vídeo do pitch
data: 26/11/2026
tarefa: "#52"
---

# Roteiro do pitch (cerca de 14 min)

Estrutura do Anexo D do enunciado, com os 17 itens da seção 20.2. Todos aparecem no vídeo (seção 20.1), e a demonstração mostra o software em uso (seção 20.3). Os números vêm das entregas: **não acrescente número que não esteja nelas**. Os slides estão no deck do pitch; as falas abaixo são um ponto de partida, para dizer com as próprias palavras.

## Tempo de cada um

| # | Slide | Quem | Tempo |
|:-:|---|---|:-:|
| 1 | Capa e apresentação do grupo | Mateus (todos dizem o nome) | 30 s |
| 2 | Gancho | Gabriel | 30 s |
| 3 | O problema | Carlos | 45 s |
| 4 | Quem tem o problema | Carlos | 35 s |
| 5 | Evidências | Gabriel | 45 s |
| 6 | O que aprendemos (pivô) | Thales | 45 s |
| 7 | Proposta de valor e diferenciais | Maike | 40 s |
| 8 | Mercado e concorrentes | Maike | 45 s |
| 9 | O MVP | Mateus | 30 s |
| 10 | Demonstração | Carlos (passageiro) e Mateus (motorista) | 3 min |
| 11 | Validação do MVP | Thales | 45 s |
| 12 | Modelo de negócio | Gabriel | 45 s |
| 13 | Viabilidade financeira | Gabriel | 45 s |
| 14 | Viabilidade técnica e operacional | Mateus | 30 s |
| 15 | Formalização simulada | Thales | 35 s |
| 16 | Marca, software e dados | Thales | 30 s |
| 17 | Primeiros clientes | Maike | 35 s |
| 18 | Próximos passos | Maike | 30 s |
| 19 | Fechamento | Todos | 25 s |

Por pessoa, a apresentação fica dividida entre os cinco: Mateus 3 min, Carlos 2 min 50 s, Gabriel 2 min 45 s, Thales 2 min 35 s e Maike 2 min 30 s, mais o fechamento de todos.

## Falas

**1. Capa (Mateus).** Cada um aparece e diz o nome. “Somos o De volta à minha terra, uma plataforma para estudantes da UFLA acharem carona para casa na data certa.”

**2. Gancho (Gabriel).** “Sexta-feira, fim de aula, você precisa ir para casa. Abre o grupo de carona: tem gente indo, mas a mensagem do motorista ficou lá em cima, ninguém sabe se ainda tem vaga, e o horário não é o seu. Foi essa situação que a gente foi investigar.”

**3. O problema (Carlos).** “Ouvimos o nosso público 32 vezes. 81% tiveram alguma dificuldade na última viagem para casa, mas quase ninguém deixa de ir: a dificuldade número um é achar um horário que sirva, 42%, à frente do preço. E aplicativo genérico não resolve: dos 7 que foram por aplicativo, 6 também tiveram problema com o horário.”

**4. Quem tem o problema (Carlos).** “São dois lados. O passageiro é o estudante sem carro, de uma cidade a até uns 300 km, que volta a cada 15 dias. O motorista é o estudante com carro que já leva gente e divide o custo, mas só alcança os conhecidos. Quem mora mais longe tem outra dor, o preço do ônibus, e ficou fora do começo.”

**5. Evidências (Gabriel).** “Fizemos 6 entrevistas e um questionário com 28 respostas, sem apresentar a solução. A pesquisa confirmou que o problema é frequente, enfraqueceu a ideia de que confiança é a dor, rejeitou a de que o passageiro não pagaria nada e deixou sem resposta o medo de fiscalização dos motoristas, que ainda precisamos investigar.”

**6. O que aprendemos (Thales).** “A nossa ideia era carona segura entre universitários. Mas só 19% marcaram confiança, contra 42% do horário: as pessoas já resolvem a confiança viajando com conhecidos. Então mudamos: o produto virou ‘ache a carona da sua rota na data que você precisa’, e o MVP caiu de 13 para 8 funcionalidades.”

**7. Proposta de valor (Maike).** Ler as duas frases do slide. “A gente não compete com o grupo do WhatsApp, a gente alimenta o grupo: a viagem vira um link. E não somos transporte: a carona é só divisão de custos, e o Pix vai direto para o motorista.”

**8. Mercado e concorrentes (Maike).** “Concorrente existe, e o principal é o grupo de WhatsApp, que é grátis e é onde a demanda está. A BlaBlaCar tem pouca oferta em rota pequena, a Buser e o ônibus têm poucos horários, e os apps universitários focam no trajeto até o campus. Nenhum resolve o horário em rotas pequenas. Só na UFLA são cerca de 4.000 estudantes de cidades a até 300 km que voltam com frequência, e o modelo se repete em outros campi.”

**9. O MVP (Mateus).** “O MVP testa uma hipótese: com a busca por rota e data, o passageiro acha a carona mais fácil que no grupo, e o motorista aceita anunciar no app. O fluxo é este, e está no ar. Vamos ver funcionando.”

**10. Demonstração (Carlos e Mateus).** Começar dizendo: “As pessoas e viagens que vocês vão ver são de demonstração, criadas para esta gravação.” Seguir o roteiro de `deploy/demonstracao/README.md`: Carlos, como a passageira Helena, mostra a Minha rota, a busca de sexta, a busca de quinta com as datas próximas, os detalhes e a reserva com Pix e WhatsApp. Mateus, como a motorista Ana, mostra Minhas viagens com a recorrência e a Helena entre os passageiros, e anuncia uma viagem com a calculadora e a mensagem para o grupo.

**11. Validação do MVP (Thales).** “Testamos com 5 estudantes no campus em 10/11: três passageiros e dois motoristas, e todos concluíram sem ajuda. A primeira passageira levou 8 minutos, porque ficou em dúvida se buscava a cidade dela ou Guapé, e disse que, com a taxa, voltaria para o grupo. Os outros foram bem mais rápidos, entre 50 segundos e 1 minuto e 40. Dos três passageiros, dois aceitariam a taxa. Um motorista travou na vírgula do preço e pediu o carro salvo no perfil, e isso já entrou no app.”

**12. Modelo de negócio (Gabriel).** “Buscar e anunciar são grátis. O passageiro paga uma taxa de 10% do valor da vaga, com mínimo de R$ 2,00: numa vaga de R$ 35, são R$ 3,50. A taxa é somada, nunca sai da parte do motorista, e volta se ele cancelar. Quem paga é o passageiro porque o motorista é o lado mais difícil de conseguir.”

**13. Viabilidade financeira (Gabriel).** “Na nossa simulação, abrir a empresa custa cerca de R$ 1.800 e manter, cerca de R$ 330 por mês. Com 27 passageiros ativos por mês, os custos fixos se pagam. O risco não é o custo, é a adoção.” Deixar claro que é projeção.

**14. Viabilidade técnica e operacional (Mateus).** “O software está no ar, com testes automáticos antes de cada publicação. A operação é autoatendimento: motorista e passageiro combinam pelo WhatsApp e o Pix vai direto, sem a empresa guardar dinheiro. E seguimos a LGPD: WhatsApp e Pix só aparecem para quem reservou.”

**15. Formalização simulada (Thales).** “Seria uma sociedade limitada, com o CNAE 6319-4/00, de portais e serviços de informação na internet, que não pode ser MEI, no Simples Nacional, Anexo III, com 6% sobre a receita. Nós cinco somos sócios com 20% cada, num capital simulado de 20 mil reais. O Mateus e o Maike administram, e o acordo de fundadores prevê vesting: três quartos das quotas de cada um só ficam com a pessoa ao longo de três anos, para quem sair cedo não levar a parte inteira.”

**16. Marca, software e dados (Thales).** “Pesquisamos no INPI e não há registro de ‘De volta à minha terra’, o que não garante o registro, mas mostra o caminho. O código pertence à empresa, como diz o contrato social, e o repositório é público, mas sem licença aberta: dá para ler o código, não para usar. E, pela lei do software, ele já é protegido sem registro. E os documentos de privacidade estão prontos.”

**17. Primeiros clientes (Maike).** “Começamos por uma rota só, Lavras–Guapé, a mais citada nas entrevistas. Primeiro os motoristas, convidando quem já oferece carona nos grupos; depois a divulgação em grupos por cidade, DCE, centros acadêmicos e repúblicas.”

**18. Próximos passos (Maike).** “Testar de novo, registrando; ouvir um advogado sobre a fronteira com transporte remunerado; só então cobrar a taxa; e levar o modelo para outros campi.”

**19. Fechamento (todos).** Todos aparecem. Uma pessoa: “A carona certa, na data certa, para voltar para casa. O app está no ar, e o link está na descrição do vídeo.”

## Antes de publicar o vídeo

- [ ] Rodar `deploy/demonstracao/semear.sh` antes da gravação e `deploy/demonstracao/apagar.sh` logo depois.
- [x] Preencher os campos entre colchetes dos slides de formalização (#47) e de marca e software (#48).
- [x] Preencher o slide de validação com os testes 2 a 5 da Entrega 4.
- [x] Conferir que todos aparecem de forma identificável.
- [x] Publicar no YouTube como público ou não listado e pôr o link no README: [https://youtu.be/rRDeVXUiVns](https://youtu.be/rRDeVXUiVns).
