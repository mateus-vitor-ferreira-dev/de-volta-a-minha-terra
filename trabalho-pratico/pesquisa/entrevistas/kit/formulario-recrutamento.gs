/**
 * Cria no seu Google Drive o formulário curto para recrutar entrevistados (E2).
 *
 * Como usar:
 * 1. Abra https://script.google.com, crie um projeto novo e cole este arquivo inteiro.
 * 2. Clique em Executar (função criarFormulario) e autorize o acesso à sua conta.
 * 3. Os links do formulário e da planilha de respostas aparecem em "Registro de execução".
 *
 * Dados pessoais (enunciado, seção 22): o formulário só pede primeiro nome e WhatsApp,
 * e só de quem topou a conversa, para marcar. Os números ficam na planilha do Google,
 * nunca no repositório, e devem ser apagados quando as entrevistas acabarem.
 */
function criarFormulario() {
  const form = FormApp.create('Como você volta para casa?')
    .setDescription(
      'Pesquisa de um trabalho de Empreendedorismo da UFLA sobre como os estudantes ' +
        'que moram longe voltam para casa. Leva 1 minuto.',
    )
    .setCollectEmail(false)
    .setShowLinkToRespondAgain(false)
    .setConfirmationMessage('Obrigado! Se você deixou seu WhatsApp, logo alguém do grupo te chama.');

  // Conta institucional (UFLA) exige login do mesmo domínio por padrão; quem recebe o link no grupo desistiria
  try {
    form.setRequireLogin(false);
  } catch (erro) {
    // Conta pessoal do Google: a opção não existe e o formulário já é aberto a todos
  }

  // Seção 1: filtro do público
  const publico = form
    .addMultipleChoiceItem()
    .setTitle('Você estuda na UFLA e é de outra cidade?')
    .setRequired(true);

  // Seção 2: as perguntas
  const perguntas = form.addPageBreakItem().setTitle('Suas viagens');
  form
    .addMultipleChoiceItem()
    .setTitle('Com que frequência você vai para a sua cidade?')
    .setRequired(true)
    .setChoiceValues(['Toda semana', 'A cada 15 dias', 'Uma vez por mês', 'Menos que isso']);
  form
    .addMultipleChoiceItem()
    .setTitle('Você tem carro em Lavras?')
    .setRequired(true)
    .setChoiceValues(['Não', 'Sim, e costumo levar gente', 'Sim, mas não levo gente']);
  const topa = form
    .addMultipleChoiceItem()
    .setTitle('Toparia uma conversa de 5 minutos sobre as suas viagens?')
    .setRequired(true);

  // Seção 3: contato, só para quem topou
  const contato = form
    .addPageBreakItem()
    .setTitle('Deixa seu WhatsApp que a gente te chama')
    .setHelpText('Usamos só para marcar a conversa e apagamos depois do trabalho. Não compartilhamos com ninguém.');
  form.addTextItem().setTitle('Como podemos te chamar?').setHelpText('Só o primeiro nome.');
  form
    .addTextItem()
    .setTitle('WhatsApp com DDD')
    .setRequired(true)
    .setValidation(
      FormApp.createTextValidation()
        .requireTextMatchesPattern('^\\(?\\d{2}\\)?[\\s-]?9?\\s?\\d{4}[\\s-]?\\d{4}$')
        .setHelpText('Digite com DDD, por exemplo (35) 99999-1234')
        .build(),
    );

  // Seção 4: para quem não é do público. A quebra antes dela encerra a seção de contato.
  const foraDoPublico = form
    .addPageBreakItem()
    .setTitle('Obrigado!')
    .setHelpText('Esta pesquisa é só para estudantes da UFLA que moram longe de casa.')
    .setGoToPage(FormApp.PageNavigationType.SUBMIT);

  publico.setChoices([publico.createChoice('Sim', perguntas), publico.createChoice('Não', foraDoPublico)]);
  topa.setChoices([
    topa.createChoice('Sim', contato),
    topa.createChoice('Não', FormApp.PageNavigationType.SUBMIT),
  ]);

  const planilha = SpreadsheetApp.create('Respostas: Como você volta para casa?');
  form.setDestination(FormApp.DestinationType.SPREADSHEET, planilha.getId());

  Logger.log('Link para enviar: ' + form.getPublishedUrl());
  Logger.log('Editar o formulário: ' + form.getEditUrl());
  Logger.log('Planilha de respostas: ' + planilha.getUrl());
}
