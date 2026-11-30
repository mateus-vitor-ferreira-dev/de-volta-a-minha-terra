---
projeto: De volta à minha terra
tipo: entrega 5 — roteiro do vídeo do pitch, cena a cena
data: 30/11/2026
tarefa: "#141"
---

# Vídeo do pitch: slides, demonstração e a voz de cada um

O vídeo segue o [roteiro do pitch](roteiro.md) e os [slides](slides.pdf). Ele é montado em duas etapas, como o vídeo da Ampara:

1. **As telas são gravadas por script** (`video/gravar.mjs`): os 19 slides e a demonstração do app em produção, com a passageira Helena e a motorista Ana em dois celulares lado a lado. Embaixo fica uma faixa de legenda com o número da cena, o título, quem narra e um círculo reservado para o rosto. O tempo de cada cena vem do tamanho da fala dela.
2. **Cada integrante grava a própria voz e o rosto no celular**, num vídeo só e de uma vez, seguindo [`falas-para-gravar.md`](falas-para-gravar.md). O `video/montar.mjs` põe o rosto no círculo, ajusta a velocidade das telas à fala e iguala o volume.

## 1. Gravar as telas

### Uma vez por máquina

```bash
cd trabalho-pratico/entrega-05/pitch/video
npm install && npm run instalar
```

### A cada gravação

1. Rode `deploy/demonstracao/semear.sh` (ver [`deploy/demonstracao/README.md`](../../../deploy/demonstracao/README.md)). As datas das viagens partem do dia em que ele roda.
2. Grave. A senha das contas de demonstração é lida de `deploy/demonstracao/.senha-da-demonstracao`, que o `semear.sh` cria e não vai para o git:

   ```bash
   npm run gravar
   ```

   Opções: `APP=https://…` (endereço do app, padrão: produção), `RITMO=1.8` (cenas mais longas), `MOSTRAR=sim` (abre o navegador na tela, para ensaiar), `LEGENDA=nao`.
3. Logo depois: `deploy/demonstracao/apagar.sh`, que termina com "Contas de demonstração restantes: 0".

Saem em `video/saida/`: `pitch-telas-<data>.mp4`, `marcadores-<data>.txt` (início de cada cena) e `falas-<data>.md` (as falas de cada integrante, na ordem em que ele grava, com o minuto de cada uma nesta gravação).

## 2. Gravar as falas e montar o vídeo final

1. `npm run falas` gera [`falas-para-gravar.md`](falas-para-gravar.md): o arquivo de cada um, como gravar e as falas na ordem. `PRAZO="hoje, até as 12h"` põe o prazo no topo; o link da pasta de envio vai como argumento: `node falas.mjs para-gravar ../falas-para-gravar.md <link>`.
2. Cada integrante manda **um vídeo só**, gravado de uma vez, com todas as falas dele na ordem e 2 segundos de silêncio entre elas, chamado pelo nome (`carlos-eduardo.mp4`). Só áudio também serve. Os arquivos vão para `video/clipes/`, que não entra no git.
3. `npm run montar` corta o vídeo de cada um pelas pausas (o corte estimado pelo número de palavras de cada fala, ajustado para a pausa mais próxima) e junta tudo em `video/saida/pitch-video-final-<data>.mp4`. Ele imprime onde cortou cada cena; se um corte cair errado, corrija com um arquivo `.cenas` ao lado do clipe (ver o cabeçalho do `montar.mjs`). Cena sem clipe fica sem som e com as iniciais no círculo.
4. Assista ao vídeo inteiro e confira o checklist da seção 4 antes de publicar.

## 3. Roteiro

Cada cena tem um número (o do slide, com uma letra quando o slide tem mais de uma cena), quem narra, o que aparece e a fala. **Nenhum número que não esteja nas entregas.**

### 1. Capa · *Mateus*
**Na tela:** slide 1, a capa com o nome do projeto e os cinco integrantes.

> "Oi, eu sou o Mateus. Nós somos o De volta à minha terra, uma plataforma para estudantes da UFLA acharem carona para casa na data certa. Nos próximos minutos, os cinco integrantes do grupo vão mostrar o problema, o que aprendemos com a pesquisa, o app funcionando e o negócio por trás dele."

### 2. Gancho · *Gabriel*
**Na tela:** slide 2, a sexta-feira no grupo de carona.

> "Eu sou o Gabriel. Imagine: sexta-feira, fim de aula, você precisa ir para casa. Abre o grupo de carona: tem gente indo, mas a mensagem do motorista ficou lá em cima, ninguém sabe se ainda tem vaga, e o horário não é o seu. Foi essa situação que a gente foi investigar."

### 3. O problema · *Carlos*
**Na tela:** slide 3, os números da pesquisa.

> "Eu sou o Carlos. Ouvimos o nosso público 32 vezes. 81 por cento tiveram alguma dificuldade na última viagem para casa, mas quase ninguém deixa de ir. A dificuldade número um é achar um horário que sirva, com 42 por cento, à frente do preço. E aplicativo genérico não resolve: dos 7 que foram por aplicativo, 6 também tiveram problema com o horário."

### 4. Quem tem o problema · *Carlos*
**Na tela:** slide 4, os dois públicos: passageiro e motorista.

> "São dois lados. O passageiro é o estudante sem carro, de uma cidade a até uns 300 quilômetros, que volta a cada 15 dias. O motorista é o estudante com carro que já leva gente e divide o custo, mas só alcança os conhecidos. Quem mora mais longe tem outra dor, o preço do ônibus, e ficou fora do começo."

### 5. Evidências · *Gabriel*
**Na tela:** slide 5, as hipóteses confirmadas, enfraquecidas e rejeitadas.

> "Fizemos 6 entrevistas e um questionário com 28 respostas, sem apresentar a solução. A pesquisa confirmou que o problema é frequente, enfraqueceu a ideia de que confiança é a dor, rejeitou a de que o passageiro não pagaria nada e deixou sem resposta o medo de fiscalização dos motoristas, que ainda precisamos investigar."

### 6. O que aprendemos · *Thales*
**Na tela:** slide 6, o pivô: de carona segura para a carona da sua rota na data certa.

> "Eu sou o Thales. A nossa ideia era carona segura entre universitários. Mas só 19 por cento marcaram confiança, contra 42 por cento do horário: as pessoas já resolvem a confiança viajando com conhecidos. Então mudamos. O produto virou: ache a carona da sua rota na data que você precisa. E o MVP caiu de 13 para 8 funcionalidades."

### 7. Proposta de valor · *Maike*
**Na tela:** slide 7, a proposta de valor e os diferenciais.

> "Eu sou o Maike. Para o passageiro, a proposta é achar a carona da sua rota na data que precisa, sem garimpar o grupo. Para o motorista, é encher o carro sem depender só dos conhecidos. A gente não compete com o grupo do WhatsApp, a gente alimenta o grupo: a viagem vira um link. E não somos transporte: a carona é só divisão de custos, e o Pix vai direto para o motorista."

### 8. Mercado e concorrentes · *Maike*
**Na tela:** slide 8, os concorrentes e o tamanho do mercado na UFLA.

> "Concorrente existe, e o principal é o grupo de WhatsApp, que é grátis e é onde a demanda está. A BlaBlaCar tem pouca oferta em rota pequena, a Buser e o ônibus têm poucos horários, e os apps universitários focam no trajeto até o campus. Nenhum resolve o horário em rotas pequenas. Só na UFLA são cerca de 4 mil estudantes de cidades a até 300 quilômetros que voltam com frequência, e o modelo se repete em outros campi."

### 9. O MVP · *Mateus*
**Na tela:** slide 9, a hipótese do MVP e o fluxo principal.

> "O MVP testa uma hipótese: com a busca por rota e data, o passageiro acha a carona mais fácil que no grupo, e o motorista aceita anunciar no app. O fluxo é este, e está no ar. Vamos ver funcionando."

### 10a. Demonstração: a Minha rota · *Carlos*
**Na tela:** slide 10 e, depois, os dois celulares lado a lado: a passageira Helena à esquerda, a motorista Ana à direita. A Helena entra no app e vê a Minha rota no início.

> "As pessoas e viagens que vocês vão ver são de demonstração, criadas para esta gravação. À esquerda está a Helena, estudante de Nutrição que volta para Guapé. Assim que ela entra, o início já mostra a Minha rota: as viagens entre Lavras e Guapé, nos dois sentidos, sem precisar buscar nada."

### 10b. Demonstração: a busca de sexta · *Carlos*
**Na tela:** a Helena busca Lavras para Guapé na sexta e vê os cartões da Ana e do Diego.

> "Ela busca de Lavras para Guapé na sexta-feira. Aparecem duas caronas: a da Ana, às cinco e meia, e a do Diego, às sete da noite, com a última vaga. Cada cartão mostra o curso, a cidade do motorista e o selo de estudante da UFLA."

### 10c. Demonstração: a busca de quinta · *Carlos*
**Na tela:** a Helena muda a data para quinta; o app avisa que não há viagem e mostra as de sexta.

> "E se ela precisasse ir na quinta? Não tem viagem nesse dia, mas o app não deixa ela na mão: mostra as opções nas datas próximas, na mesma rota."

### 10d. Demonstração: os detalhes da viagem · *Carlos*
**Na tela:** os detalhes da viagem da Ana: ponto de encontro, vagas e valor.

> "Ela abre a viagem da Ana: o ponto de encontro, as vagas livres e o valor por pessoa. O WhatsApp e o Pix da motorista ainda não aparecem. Eles só são mostrados para quem reserva, por causa da LGPD."

### 10e. Demonstração: a reserva · *Carlos*
**Na tela:** a Helena reserva uma vaga e chega à confirmação, com o valor, a chave Pix e o botão do WhatsApp.

> "A Helena reserva uma vaga. Pronto: a vaga está garantida. Agora ela vê o valor a pagar, a chave Pix da Ana para copiar e o botão para chamar a motorista no WhatsApp. O pagamento vai direto para a Ana."

### 10f. Demonstração: as viagens da Ana · *Mateus*
**Na tela:** a Ana, à direita, entra e abre Minhas viagens: a viagem semanal de sexta e as próximas saídas.

> "Agora o outro lado. A Ana é motorista e faz Lavras–Guapé toda sexta. Em Minhas viagens, ela vê a viagem recorrente, semanal, e as próximas saídas, sem precisar anunciar de novo toda semana."

### 10g. Demonstração: a Helena entre os passageiros · *Mateus*
**Na tela:** a Ana abre a viagem de sexta: duas de três vagas reservadas, e a Helena na lista de passageiros.

> "Na viagem de sexta, a reserva que a Helena acabou de fazer já aparece: duas de três vagas ocupadas, e a Helena na lista de passageiros, com o botão do WhatsApp para combinar o embarque."

### 10h. Demonstração: anunciar com a calculadora · *Mateus*
**Na tela:** a Ana anuncia uma viagem nova e usa a calculadora do valor justo.

> "Anunciar é rápido. A Ana escolhe a rota, a data, a hora e o ponto de encontro. Para o preço, a calculadora usa a distância, o consumo do carro dela e o preço do combustível, e sugere um valor justo, que só divide o custo, sem lucro."

### 10i. Demonstração: a mensagem para o grupo · *Mateus*
**Na tela:** a viagem publicada e a mensagem pronta para colar no grupo de carona.

> "Publicada. E aqui está a ideia que vem da pesquisa: o app gera a mensagem pronta para o grupo de WhatsApp, com o link da viagem. A gente não tira ninguém do grupo; a gente organiza o que já acontece lá."

### 10j. Demonstração: Minhas reservas · *Carlos*
**Na tela:** a Helena abre Minhas reservas e vê a viagem de sexta.

> "E, para fechar, a Helena encontra a reserva em Minhas reservas, com tudo o que precisa para sexta-feira. Do grupo bagunçado até a vaga garantida, em poucos toques."


### 11. Validação do MVP · *Thales*
**Na tela:** slide 11, a tabela dos 5 testes com estudantes no campus.

> "Testamos com 5 estudantes no campus em 10 de novembro: três passageiros e dois motoristas, e todos concluíram sem ajuda. A primeira passageira levou 8 minutos, porque ficou em dúvida se buscava a cidade dela ou Guapé, e disse que, com a taxa, voltaria para o grupo. Os outros foram bem mais rápidos, entre 50 segundos e 1 minuto e 40. Dos três passageiros, dois aceitariam a taxa. Um motorista travou na vírgula do preço e pediu o carro salvo no perfil, e isso já entrou no app."

### 12. Modelo de negócio · *Gabriel*
**Na tela:** slide 12, a taxa de reserva.

> "Buscar e anunciar são grátis. O passageiro paga uma taxa de 10 por cento do valor da vaga, com mínimo de 2 reais: numa vaga de 35 reais, são 3 reais e 50. A taxa é somada, nunca sai da parte do motorista, e volta se ele cancelar. Quem paga é o passageiro porque o motorista é o lado mais difícil de conseguir."

### 13. Viabilidade financeira · *Gabriel*
**Na tela:** slide 13, custos e ponto de equilíbrio da simulação.

> "Na nossa simulação, abrir a empresa custa cerca de mil e oitocentos reais, e manter, cerca de 330 reais por mês. Com 27 passageiros ativos por mês, os custos fixos se pagam. É uma projeção: o risco não é o custo, é a adoção."

### 14. Viabilidade técnica e operacional · *Mateus*
**Na tela:** slide 14, o software no ar e a operação em autoatendimento.

> "O software está no ar, com testes automáticos antes de cada publicação. A operação é autoatendimento: motorista e passageiro combinam pelo WhatsApp, e o Pix vai direto, sem a empresa guardar dinheiro. E seguimos a LGPD: WhatsApp e Pix só aparecem para quem reservou."

### 15. Formalização simulada · *Thales*
**Na tela:** slide 15, estrutura, CNAE, tributação e abertura.

> "Seria uma sociedade limitada, com o CNAE de portais e serviços de informação na internet, que não pode ser MEI, no Simples Nacional, Anexo III, com 6 por cento sobre a receita. Nós cinco somos sócios com 20 por cento cada, num capital simulado de 20 mil reais. O Mateus e o Maike administram, e o acordo de fundadores prevê vesting: três quartos das quotas de cada um só ficam com a pessoa ao longo de três anos."

### 16. Marca, software e dados · *Thales*
**Na tela:** slide 16, marca, software e LGPD.

> "Pesquisamos no INPI e não há registro de De volta à minha terra, o que não garante o registro, mas mostra o caminho. O código pertence à empresa, como diz o contrato social, e o repositório é público, mas sem licença aberta: dá para ler o código, não para usar. E, pela lei do software, ele já é protegido sem registro. E os documentos de privacidade estão prontos."

### 17. Primeiros clientes · *Maike*
**Na tela:** slide 17, a rota Lavras–Guapé e a ordem de entrada.

> "Começamos por uma rota só, Lavras–Guapé, a mais citada nas entrevistas. Primeiro os motoristas, convidando quem já oferece carona nos grupos; depois a divulgação em grupos por cidade, DCE, centros acadêmicos e repúblicas."

### 18. Próximos passos · *Maike*
**Na tela:** slide 18, os próximos passos.

> "Os próximos passos: testar de novo, registrando tudo; ouvir um advogado sobre a fronteira com transporte remunerado; só então cobrar a taxa; e levar o modelo para outros campi."

### 19. Fechamento · *Maike*
**Na tela:** slide 19, o fechamento com o link do app.

> "A carona certa, na data certa, para voltar para casa. O app está no ar, e o link está na descrição do vídeo. Obrigado!"

## 4. Checklist antes de publicar

- [ ] Duração entre 10:00 e 15:00, de preferência até 14:45.
- [ ] Os cinco aparecem com rosto e nome, cada um nas próprias partes.
- [ ] A demonstração começa avisando que as pessoas e viagens são de demonstração.
- [ ] Nenhuma senha, notificação ou dado pessoal real na tela.
- [ ] `apagar.sh` rodou depois da gravação.
- [ ] Vídeo no YouTube como não listado, com o link do app na descrição; o link abre numa janela anônima; link no README principal e no da Entrega 5.
