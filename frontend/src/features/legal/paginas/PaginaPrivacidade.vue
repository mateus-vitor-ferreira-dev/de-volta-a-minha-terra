<script setup lang="ts">
import { RouterLink } from 'vue-router'

import TextoLegal from '../componentes/TextoLegal.vue'

/**
 * Política de privacidade, aceita no cadastro. Adaptada do texto da entrega 5
 * (trabalho-pratico/entrega-05) ao que o app guarda e faz hoje.
 */
</script>

<template>
  <TextoLegal titulo="Privacidade" versao="Versão 1, de outubro de 2026">
    <p>
      Esta política explica quais dados seus o app usa, para quê e como você controla isso. Ela vale
      junto com os <RouterLink :to="{ name: 'termos' }">termos de uso</RouterLink>.
    </p>

    <h2>1. Quais dados usamos e para quê</h2>
    <ul>
      <li>
        <strong>Nome e foto:</strong> mostrar quem é o motorista ou o passageiro de cada viagem.
      </li>
      <li><strong>E-mail:</strong> o seu login.</li>
      <li>
        <strong>Senha:</strong> o seu login. Guardamos só uma versão embaralhada (hash), que nem a
        equipe consegue ler.
      </li>
      <li>
        <strong>WhatsApp:</strong> para você e a outra pessoa da viagem combinarem o encontro.
      </li>
      <li>
        <strong>Chave Pix (motoristas):</strong> para o passageiro pagar a divisão de custos direto
        a você.
      </li>
      <li>
        <strong>Curso e cidade natal (opcionais):</strong> para quem vê a viagem saber quem leva.
        Com a cidade onde você estuda, também mostram no início as caronas da sua rota.
      </li>
      <li>
        <strong>Consumo do carro (motoristas, opcional):</strong> para a calculadora sugerir o valor
        justo por passageiro.
      </li>
      <li>
        <strong>Viagens que você anuncia e reservas que você faz:</strong> para o serviço funcionar.
      </li>
      <li>
        <strong>As últimas rotas que você buscou:</strong> ficam só no seu celular, para repetir a
        busca com um toque. Não vão para o servidor, e o botão "Limpar" da busca apaga.
      </li>
    </ul>
    <p>
      <strong>Não pedimos</strong> CPF, endereço, documentos, placa do carro nem dados sensíveis.
    </p>

    <h2>2. Por que podemos usar esses dados</h2>
    <ul>
      <li>
        <strong>Para cumprir o combinado com você</strong> nos termos de uso: conta, perfil, viagens
        e reservas.
      </li>
      <li>
        <strong>Para manter o app seguro:</strong> bloqueio após várias senhas erradas e registros
        de erro.
      </li>
    </ul>

    <h2>3. Quem vê o quê</h2>
    <ul>
      <li>
        Qualquer pessoa vê seu nome, sua foto, seu curso, sua cidade natal e as suas viagens, com o
        ponto de encontro. Por isso, use um lugar público como ponto de encontro, nunca o endereço
        da sua casa.
      </li>
      <li>
        <strong
          >Seu WhatsApp e sua chave Pix só aparecem para quem tem reserva confirmada na mesma viagem
          que você.</strong
        >
        Antes da reserva, ou depois que ela é cancelada, ninguém os vê.
      </li>
      <li>Seu e-mail, a cidade onde você estuda e o consumo do seu carro só você vê.</li>
    </ul>

    <h2>4. Com quem compartilhamos</h2>
    <p>
      Não vendemos nem alugamos seus dados. Eles ficam no servidor do app, na Amazon Web Services,
      em São Paulo. O pagamento e a conversa acontecem <strong>fora do app</strong>, no seu banco e
      no WhatsApp, que seguem as políticas deles.
    </p>

    <h2>5. Por quanto tempo guardamos</h2>
    <ul>
      <li>Enquanto sua conta existir, guardamos o perfil, as viagens e as reservas.</li>
      <li>
        <strong>Quando você exclui a conta</strong>, apagamos na hora seu nome, e-mail, WhatsApp,
        chave Pix, foto, consumo do carro e o resto do perfil, encerramos suas sessões em todos os
        aparelhos e cancelamos as viagens e reservas que ainda não aconteceram. As viagens antigas
        continuam no histórico de quem viajou com você,
        <strong>sem nada que identifique você</strong>.
      </li>
      <li>O login expira depois de 7 dias sem uso.</li>
    </ul>

    <h2>6. Seus direitos</h2>
    <ul>
      <li><strong>Ver e corrigir</strong> seus dados na tela de perfil.</li>
      <li>
        <strong>Excluir sua conta</strong> no próprio perfil, sem precisar pedir para ninguém.
      </li>
      <li>Reclamar à Autoridade Nacional de Proteção de Dados (ANPD).</li>
    </ul>

    <h2>7. Segurança</h2>
    <p>
      Senhas com hash, conexão sempre em HTTPS, login guardado no servidor (o cookie não pode ser
      lido por scripts), proteção contra CSRF e bloqueio de 15 minutos após 5 senhas erradas.
    </p>

    <h2>8. Mudanças nesta política</h2>
    <p>Se mudarmos algo importante, pedimos um novo aceite antes de você continuar usando o app.</p>
  </TextoLegal>
</template>
