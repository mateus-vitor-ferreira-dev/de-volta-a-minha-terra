<script setup lang="ts">
import { RouterLink } from 'vue-router'

import TextoLegal from '../componentes/TextoLegal.vue'

/**
 * Termos de uso, aceitos no cadastro. Adaptados do texto da entrega 5 (trabalho-pratico/entrega-05)
 * ao que o app faz hoje: aqui não se promete nada que ele ainda não faça.
 */
</script>

<template>
  <TextoLegal titulo="Termos de uso" versao="Versão 1, de outubro de 2026">
    <p>
      Ao criar uma conta, você aceita estes termos e a
      <RouterLink :to="{ name: 'privacidade' }">política de privacidade</RouterLink>.
    </p>

    <h2>1. O que o app faz</h2>
    <p>
      O De volta à minha terra é um espaço onde motoristas anunciam caronas e passageiros reservam
      vagas. <strong>O app não presta serviço de transporte</strong>, não é dono dos carros, não
      contrata motoristas e não recebe pagamentos. Ele aproxima pessoas que já fariam o mesmo
      caminho.
    </p>

    <h2>2. Quem pode usar</h2>
    <ul>
      <li>Pessoas com <strong>18 anos ou mais</strong>.</li>
      <li>
        Uma conta por pessoa, com dados verdadeiros. A conta é pessoal: não empreste nem compartilhe
        a senha.
      </li>
    </ul>

    <h2>3. Regras para o motorista</h2>
    <ul>
      <li>
        Ter <strong>carteira de habilitação válida</strong> e o carro com documentação e seguro
        obrigatório em dia.
      </li>
      <li>
        Anunciar só viagens que vai mesmo fazer, com origem, destino, data, hora e vagas certos.
      </li>
      <li>
        Cancelar a viagem no app assim que souber que não vai viajar e avisar os passageiros pelo
        WhatsApp.
      </li>
      <li>Usar o WhatsApp dos passageiros <strong>só para combinar aquela viagem</strong>.</li>
    </ul>

    <h2>4. Divisão de custos, não lucro</h2>
    <ul>
      <li>
        A carona é <strong>solidária</strong>: o valor cobrado serve
        <strong>só para dividir os custos</strong> da viagem (combustível e pedágios),
        <strong>sem lucro</strong> para o motorista. Cobrar acima do custo pode caracterizar
        transporte remunerado irregular, e a responsabilidade é do motorista.
      </li>
      <li>
        A calculadora do anúncio sugere o valor justo a partir da distância, do consumo do carro e
        dos preços do combustível e dos pedágios, e avisa quando o valor anunciado passa dele.
      </li>
      <li>
        O pagamento é feito <strong>direto do passageiro para o motorista</strong>, pelo Pix, fora
        do app. O app não intermedeia, não garante e não estorna pagamentos.
      </li>
    </ul>

    <h2>5. Regras para o passageiro</h2>
    <ul>
      <li>Reservar só as vagas que vai usar. A reserva é confirmada na hora.</li>
      <li>Pagar a divisão combinada e chegar no horário.</li>
      <li>Cancelar a reserva no app se desistir, para liberar a vaga, e avisar o motorista.</li>
      <li>Usar o WhatsApp e a chave Pix do motorista <strong>só para aquela viagem</strong>.</li>
    </ul>

    <h2>6. O que não é permitido</h2>
    <ul>
      <li>Transporte com fins lucrativos, transporte de cargas ou qualquer atividade ilegal.</li>
      <li>Reservar vagas só para conseguir o contato de outras pessoas.</li>
      <li>Assédio, discriminação, ameaças ou qualquer conduta que ponha alguém em risco.</li>
      <li>
        Criar contas falsas, se passar por outra pessoa ou tentar burlar a segurança do sistema.
      </li>
    </ul>
    <p>Quem descumprir estas regras pode ter a conta suspensa ou excluída.</p>

    <h2>7. Responsabilidades</h2>
    <ul>
      <li>
        Motorista e passageiro respondem pela própria conduta durante a viagem. O app não responde
        por atrasos, cancelamentos, acidentes ou desacordos entre usuários, mas colabora com as
        autoridades quando a lei exigir.
      </li>
      <li>A equipe se esforça para manter o app no ar, mas não garante que ele nunca pare.</li>
    </ul>

    <h2>8. Encerrar a conta</h2>
    <p>
      Você pode excluir sua conta quando quiser, no seu perfil. O que acontece com seus dados está
      na <RouterLink :to="{ name: 'privacidade' }">política de privacidade</RouterLink>.
    </p>

    <h2>9. Mudanças nestes termos</h2>
    <p>Se mudarmos algo importante, pedimos um novo aceite antes de você continuar usando o app.</p>

    <h2>10. Lei e foro</h2>
    <p>
      Estes termos seguem a lei brasileira. Fica eleito o foro do domicílio do usuário, como prevê o
      Código de Defesa do Consumidor.
    </p>
  </TextoLegal>
</template>
