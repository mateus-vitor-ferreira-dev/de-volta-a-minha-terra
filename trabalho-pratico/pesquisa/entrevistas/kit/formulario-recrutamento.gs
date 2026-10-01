/**
 * Formulário curto para recrutar entrevistados (E2) e sua planilha de respostas.
 *
 * Como usar:
 * 1. Abra https://script.google.com, crie um projeto novo e cole este arquivo inteiro.
 * 2. Escolha a função e clique em Executar, autorizando o acesso à sua conta:
 *    - atualizarFormulario: acrescenta as perguntas novas ao formulário que já está no ar
 *      (ID_DO_FORMULARIO), sem perder as respostas que já chegaram. Rode uma vez só.
 *    - criarFormulario: cria do zero um formulário novo e a planilha dele.
 * 3. Os links aparecem em "Registro de execução".
 *
 * As perguntas são sobre o que já aconteceu (a última viagem, os últimos 3 meses), nunca
 * "você usaria…?", e não falam do aplicativo, como no roteiro. Cada uma ajuda a medir uma
 * hipótese da entrevista (H1 a H6 em entrevista.html) e a escolher quem entrevistar.
 *
 * Dados pessoais (enunciado, seção 22): o formulário só pede primeiro nome e WhatsApp,
 * e só de quem topou a conversa, para marcar. Os números ficam na planilha do Google,
 * nunca no repositório, e devem ser apagados quando as entrevistas acabarem.
 */

/** Formulário no ar, o mesmo do link "Editar" em acessos.md. */
const ID_DO_FORMULARIO = '1DrTgdLfBeZZGL-a4tDkQn00VwEMret2cJMjxkdVdcDs';

const TITULOS = {
  publico: 'Você estuda na UFLA e é de outra cidade?',
  viagens: 'Suas viagens',
  distancia: 'Qual a distância de Lavras até a sua cidade?',
  frequencia: 'Com que frequência você vai para a sua cidade?',
  carro: 'Você tem carro em Lavras?',
  motorista: 'Quando você leva gente',
  conversa: 'Uma conversa rápida',
  topa: 'Toparia uma conversa de 5 minutos sobre as suas viagens?',
};

const DESCRICAO =
  'Pesquisa de um trabalho de Empreendedorismo da UFLA sobre como os estudantes ' +
  'que moram longe voltam para casa. Leva 2 minutos.';

function criarFormulario() {
  const form = FormApp.create('Como você volta para casa?')
    .setDescription(DESCRICAO)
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
  const publico = form.addMultipleChoiceItem().setTitle(TITULOS.publico).setRequired(true);

  // Seção 2: as viagens
  const viagens = form.addPageBreakItem().setTitle(TITULOS.viagens);
  adicionarDistancia(form);
  form
    .addMultipleChoiceItem()
    .setTitle(TITULOS.frequencia)
    .setRequired(true)
    .setChoiceValues(['Toda semana', 'A cada 15 dias', 'Uma vez por mês', 'Menos que isso']);
  adicionarUltimaViagem(form);
  const carro = form.addMultipleChoiceItem().setTitle(TITULOS.carro).setRequired(true);

  // Seção 3: só para quem dá carona
  const motorista = adicionarSecaoMotorista(form).secao;

  // Seção 4: convite para a conversa
  const conversa = form.addPageBreakItem().setTitle(TITULOS.conversa);
  const topa = form.addMultipleChoiceItem().setTitle(TITULOS.topa).setRequired(true);

  // Seção 5: contato, só para quem topou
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

  // Seção 6: para quem não é do público. A quebra antes dela encerra a seção de contato.
  const foraDoPublico = form
    .addPageBreakItem()
    .setTitle('Obrigado!')
    .setHelpText('Esta pesquisa é só para estudantes da UFLA que moram longe de casa.')
    .setGoToPage(FormApp.PageNavigationType.SUBMIT);

  publico.setChoices([publico.createChoice('Sim', viagens), publico.createChoice('Não', foraDoPublico)]);
  definirEscolhasDoCarro(carro, motorista, conversa);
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

/**
 * Leva o formulário no ar para a mesma ordem de criarFormulario. As perguntas antigas ficam
 * como estão, então as respostas já recebidas continuam na planilha; as novas entram como
 * colunas novas, vazias nas linhas antigas.
 */
function atualizarFormulario() {
  const form = FormApp.openById(ID_DO_FORMULARIO);
  const achar = (titulo) => {
    const item = form.getItems().find((i) => i.getTitle() === titulo);
    if (!item) throw new Error('Não achei no formulário: "' + titulo + '"');
    return item;
  };
  if (form.getItems().some((i) => i.getTitle() === TITULOS.distancia)) {
    throw new Error('O formulário já tem as perguntas novas; nada a fazer.');
  }
  // Põe o item recém-criado (no fim do formulário) logo antes de outro
  const antesDe = (novo, titulo) => form.moveItem(novo, achar(titulo).getIndex());

  form.setDescription(DESCRICAO);
  antesDe(adicionarDistancia(form), TITULOS.frequencia);
  adicionarUltimaViagem(form).forEach((item) => antesDe(item, TITULOS.carro));

  // O convite vai para uma seção própria, para o carro poder mandar o motorista para a dele
  const { secao: motorista, perguntas } = adicionarSecaoMotorista(form);
  [motorista, ...perguntas].forEach((item) => antesDe(item, TITULOS.topa));
  const conversa = form.addPageBreakItem().setTitle(TITULOS.conversa);
  antesDe(conversa, TITULOS.topa);

  definirEscolhasDoCarro(achar(TITULOS.carro).asMultipleChoiceItem(), motorista, conversa);

  Logger.log('Formulário atualizado: ' + form.getEditUrl());
}

/** H2: os mais afetados moram a até 300 km. */
function adicionarDistancia(form) {
  return form
    .addMultipleChoiceItem()
    .setTitle(TITULOS.distancia)
    .setRequired(true)
    .setChoiceValues(['Até 100 km', 'De 100 a 300 km', 'De 300 a 500 km', 'Mais de 500 km']);
}

/** Comportamento atual, dificuldade (H1, H3), consequência e custo, sempre pelo passado. */
function adicionarUltimaViagem(form) {
  const como = form
    .addMultipleChoiceItem()
    .setTitle('Da última vez que você foi para casa, como você foi?')
    .setRequired(true)
    .setChoiceValues([
      'Ônibus',
      'Carona com amigo ou conhecido',
      'Carona achada em grupo de WhatsApp ou Facebook',
      'Carona por aplicativo (BlaBlaCar ou outro)',
      'Meu próprio carro ou moto',
      'Alguém da família me buscou',
    ])
    .showOtherOption(true);
  const trabalho = form
    .addCheckboxItem()
    .setTitle('O que deu trabalho nessa viagem?')
    .setHelpText('Marque tudo o que aconteceu.')
    .setRequired(true)
    .setChoiceValues([
      'Achar um horário que servisse',
      'O preço',
      'Achar alguém confiável para ir junto ou dirigir',
      'Combinar ponto de encontro e saída',
      'Conseguir vaga ou passagem em cima da hora',
      'Nada, foi tranquilo',
    ])
    .showOtherOption(true);
  const gasto = form
    .addMultipleChoiceItem()
    .setTitle('Quanto você gastou só na ida?')
    .setRequired(true)
    .setChoiceValues(['Nada', 'Até R$ 30', 'De R$ 30 a R$ 60', 'De R$ 60 a R$ 100', 'Mais de R$ 100']);
  const deixou = form
    .addMultipleChoiceItem()
    .setTitle('Nos últimos 3 meses, você deixou de ir para casa por não achar transporte?')
    .setRequired(true)
    .setChoiceValues(['Não', 'Sim, uma vez', 'Sim, mais de uma vez']);
  return [como, trabalho, gasto, deixou];
}

/** H5: como o motorista acha passageiros e divide o custo hoje. Devolve a quebra da seção e as perguntas. */
function adicionarSecaoMotorista(form) {
  const secao = form.addPageBreakItem().setTitle(TITULOS.motorista);
  const acha = form
    .addCheckboxItem()
    .setTitle('Como você acha quem vai junto?')
    .setRequired(true)
    .setChoiceValues(['Amigos e conhecidos', 'Grupo de WhatsApp ou Facebook', 'BlaBlaCar ou outro aplicativo'])
    .showOtherOption(true);
  const divide = form
    .addMultipleChoiceItem()
    .setTitle('Como fica o valor de cada um?')
    .setRequired(true)
    .setChoiceValues([
      'Divido a gasolina e o pedágio',
      'Cobro um valor fixo por pessoa',
      'Não cobro nada',
    ])
    .showOtherOption(true);
  return { secao, perguntas: [acha, divide] };
}

/** Quem dá carona responde a seção do motorista; os outros vão direto para o convite. */
function definirEscolhasDoCarro(carro, motorista, conversa) {
  carro.setChoices([
    carro.createChoice('Não', conversa),
    carro.createChoice('Sim, e costumo levar gente', motorista),
    carro.createChoice('Sim, mas não levo gente', conversa),
  ]);
}
