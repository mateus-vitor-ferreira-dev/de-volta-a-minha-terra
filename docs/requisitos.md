---
tipo: requisitos
projeto: De volta à minha terra
veredito: APROVADO
agente: analista-requisitos
stack: Kotlin + Spring Boot + Vue 3 + PostgreSQL
revisao: 4
revisado_em: 2026-10-15
rf_mvp: 8
rf_total: 18
tags: [projetos, requisitos, mvp, padroes, ia-gerado]
---

# Requisitos — De volta à minha terra

## 1. Visão do produto
**Problema.** Estudantes da UFLA de cidades a até cerca de 300 km, que voltam para casa a cada 15 dias, têm dificuldade de encontrar uma carona **no dia e no horário que precisam**. A oferta existe, mas está espalhada em grupos de mensagens e em aplicativos genéricos, com pouca oferta por rota (Entrega 2, seção 14).

**Proposta de valor.** Para o passageiro: achar a carona da sua rota na data que você precisa, sem garimpar o grupo de WhatsApp. Para o motorista: anunciar uma vez, mandar o link no grupo e saber quem vai, sem responder um por um.

**Hipótese que o MVP valida (H4).** Com a busca por rota e data, o passageiro acha uma carona na data que precisa mais facilmente do que no grupo de WhatsApp, e o motorista aceita anunciar a viagem no app.

**Métricas de sucesso do MVP** (teste com ≥ 5 pessoas do público-alvo na rota piloto Lavras ⇄ Guapé, Entrega 3, seção 9.3):
- 4 de 5 passageiros acham e reservam uma carona para a data pedida em menos de 2 minutos, sem ajuda
- Pelo menos 2 motoristas reais publicam viagens de verdade na rota piloto
- Pelo menos 3 de 5 participantes apontam uma vantagem concreta sobre o grupo de WhatsApp

## 2. Atores
| Ator | Descrição |
|---|---|
| Motorista | Usuário que possui um veículo, anuncia viagens únicas ou recorrentes com vagas disponíveis e recebe diretamente o valor da divisão de custos. |
| Passageiro | Usuário que busca e reserva vagas em viagens intermunicipais e paga diretamente ao motorista o valor da divisão de custos. |

## 3. Requisitos funcionais
**Prior.:** MUST = entra no MVP · SHOULD = desejável, próxima versão · COULD = desejável, futuro · WONT = fora do escopo agora.

| Código | Descrição | Ator | Depende de | Prior. |
|---|---|---|---|---|
| RF01 | **Cadastro e Login de Usuários.** O sistema deve permitir que novos usuários se cadastrem com qualquer e-mail e que usuários existentes façam login na plataforma. | Motorista, Passageiro | — | MUST |
| RF02 | **Perfil do Usuário.** O sistema deve permitir que o usuário visualize e edite o próprio perfil: nome, foto, WhatsApp, curso, cidade natal e, para motoristas, chave Pix. | Motorista, Passageiro | RF01 | MUST |
| RF03 | **Anunciar Viagem Única.** O sistema deve permitir que um motorista anuncie uma viagem única, informando origem, destino, data/hora, ponto de encontro (um lugar público, que aparece para quem vê a viagem), quantidade de vagas, se há divisão de custos e o valor por passageiro. | Motorista | RF02 | MUST |
| RF04 | **Anunciar Viagem Recorrente.** O sistema deve permitir que um motorista anuncie uma viagem que se repete toda semana ou a cada 15 dias (ex.: sexta sim, sexta não, às 17h, de Lavras para Guapé), gerando automaticamente as ocorrências das próximas semanas. | Motorista | RF03 | SHOULD |
| RF05 | **Buscar Viagens.** O sistema deve permitir que um usuário busque viagens por origem, destino e data e, quando não houver viagem com vaga na data, mostrar as da mesma rota até 2 dias antes e depois. | Passageiro | RF03 | MUST |
| RF06 | **Visualizar Detalhes da Viagem.** O sistema deve exibir os detalhes de uma viagem: motorista (nome, foto, curso e cidade natal), origem, destino, data/hora, vagas restantes e valor por passageiro. | Passageiro | RF05 | MUST |
| RF07 | **Reservar Vaga (confirmação automática).** O sistema deve permitir que um passageiro reserve uma ou mais vagas em uma viagem, com a reserva confirmada imediatamente, sem aprovação do motorista. | Passageiro | RF06 | MUST |
| RF08 | **Exibir Valor, Chave Pix e Contato após a Reserva.** Após a reserva, o sistema deve exibir ao passageiro o valor total, a chave Pix e o WhatsApp do motorista, e exibir ao motorista o WhatsApp do passageiro. | Motorista, Passageiro | RF02, RF07 | MUST |
| RF09 | **Verificação Universitária e Selo no Perfil.** O sistema deve permitir que o usuário, **opcionalmente**, verifique um e-mail institucional (link de confirmação) e informe faculdade e curso. Usuários verificados passam a exibir um selo em perfil, anúncios e reservas, e a busca ganha o filtro "só da minha faculdade". | Motorista, Passageiro | RF02 | SHOULD |
| RF10 | **Minha Rota.** O sistema deve permitir que o usuário cadastre a cidade natal e a cidade de estudo, e a página inicial deve exibir automaticamente as próximas viagens entre essas duas cidades, nos dois sentidos. | Passageiro | RF02, RF05 | COULD |
| RF11 | **Calculadora de Divisão Justa.** Ao anunciar uma viagem, o sistema deve sugerir o valor por passageiro com a fórmula `(distância ÷ consumo × preço do combustível + pedágios) ÷ (vagas + 1)`, em que o motorista informa distância, preço do combustível e pedágios. | Motorista | RF03 | SHOULD |
| RF12 | **Minhas Viagens e Reservas (incluindo cancelamento).** O sistema deve oferecer ao motorista a lista das viagens anunciadas, com os passageiros de cada uma, e ao passageiro a lista das reservas. Deve permitir cancelar uma reserva (passageiro), cancelar uma viagem ou ocorrência (motorista) e remover um passageiro (motorista). | Motorista, Passageiro | RF07 | SHOULD |
| RF13 | **Notificações por E-mail.** O sistema deve enviar e-mails nos eventos críticos: nova reserva (para o motorista), reserva confirmada (para o passageiro) e cancelamentos ou remoções (para a outra parte). | Motorista, Passageiro | RF07, RF12 | SHOULD |
| RF14 | **Vaga Cativa em Viagem Recorrente.** O sistema deve permitir que um passageiro fixe a própria vaga em uma viagem recorrente, sendo reservado automaticamente em todas as ocorrências futuras até cancelar. | Passageiro | RF04, RF07 | SHOULD |
| RF15 | **Pedido de Carona.** O sistema deve permitir que um passageiro publique que procura carona (origem, destino, data/hora desejada), para que motoristas vejam essa demanda. | Passageiro, Motorista | RF01 | SHOULD |
| RF16 | **Avaliação de Usuários.** O sistema deve permitir que motoristas e passageiros avaliem uns aos outros após a viagem. | Motorista, Passageiro | — | COULD |
| RF17 | **Chat Interno.** O sistema deve oferecer um chat entre motorista e passageiro após a reserva. | Motorista, Passageiro | — | COULD |
| RF18 | **Compartilhar Viagem no WhatsApp.** O sistema deve oferecer, ao publicar e nos detalhes da viagem, um botão que abre o WhatsApp com uma mensagem pronta (rota, data e hora, ponto de encontro, vagas, valor) e o link da viagem. | Motorista | RF03, RF06 | MUST |

```mermaid
pie showData title Requisitos funcionais por prioridade
    "MUST" : 8
    "SHOULD" : 7
    "COULD" : 3
```

## 4. Requisitos não funcionais
| Código | Categoria | Descrição | Métrica | Prior. |
|---|---|---|---|---|
| RNF01 | Conformidade | O sistema deve tratar dados pessoais em conformidade com a LGPD. | Termos de uso e política de privacidade aceitos no cadastro; WhatsApp e Pix visíveis apenas para quem tem reserva confirmada na mesma viagem; exclusão de conta disponível no perfil. | MUST |
| RNF02 | Segurança | O sistema deve garantir autenticação segura e comunicação criptografada. | 100% do tráfego em HTTPS; senhas com hash bcrypt/argon2; bloqueio temporário após 5 tentativas de login inválidas. | MUST |
| RNF03 | Usabilidade | O sistema deve ser totalmente responsivo e mobile-first. | Lighthouse Mobile ≥ 80 nas páginas críticas; sem rolagem horizontal a partir de 320px de largura. | MUST |
| RNF04 | Usabilidade | O fluxo principal deve ser intuitivo. | 90% de sucesso sem ajuda em teste com 5 usuários nas tarefas "anunciar viagem" e "reservar vaga"; reserva em no máximo 3 toques a partir da busca. | MUST |
| RNF05 | Desempenho | As operações críticas devem responder rápido. | p95 do tempo de resposta do servidor < 500ms em busca, anúncio e reserva. | MUST |
| RNF06 | Disponibilidade | O sistema deve estar disponível na maior parte do tempo. | Uptime ≥ 99% ao mês (no máximo ~7h12min fora do ar). | MUST |
| RNF07 | Escalabilidade | O sistema deve suportar crescimento moderado sem degradar. | 500 usuários simultâneos mantendo o RNF05. | SHOULD |
| RNF08 | Manutenibilidade | O código deve ser fácil de entender e evoluir. | Cobertura de testes ≥ 70% no backend; complexidade ciclomática média < 10. | SHOULD |

## 5. Regras de negócio
| Código | Regra |
|---|---|
| RN01 | O pagamento é feito diretamente entre motorista e passageiro, fora da plataforma, pela chave Pix do motorista. |
| RN02 | A carona deve apenas dividir custos, sem gerar lucro para o motorista, para não caracterizar transporte remunerado irregular. |
| RN03 | O selo universitário é concedido só a quem confirma um e-mail de domínio institucional. A verificação é **opcional** e não restringe o uso da plataforma. |
| RN04 | Toda viagem tem origem, destino e data/hora definidos. Viagens recorrentes se repetem toda semana ou a cada 15 dias e mantêm 4 semanas de ocorrências publicadas à frente. |
| RN05 | Um passageiro não pode reservar mais vagas do que as disponíveis. |
| RN06 | Reservas são confirmadas automaticamente. O motorista pode remover um passageiro, o que libera a vaga e notifica o passageiro. |
| RN07 | WhatsApp e chave Pix de um usuário só ficam visíveis para quem tem reserva confirmada na mesma viagem. |

## 6. Critérios de aceitação
Critérios usados para considerar cada requisito atendido, no formato Dado / Quando / Então.

| Req. | Critério |
|---|---|
| RF01 | Dado que um usuário não está cadastrado, quando ele informa nome, e-mail e senha válidos, então o sistema deve criar sua conta e autenticá-lo. |
| RF01 | Dado que um usuário está cadastrado, quando ele informa e-mail e senha corretos, então o sistema deve autenticá-lo e direcioná-lo para a página inicial. |
| RF02 | Dado que um usuário está logado, quando ele edita nome, foto, WhatsApp, curso ou cidade natal e salva, então o sistema deve atualizar o perfil. |
| RF02 | Dado que um motorista tenta anunciar uma viagem com divisão de custos sem ter chave Pix cadastrada, quando ele salva o anúncio, então o sistema deve pedir que cadastre a chave Pix antes de publicar. |
| RF03 | Dado que um motorista está logado, quando ele preenche origem, destino, data, hora e vagas e salva, então o sistema deve publicar a viagem e exibi-la em "Minhas viagens". |
| RF03 | Dado que o motorista marcou "com divisão de custos", quando ele anuncia a viagem, então o sistema deve exigir um valor por passageiro e exibir o lembrete de que a carona serve só para dividir custos. |
| RF04 | Dado que um motorista escolhe "recorrente" e informa dia da semana, horário, origem, destino e vagas, quando ele salva, então o sistema deve publicar as ocorrências das próximas 4 semanas, cada uma com as próprias vagas. |
| RF04 | Dado que existe uma viagem recorrente, quando o motorista cancela apenas uma ocorrência, então as demais ocorrências devem continuar publicadas. |
| RF04 | Dado que uma viagem recorrente está ativa, quando uma semana termina, então o sistema deve publicar a ocorrência seguinte para manter sempre 4 semanas à frente. |
| RF05 | Dado que um passageiro informa origem, destino e data, quando ele busca, então o sistema deve listar as viagens com vagas disponíveis nessa data, ordenadas por horário. |
| RF05 | Dado que não há viagem com vaga na data pedida, mas há na mesma rota até 2 dias antes ou depois, quando o passageiro busca, então o sistema deve informar que não há viagem no dia e listar essas viagens, com a data em destaque. |
| RF05 | Dado que não há viagem na rota nem nas datas próximas, quando o passageiro busca, então o sistema deve informar que nenhuma viagem foi encontrada. |
| RF06 | Dado que um passageiro abre uma viagem da lista, quando a página carrega, então o sistema deve exibir todos os detalhes acima, **sem** exibir o WhatsApp nem a chave Pix do motorista. |
| RF06 | Dado que o motorista não preencheu curso ou cidade natal, quando o passageiro vê os detalhes, então o sistema deve omitir o campo vazio. |
| RF07 | Dado que uma viagem tem vagas, quando o passageiro reserva N vagas, então o sistema deve confirmar a reserva na hora e reduzir as vagas disponíveis em N. |
| RF07 | Dado que duas pessoas tentam reservar a última vaga ao mesmo tempo, quando ambas confirmam, então apenas uma reserva deve ser aceita e a outra deve receber a mensagem de que não há vagas suficientes. |
| RF08 | Dado que o passageiro tem reserva confirmada, quando ele abre a reserva, então o sistema deve exibir o valor total (vagas × valor por passageiro), a chave Pix com botão "copiar" e um link `wa.me` para o WhatsApp do motorista. |
| RF08 | Dado que a viagem é sem divisão de custos, quando o passageiro abre a reserva, então o sistema deve exibir "Carona gratuita" e ocultar a chave Pix. |
| RF08 | Dado que um motorista tem passageiros confirmados, quando ele abre a viagem, então o sistema deve listar nome, foto e link de WhatsApp de cada passageiro. |
| RF09 | Dado que um usuário informa um e-mail de domínio institucional reconhecido, quando ele clica no link de confirmação, então o sistema deve marcar o perfil como verificado e exibir o selo "Estudante <Faculdade> · <Curso>". |
| RF09 | Dado que um usuário informa um e-mail de domínio não institucional, quando ele submete, então o sistema deve recusar a verificação e explicar o motivo. |
| RF09 | Dado que um usuário não é verificado, quando ele usa a plataforma, então ele deve poder anunciar, buscar e reservar normalmente, só que sem o selo. |
| RF09 | Dado que o passageiro é verificado e marca "só da minha faculdade", quando ele busca, então o sistema deve exibir apenas viagens de motoristas verificados no mesmo domínio institucional. |
| RF10 | Dado que o usuário cadastrou as duas cidades, quando ele acessa a página inicial, então o sistema deve listar as próximas viagens entre elas nos dois sentidos. |
| RF10 | Dado que o usuário não cadastrou as cidades, quando ele acessa a página inicial, então o sistema deve convidá-lo a cadastrar a rota. |
| RF11 | Dado que o motorista informa distância, consumo, preço do combustível, pedágios e vagas, quando ele pede o cálculo, então o sistema deve exibir o valor sugerido por passageiro e o detalhamento da conta. |
| RF11 | Dado que o motorista define um valor por passageiro acima do sugerido pela calculadora, quando ele salva, então o sistema deve exibir um aviso de que caronas devem apenas dividir custos. |
| RF12 | Dado que o passageiro cancela uma reserva, quando confirma, então o sistema deve liberar as vagas e notificar o motorista. |
| RF12 | Dado que o motorista cancela uma viagem ou ocorrência, quando confirma, então o sistema deve cancelar todas as reservas dela e notificar os passageiros. |
| RF12 | Dado que o motorista remove um passageiro, quando confirma, então o sistema deve liberar a vaga e notificar o passageiro. |
| RF13 | Dado que um passageiro reserva uma vaga, quando a reserva é confirmada, então o motorista deve receber um e-mail com nome, vagas e link da viagem, e o passageiro deve receber um e-mail com valor, Pix e contato do motorista. |
| RF13 | Dado que uma reserva ou viagem é cancelada, quando o cancelamento é processado, então a outra parte deve receber um e-mail em até 5 minutos. |
| RF14 | Dado que um passageiro escolhe "fixar vaga cativa" em uma viagem recorrente, quando ele confirma, então o sistema deve reservar sua vaga na ocorrência atual e em todas as ocorrências futuras geradas para aquela regra. |
| RF14 | Dado que uma nova ocorrência de viagem recorrente é gerada pelo job diário, quando a ocorrência é salva, então o sistema deve criar automaticamente as reservas para todos os passageiros com vaga cativa ativa. |
| RF14 | Dado que um passageiro cancela sua vaga cativa, quando ele confirma, então o sistema deve liberar suas vagas nas ocorrências futuras e não gerar mais reservas automáticas nas próximas semanas. |
| RF18 | Dado que um motorista acabou de anunciar uma viagem, quando ele toca em "Compartilhar no WhatsApp", então o WhatsApp deve abrir com a mensagem pronta e o link da viagem. |
| RF18 | Dado que alguém abre o link de uma viagem sem estar logado, quando a página carrega, então deve ver os detalhes e, ao tentar reservar, ser levado ao login e voltar para a viagem depois. |
| RF18 | Dado que a viagem não tem mais vagas, quando alguém abre o link, então a tela deve informar que a viagem está lotada. |

## 7. Decisões de escopo
Revisadas com as evidências da Entrega 2 (revisão 4, seção 15). Detalhes em `trabalho-pratico/entrega-03/entrega-03.md`, seção 6.

| Req. | Prior. | Por quê |
|---|---|---|
| RF01 | MUST | Essencial para qualquer interação com a plataforma e para identificar os usuários. |
| RF02 | MUST | WhatsApp e Pix são indispensáveis, porque contato e pagamento acontecem fora do app. Curso e cidade natal apoiam a escolha por afinidade, como as pessoas já escolhem (P01, P02, P05). |
| RF03 | MUST | Sem oferta não há produto. O valor é digitado; a calculadora ficou para depois. |
| RF04 | SHOULD | Combina com a rotina quinzenal (38% do questionário), mas não é necessária para testar H4, e "rota repetida" é o critério da fiscalização (H5 ainda não testada). |
| RF05 | MUST | A dor nº 1 é achar carona no dia e horário certos (42%). As datas próximas atacam essa dor; o filtro por faculdade saiu com a verificação. |
| RF06 | MUST | O passageiro escolhe por horário, preço e afinidade. |
| RF07 | MUST | Ação principal do passageiro. Com a confirmação automática, o MVP não precisa de um fluxo de aprovação. |
| RF08 | MUST | Pagamento e comunicação acontecem fora do app. Sem isso, as duas pessoas não conseguem combinar a viagem. |
| RF09 | SHOULD | Confiança não é a dor (19%): as pessoas a resolvem viajando com conhecidos. Vira apoio para quem não é da rede do motorista. |
| RF10 | COULD | Conveniência; a busca já resolve. |
| RF11 | SHOULD | "Preço combinado antes" não apareceu como dor; os motoristas já dividem igualmente ou pelo gasto. |
| RF12 | SHOULD | Imprevistos acontecem, mas não é preciso cancelar para testar H4. Entra depois da E4. |
| RF13 | SHOULD | No teste, o motorista acompanha pelo app e pelo WhatsApp. Entra junto com o RF12. |
| RF14 | SHOULD | Depende do RF04. |
| RF15 | SHOULD | Sobe de prioridade se a busca vazia aparecer nos testes do MVP. |
| RF16 | COULD | A confiança hoje vem da rede de conhecidos. |
| RF17 | COULD | A conversa já acontece no WhatsApp (RF08). |
| RF18 | MUST | O grupo de WhatsApp é o canal nº 1 (35%) e o concorrente a vencer: o app alimenta o grupo em vez de competir com ele. |

## 8. Fora do escopo
- Processamento de pagamentos no app: a plataforma só exibe o valor e a chave Pix.
- Avaliações e reputação: no MVP, a confiança vem da rede de conhecidos e do perfil (curso e cidade natal).
- Chat interno: a comunicação é pelo WhatsApp (RF08).
- Notificações push: depois do MVP, só e-mail (RF13).
- Aprovação manual de reservas: a confirmação é automática (RN06). Revisar se as entrevistas com motoristas mostrarem o contrário.
- Mapas e rastreamento em tempo real, e cálculo automático de distância por API de mapas.
- Rotas acima de cerca de 300 km: a dor desse público é o preço do ônibus, outro problema.

## 9. Premissas
- Os usuários estão familiarizados com Pix e WhatsApp e dispostos a usá-los.
- O público vê os grupos de carona do WhatsApp todos os dias, então um link compartilhado lá chega a quem procura.
- Uma boa responsividade web basta para a experiência mobile, sem app nativo no MVP.
- Na calculadora (RF11), o motorista informa manualmente distância, preço do combustível e pedágios.

## 10. Riscos
| Risco | Impacto | Mitigação |
|---|---|---|
| Poucos motoristas no início, com poucas viagens e passageiros desistindo. | ALTO | Lançar em 1 ou 2 universidades e rotas; convidar pessoalmente motoristas que já oferecem carona em grupos de WhatsApp; as viagens recorrentes mantêm a oferta visível. |
| Golpes ou erros no pagamento fora do app. | MEDIO | Orientação clara na tela da reserva; aviso de responsabilidade; canal de denúncia por e-mail. |
| Caracterização de transporte remunerado. | ALTO | Lembrete de divisão de custos no anúncio (RF03) e, depois, aviso de valor acima do custo na calculadora (RF11); recorrência fora do MVP até testar H5 com motoristas; termos de uso claros; consulta jurídica antes do lançamento público. |
| Domínios institucionais variados ou difíceis de validar (RF09, depois do MVP). | BAIXO | Começar com uma lista de domínios das universidades-alvo; verificação opcional; aprovação manual para casos específicos. |
| Prazo curto até a E4 (10/11), com um único desenvolvedor. | ALTO | MVP reduzido de 13 para 8 RFs MUST na revisão 4. Se ainda apertar: datas próximas viram só o aviso de "nenhuma viagem no dia"; curso e cidade natal ficam só no perfil. |
| No-show de passageiros ou desistência de motoristas. | MEDIO | Notificação por e-mail no cancelamento; política de cancelamento a definir (ver perguntas em aberto). |

## 11. Padrões do projeto
### 11.1 Idioma
- **Domínio em português, sem acento:** entidades, variáveis, funções e tabelas usam os termos do glossário abaixo (`viagem`, não `trip`; `reserva`, não `booking`). O código fala a língua do negócio.
- **Termos técnicos consagrados ficam em inglês:** `id`, `props`, `handler`, `middleware`, `DATABASE_URL`.
- **Commits, PRs, documentação e textos da interface:** português do Brasil.

### 11.2 Glossário do domínio
Todo termo do negócio tem **um** nome no código. Termo novo entra aqui antes de entrar no código.

| Termo | No código | Tabela | Observação |
|---|---|---|---|
| Viagem | `Viagem` | `viagens` | Única ou ocorrência gerada por uma viagem recorrente. |
| Reserva | `Reserva` | `reservas` | Confirmada automaticamente (RN06). |
| Viagem recorrente | `ViagemRecorrente` | `viagens_recorrentes` | Regra semanal ou quinzenal que gera as `viagens` das próximas 4 semanas. |
| Usuário | `Usuario` | `usuarios` | Motorista e passageiro são papéis do mesmo usuário, não tabelas. |
| Motorista / Passageiro | `motorista / passageiro` | — | Nomes de papel: `viagens.motorista_id`, `reservas.passageiro_id`. |
| Vaga | `vagas` | — | Atributo: `vagas_total` na viagem; vagas livres são calculadas, não gravadas. |
| Cidade | `Cidade` | `cidades` | Origem, destino, cidade natal e cidade de estudo apontam para cá. |
| Faculdade | `Faculdade` | `faculdades` | Instituição de ensino superior do cadastro e-MEC; o `id` é o código dela no e-MEC. As cidades onde tem curso presencial ficam em `faculdades_cidades`. |
| Minha rota | `rota` | — | `usuarios.cidade_natal_id` + `usuarios.cidade_estudo_id`. |
| Verificação universitária | `VerificacaoUniversitaria` | `verificacoes_universitarias` | Selo = verificação confirmada. |
| Domínio institucional | `DominioInstitucional` | `dominios_institucionais` | Domínios de e-mail aceitos na verificação (ex.: `ufla.br`). |
| E-mail pendente | `EmailPendente` | `emails_pendentes` | Saída de e-mails com novas tentativas (RF13). |
| Divisão de custos | `divisaoDeCustos` | — | Valor por passageiro em `preco_centavos`. |
| Vaga cativa (SHOULD) | `VagaCativa` | `vagas_cativas` | Reserva automática em toda ocorrência de uma viagem recorrente. |
| Pedido de carona (SHOULD) | `PedidoDeCarona` | `pedidos_de_carona` |  |

### 11.3 Nomenclatura no código
| Elemento | Padrão | Exemplo |
|---|---|---|
| Variáveis | camelCase, nome completo, sem abreviação | `viagemAtual`, `vagasLivres` |
| Booleanos | prefixo `esta`, `tem`, `pode` ou `deve` | `estaVerificado`, `temVagas`, `podeCancelar` |
| Funções | camelCase, começam com verbo no infinitivo | `criarViagem()`, `buscarViagemPorId()` |
| Tipos, classes e interfaces | PascalCase, sem prefixo `I` | `Viagem`, `CriarViagemEntrada` |
| Constantes | UPPER_SNAKE_CASE | `LIMITE_POR_PAGINA` |
| Enums | tipo em PascalCase, valores em UPPER_SNAKE_CASE | `StatusReserva.CANCELADA` |
| Valores monetários | **sempre inteiro em centavos**, sufixo `Centavos` | `precoCentavos` / `preco_centavos` |
| Datas e horas | gravadas em UTC; instante termina em `Em` | `partidaEm`, `criadoEm` |
| Rotas de API | kebab-case, plural, sem verbo | `GET /api/viagens/:id` |
| Campos JSON da API | camelCase | `viagemId`, `criadoEm` |
| Variáveis de ambiente | UPPER_SNAKE_CASE, prefixo do serviço | `DATABASE_URL`, `SMTP_HOST` |

### 11.4 Arquivos e pastas
| Elemento | Padrão | Exemplo |
|---|---|---|
| Pastas | kebab-case, organizadas **por funcionalidade**, não por camada | `src/features/viagens/` |
| Componentes de interface | PascalCase, um componente por arquivo | `CartaoViagem.tsx` |
| Demais arquivos de código | kebab-case | `calcular-divisao.ts`, `viagem-servico.ts` |
| Testes | mesmo nome + `.test`, ao lado do arquivo testado | `calcular-divisao.test.ts` |
| Utilitários genéricos | `lib/utils/`, um arquivo por assunto | `lib/utils/moeda.ts`, `lib/utils/telefone.ts` |
| Decisões de arquitetura | `docs/adr/NNNN-titulo.md` | `docs/adr/0001-escolha-da-stack.md` |

### 11.5 Banco de dados e migrations
| Elemento | Padrão | Exemplo |
|---|---|---|
| Tabelas | snake_case, plural | `viagens`, `reservas` |
| Colunas | snake_case, singular | `vagas_total`, `preco_centavos` |
| Chave primária | `id` | `id` |
| Chave estrangeira | `<entidade>_id` | `viagem_id` |
| Índices | `idx_<tabela>_<colunas>` | `idx_reservas_viagem_id` |
| Restrições únicas | `uq_<tabela>_<colunas>` | `uq_usuarios_email` |
| Auditoria | toda tabela tem `criado_em` e `atualizado_em` (UTC) | `criado_em timestamptz not null` |
| Exclusão lógica | `removido_em` quando o histórico importa | `removido_em timestamptz null` |

**Nome das migrations:** `<prefixo da ferramenta>_<verbo>_<objeto>`, em snake_case e português. Verbos: `criar`, `adicionar`, `remover`, `renomear`, `alterar`. Nunca aceitar o nome aleatório gerado pela ferramenta; passar o nome explicitamente.

```text
0001_criar_tabela_viagens
0002_criar_tabela_reservas
0003_adicionar_preco_centavos_em_viagens
0004_criar_indice_reservas_viagem_id
```

- Uma mudança lógica por migration.
- Migration aplicada em qualquer ambiente compartilhado **nunca é editada**: corrige-se com uma nova.
- Toda migration tem reversão, ou o PR explica por que não tem.
- Dados iniciais ficam em *seeds*, separados das migrations, e nunca contêm dados pessoais reais.

### 11.6 Fluxo de trabalho (Git)
| Branch | Papel | Regra |
|---|---|---|
| `main` | releases estáveis | protegida; só recebe PR vindo da `develop` |
| `develop` | integração | protegida; todo trabalho parte daqui e volta por PR |
| `feature/<req>-<descricao>` | funcionalidade nova | criada a partir da `develop`; curta (poucos dias) |
| `fix/<descricao>` | correção | criada a partir da `develop` |

Nome de branch em kebab-case, sem acento, com o código do requisito quando houver: `feature/rf03-anunciar-viagem-unica`, `fix/reserva-duplicada`.

```bash
git checkout develop && git pull
git checkout -b feature/rf03-anunciar-viagem-unica
# implementar + commitar
git push -u origin feature/rf03-anunciar-viagem-unica
# PR: feature/rf03-anunciar-viagem-unica -> develop  (squash merge)
# release: PR develop -> main + tag vX.Y.Z (SemVer)
```

### 11.7 Commits e pull requests
- **Formato:** `tipo(escopo): descrição`, com a descrição no infinitivo, em minúsculas, sem ponto final, com no máximo 72 caracteres e o código do requisito quando houver.
- **Tipos:** `feat`, `fix`, `refactor`, `style`, `docs`, `test`, `chore`.
- **Exemplos:** `feat(viagem): anunciar viagem única (RF03)` · `fix(reserva): impedir registro duplicado`.
- **Um commit, uma intenção:** refatoração e funcionalidade não se misturam.
- **PR:** título no mesmo formato. A descrição diz o que muda, por quê, quais RF/RN atende, como testar e traz print em 320px quando mexer na interface.
- **Merge:** CI verde e pelo menos 1 aprovação (quando houver mais de uma pessoa no time).

### 11.8 Definição de pronto
Um requisito só é considerado pronto quando:

- [ ] todos os seus critérios de aceitação passam;
- [ ] regras de negócio novas têm teste automatizado;
- [ ] a tela funciona em 320px e no desktop;
- [ ] lint e checagem de tipos passam sem erros;
- [ ] `.env.example` foi atualizado se surgiu variável nova;
- [ ] a migration foi revisada e é reversível;
- [ ] o PR foi revisado e mesclado na `develop`.

### 11.9 Proibido
| Proibição | Por quê |
|---|---|
| Commit ou push direto na `main` ou na `develop` | todo código entra por PR revisado |
| `git push --force` na `main`/`develop` | reescreve o histórico de todo mundo; na própria branch, só `--force-with-lease` |
| Commitar `.env`, senhas, tokens ou chaves | segredo vazado no Git é segredo público; use variáveis de ambiente |
| Editar migration já aplicada | os ambientes divergem sem ninguém perceber |
| Mesclar com CI vermelho | quebra a `develop` para todo o time |
| Dinheiro em ponto flutuante | `0.1 + 0.2 != 0.3`; use centavos inteiros |
| Dados pessoais em logs, URLs ou mensagens de erro | LGPD: telefone, Pix e e-mail não saem do lugar onde devem ser exibidos |
| Regra de negócio validada só no front-end | o servidor é a fonte da verdade |
| `console.log`/`print` de debug, código comentado ou TODO sem issue na `develop` | ruído que ninguém limpa depois |
| Dependência nova sem justificativa no PR | cada pacote é superfície de ataque e manutenção |

### 11.10 Decisões da stack (Kotlin + Spring Boot + Vue 3 + PostgreSQL)
| Tema | Recomendação |
|---|---|
| Backend | Kotlin 2.3 + Spring Boot 4.1 (Web MVC, Data JPA, Validation, Security, Session JDBC, Mail) com Gradle Kotlin DSL e Java 21. |
| Frontend | Vue 3.5 + Vite 8 + TypeScript, Vue Router 5 e Pinia 4; Tailwind CSS para a responsividade mobile-first (RNF03). |
| Repositório | Um repositório com `backend/` e `frontend/`; CI roda os dois em jobs separados. |
| Arquivos Kotlin (exceção ao 11.4) | Arquivo com o mesmo nome da classe, em PascalCase (`ViagemService.kt`); pacotes em minúsculas por funcionalidade (`...viagem`, `...reserva`). Vale sobre a regra de kebab-case. |
| Arquivos Vue | Componentes `.vue` em PascalCase (`CartaoViagem.vue`); composables com prefixo `use` (`useViagens.ts`); demais arquivos em kebab-case. |
| Migrations (Flyway) | Nome `V001__criar_tabela_viagens.sql` (o Flyway exige `V<versão>__`); `ddl-auto=validate`, nunca `update`. |
| Última vaga (RF07) | Reserva em transação com `SELECT ... FOR UPDATE` na viagem (ou `@Version`) para impedir reserva dupla. |
| Autenticação | Spring Security com sessão em cookie httpOnly guardada no Postgres (Spring Session JDBC) + proteção CSRF; front e API na mesma origem, servidos pela mesma imagem Docker (ADR 0005). Confirmação de e-mail institucional por token (RF09). |
| E-mail e agendamento | Spring Mail via SMTP de provedor transacional (RF13); `@Scheduled` diário para publicar ocorrências recorrentes (RF04), com ShedLock se houver mais de uma instância. |
| Testes e qualidade | JUnit 5 + MockK + Testcontainers (Postgres real) no backend; Vitest + Vue Test Utils no front; ktlint/detekt e ESLint + Prettier bloqueando o CI. |

## 12. Perguntas em aberto
- Quais universidades e domínios entram na lista inicial de verificação?
- Qual preço de combustível a calculadora sugere por padrão (valor fixo, digitado pelo motorista ou tabela da ANP)?
- Haverá um canal de suporte ou denúncia para problemas durante a viagem ou com outros usuários?
- Qual será a política de no-show e de cancelamento em cima da hora? Haverá alguma penalidade ou só um registro?
- O motorista pode editar uma viagem recorrente (horário, vagas) depois de publicada? Isso afeta as ocorrências que já têm reservas?

## 13. Checklist do MVP
- [x] RF01 — Cadastro e Login de Usuários
- [ ] RF02 — Perfil do Usuário
- [ ] RF03 — Anunciar Viagem Única
- [ ] RF05 — Buscar Viagens
- [ ] RF06 — Visualizar Detalhes da Viagem
- [ ] RF07 — Reservar Vaga (confirmação automática)
- [ ] RF08 — Exibir Valor, Chave Pix e Contato após a Reserva
- [ ] RF18 — Compartilhar Viagem no WhatsApp

## 14. Pontos de atenção
> [!warning] Escopo
> - 8 de 18 RFs são MUST (44%), todos no fluxo principal. O que ficou de fora espera o resultado dos testes do MVP.
> - H5 (motoristas aceitam anunciar apesar da fiscalização) ainda não tem evidência primária: entrevistas complementares na issue #34.

## 15. Histórico de revisões
| Revisão | Data | Resumo |
|---|---|---|
| 1 | — | versão inicial gerada pelo Agente Analista de Requisitos |
| 2 | 29/09/2026 | escopo do MVP enxugado |
| 3 | 29/09/2026 | padrões do projeto e novo layout do documento |
| 4 | 15/10/2026 | escopo revisto com as evidências da Entrega 2 (issues #12 e #69) |

**Revisão 4: pivô com as evidências da Entrega 2** (formato da seção 10 do enunciado):

| | |
|---|---|
| **Hipótese original** | Viagens recorrentes com preço transparente, entre pessoas da mesma faculdade, resolvem a volta para casa melhor que os grupos de WhatsApp; a confiança (verificação universitária) é o principal diferencial |
| **Evidências** | 6 entrevistas e 26 respostas válidas ao questionário: horário é a dor nº 1 (42%); confiança, só 19%; 6 de 7 usuários de aplicativo reclamam do horário; 35% acham carona em grupo de WhatsApp |
| **Aprendizado** | O problema é o encontro entre oferta e procura na mesma rota e data, não a segurança |
| **Decisão** | Prosseguir com ajustes |
| **Alteração** | RF04, RF09, RF11, RF12 e RF13 saem do MVP (SHOULD); RF10 vira COULD; RF05 ganha datas próximas e perde o filtro por faculdade; RF02 e RF06 ganham curso e cidade natal; RF18 (compartilhar no WhatsApp) entra como MUST; RN04 aceita recorrência quinzenal; métricas de sucesso trocadas por métricas do teste com usuários |

**O que mudou desde a versão inicial (revisões 1 a 3):**

- **Padrões do projeto adicionados (seção 11):** idioma, glossário, nomenclatura, arquivos, migrations, fluxo Git, commits/PRs, definição de pronto e proibições.
- **Stack definida:** Kotlin + Spring Boot + Vue 3 + PostgreSQL (seção 11.10).
- **Viagem recorrente promovida ao MVP** (RF04): "toda sexta às 17h para Perdões" é o núcleo do produto.
- **Confirmação automática da reserva** (RF07/RN06); o motorista pode remover um passageiro.
- **Notificações só por e-mail** (RF13); push fica fora do MVP.
- **Requisitos fundidos:** filtro por faculdade na Busca (RF05); verificação + selo (RF09); cancelamento em Minhas viagens (RF12).
- **Contato após a reserva** (RF08/RN07): WhatsApp e Pix só aparecem para quem reservou.
- **Verificação universitária opcional** (RF09/RN03); **vaga cativa** subiu para SHOULD (RF14).
- **Ordem de corte se o prazo apertar:** RF10 (Minha rota) sai primeiro; depois RF11 vira valor digitado.

---
*Gerado pelo Agente Analista de Requisitos (Gemini). Próximo passo: `ai-arquiteto` / `modelar.sh` com base no escopo MVP.*
