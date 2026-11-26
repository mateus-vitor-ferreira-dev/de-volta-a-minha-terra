# Cronograma de testes do MVP

**Projeto:** De volta à minha terra  
**Período:** 07/11/2026 a 10/11/2026  
**Base:** requisitos, revisão 4; validação da Entrega 4 na rota piloto Lavras ⇄ Guapé.

## Objetivo

Verificar se motoristas conseguem publicar e compartilhar uma carona e se passageiros conseguem encontrá-la para a data desejada, reservar uma vaga e combinar o pagamento diretamente com o motorista. O teste mede a entrega de valor — encontrar uma carona adequada com menos esforço que procurar nos grupos de WhatsApp — e não apenas se as telas abrem.

## Escopo

O teste cobre os oito requisitos funcionais MUST da revisão 4: RF01, RF02, RF03, RF05, RF06, RF07, RF08 e RF18. O percurso principal é:

**Motorista se cadastra ou entra → completa o perfil → publica uma viagem única → compartilha o link no WhatsApp → passageiro encontra a viagem por rota e data → confere os detalhes → reserva → vê o valor, o Pix e o contato do motorista.**

Não bloquear a validação da E4 por funcionalidades SHOULD/COULD — como recorrência, verificação universitária, calculadora, cancelamento e notificações por e-mail. Pagamentos são feitos fora da plataforma; o teste não deve realizar nem solicitar transferências reais.

## Cronograma

| Data | Atividade | Responsável sugerido | Resultado esperado |
|---|---|---|---|
| **07/11 (sáb.)** | Preparar o ambiente publicado; confirmar acesso pelo celular e HTTPS; criar roteiro e ficha de observação; recrutar participantes do público-alvo; combinar a rota Lavras ⇄ Guapé e viagens de teste com motoristas. | Equipe | Ambiente acessível, roteiro pronto e sessões confirmadas. |
| **08/11 (dom.)** | Rodar smoke test e regressão interna do fluxo completo; conferir dados de teste, permissões e mensagens de erro; verificar a interface em 320 px e em um celular comum. Resolver bloqueadores antes das sessões. | Equipe | Candidato a teste estável; lista de defeitos priorizada. |
| **09/11 (seg.)** | Conduzir sessões individuais, sem ensinar o caminho. Observar pelo menos 5 passageiros e testar a publicação com pelo menos 2 motoristas reais. Registrar tempo, conclusão, erros, pedidos de ajuda e percepção de valor. | Um integrante por sessão | Métricas observadas e problemas reproduzíveis, sem dados pessoais desnecessários. |
| **10/11 (ter.)** | Corrigir bloqueadores; repetir os casos afetados e o percurso crítico; conferir métricas e evidências; registrar limitações e mudanças para a Entrega 4. | Equipe | Decisão de pronto, evidências organizadas e documento da E4 atualizado. |

Se uma falha crítica não puder ser corrigida e retestada até 10/11, registrar o fluxo como **não validado**; não contar uma demonstração guiada ou uma tentativa incompleta como sucesso.

## Roteiro de verificação

| Prioridade | Cenário | Resultado esperado / evidência |
|---|---|---|
| **P0** | Criar conta, entrar e sair; tentar entrar com credenciais inválidas. | Conta criada e sessão iniciada; erro compreensível para credenciais inválidas; logout encerra o acesso. |
| **P0** | Completar e editar o perfil de motorista e passageiro. | Nome, WhatsApp, curso, cidade natal e chave Pix podem ser informados conforme o papel; dados salvos aparecem após reabrir o perfil. |
| **P0** | Publicar uma viagem única com origem, destino, data/hora, ponto público de encontro, vagas e valor ou carona gratuita. | Viagem publicada e visível; campos obrigatórios e chave Pix ausente quando há divisão de custos são tratados com orientação clara. |
| **P0** | Compartilhar a viagem pelo WhatsApp e abrir o link em uma sessão sem login. | Mensagem contém rota, data/hora, ponto de encontro, vagas, valor e link; detalhes abrem e, ao reservar, o usuário é direcionado ao login e retorna à viagem. |
| **P0** | Buscar por origem, destino e data com viagens na data, sem viagem no dia mas com opções até 2 dias antes/depois, e sem resultados. | Resultados com vagas aparecem ordenados por horário; datas próximas são destacadas; busca vazia explica que nada foi encontrado. |
| **P0** | Abrir detalhes antes de reservar. | Exibe motorista, rota, data/hora, vagas e valor; não expõe WhatsApp nem chave Pix antes da reserva confirmada. |
| **P0** | Reservar uma ou mais vagas; tentar reservar acima do disponível e simular duas tentativas para a última vaga. | Reserva é confirmada imediatamente, vagas restantes são atualizadas e não há excesso de reservas; na disputa da última vaga, só uma tentativa é aceita. |
| **P0** | Abrir a reserva confirmada como passageiro e a viagem como motorista. | Passageiro vê total, botão de copiar Pix e WhatsApp do motorista; em carona gratuita, vê essa indicação sem Pix. Motorista vê o contato do passageiro reservado. |
| **P1** | Conferir páginas principais em largura de 320 px e testar ações com teclado/toque. | Sem rolagem horizontal; botões, textos e formulários continuam utilizáveis. Registrar pontuação Lighthouse Mobile das páginas críticas quando possível. |
| **P1** | Conferir as rotas críticas no ambiente publicado. | Tráfego em HTTPS; busca, anúncio e reserva respondem sem erro. Medir p95 e comparar com o alvo de < 500 ms, registrando amostra e ambiente. |

P0 representa risco de impedir a proposta de valor ou expor dados; P1 representa qualidade importante que deve ser registrada e priorizada. Nenhum dado pessoal real deve ser usado em contas de demonstração. Nos testes com pessoas, explicar o propósito acadêmico, pedir consentimento e identificar registros como “Participante 1”, sem publicar nomes, telefones ou chaves Pix.

## Teste de usabilidade com participantes

### Participantes e tarefas

- **Passageiros:** pelo menos 5 pessoas do público-alvo, preferencialmente estudantes que fazem a rota piloto ou uma rota semelhante. Para calcular a métrica de busca e reserva, cada uma deve executar a tarefa individualmente e sem ajuda.
- **Motoristas:** pelo menos 2 motoristas reais devem publicar viagens reais na rota piloto. Podem participar também como passageiros, se isso fizer sentido, mas as duas evidências são contabilizadas separadamente.
- **Tarefa do passageiro:** “Você precisa ir de Lavras para Guapé em [data combinada]. Encontre uma opção adequada e reserve uma vaga. Avise quando tiver terminado.”
- **Tarefa do motorista:** “Publique sua próxima viagem entre Lavras e Guapé e compartilhe o anúncio no grupo/canal de WhatsApp que você costuma usar.”
- Não mostrar previamente a sequência de telas, não completar ações pelo participante e evitar perguntas que sugiram a resposta. Se houver bloqueio, observar primeiro; depois da tentativa, perguntar o que esperava encontrar.

### Indicadores de sucesso

| Indicador | Meta | Como registrar |
|---|---|---|
| Passageiros que encontram e reservam uma carona para a data pedida em menos de 2 minutos, sem ajuda | **≥ 4 de 5** | Tempo cronometrado da busca até a confirmação; sucesso só conta se a reserva for efetivamente confirmada. |
| Motoristas que publicam viagens reais na rota piloto | **≥ 2** | Publicação visível no sistema, com autorização do motorista. |
| Participantes que apontam uma vantagem concreta sobre o grupo de WhatsApp | **≥ 3 de 5** | Anotar a vantagem nas palavras do participante após a tarefa, sem sugerir opções. |
| Tarefa “anunciar viagem” e “reservar vaga” concluída sem ajuda | **≥ 90%**, conforme RNF04 | Registrar conclusão e intervenções separadamente; informar o denominador. |
| Reserva a partir dos resultados da busca | **Até 3 toques**, conforme RNF04 | Contar toques/cliques do resultado da busca à confirmação, sem contar autenticação inicial. |

As metas são critérios de decisão, não resultados presumidos. Se a amostra disponível não permitir calcular algum indicador, reportar a limitação e não afirmar que a meta foi atingida.

## Registro e decisão

Para cada sessão, anotar somente: identificador anônimo, papel, dispositivo/largura de tela, tarefa, horário de início e fim, conclusão, ajuda necessária, erros observados e comentário espontâneo relevante. Não gravar áudio/vídeo sem consentimento explícito.

Classificar defeitos:

- **Bloqueador:** impede cadastro/login, publicação, busca, reserva ou acesso ao contato após reserva; causa reserva excedente; ou revela Pix/WhatsApp a quem não tem reserva confirmada. Corrigir antes da entrega ou declarar o fluxo não validado.
- **Alto:** impede concluir uma tarefa sem ajuda, gera informação incorreta de rota/data/vagas/preço ou torna a tela inutilizável no celular. Corrigir antes da entrega se afetar o percurso principal.
- **Moderado/baixo:** atrito visual ou melhoria que não impede a tarefa. Registrar e priorizar depois da E4.

Considerar a validação do MVP concluída somente quando o percurso crítico passar na regressão, não houver bloqueadores abertos e os resultados das sessões estiverem registrados — inclusive quando as metas não forem atingidas. Qualquer ajuste feito após as sessões deve ser retestado nos cenários afetados antes de ser apresentado como resolvido.
