---
projeto: De volta à minha terra
tipo: entrega 5 — política de privacidade simulada
data: 05/10/2026
versao: 1
---

# Política de privacidade — De volta à minha terra

> [!IMPORTANT]
> **Documento simulado**, feito para o trabalho prático de Empreendedorismo em Sistemas de Informação (UFLA, 2026/2). O empreendimento não está constituído, e os campos `[a definir]` dependem da formalização simulada ([#47](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/47)).

> [!NOTE]
> **No app**, a versão que as pessoas leem e aceitam no cadastro fica em `/privacidade` (`frontend/src/features/legal/`). Ela é este texto adaptado ao que o MVP faz hoje: sem o aviso por e-mail e o selo de estudante, que ainda não existem, e com a hospedagem na AWS. Ao mudar um dos dois, confira o outro.

**Versão 1 · vigente a partir de [a definir]**

O **De volta à minha terra** é uma plataforma de caronas entre a cidade onde você estuda e a cidade onde você nasceu. Esta política explica quais dados seus usamos, para quê e como você controla isso. Escrevemos em linguagem direta; se algo não ficar claro, fale com a gente pelo contato da seção 9.

## 1. Quem cuida dos seus dados

- **Controlador:** De volta à minha terra — razão social e CNPJ: `[a definir]` (empresa simulada)
- **Encarregado de dados (DPO):** `[a definir]` · e-mail: `[a definir]`

## 2. Quais dados usamos e para quê

| Dado | Para quê |
|---|---|
| Nome e foto | Mostrar quem é o motorista ou o passageiro de cada viagem |
| E-mail | Seu login e os avisos de reserva e cancelamento |
| Senha | Seu login. Guardamos só uma versão embaralhada (hash), que nem a equipe consegue ler |
| WhatsApp | Para você e a outra pessoa da viagem combinarem o encontro |
| Chave Pix (motoristas) | Para o passageiro pagar a divisão de custos direto a você |
| Consumo do carro (motoristas) | Para sugerir um valor justo por passageiro |
| Cidade natal e cidade de estudo | Para mostrar as viagens da sua rota na página inicial |
| E-mail institucional, faculdade e curso (opcional) | Para dar o selo de estudante e o filtro "só da minha faculdade" |
| Viagens que você anuncia e reservas que você faz | Para o serviço funcionar e para o seu histórico |
| Endereço IP e registros de acesso | Segurança da sua conta e obrigação do Marco Civil da Internet |
| As últimas 3 rotas que você buscou | Repetir a busca com um toque. Ficam só no seu celular, nunca vão para o servidor, e o botão "Limpar" da busca apaga |

**Não pedimos** CPF, endereço, documentos, placa do carro nem dados sensíveis.

## 3. Por que podemos usar esses dados (bases legais)

- **Para cumprir o contrato com você** (os [termos de uso](termos-de-uso.md)): conta, perfil, viagens, reservas e avisos por e-mail.
- **Com o seu consentimento:** a verificação universitária, que é opcional e pode ser removida quando você quiser.
- **Pelo nosso legítimo interesse em manter a plataforma segura:** bloqueio após senhas erradas, limite de tentativas e registros de erro.
- **Por obrigação legal:** guardar os registros de acesso por 6 meses (Marco Civil da Internet, art. 15).

## 4. Quem vê o quê

- **Qualquer usuário** vê seu nome, sua foto, seu selo (se tiver) e as viagens que você anuncia.
- **Seu WhatsApp e sua chave Pix só aparecem para quem tem reserva confirmada na mesma viagem que você.** Antes da reserva, ninguém os vê.
- Seu e-mail, suas cidades e o consumo do seu carro só você vê.

## 5. Com quem compartilhamos

Não vendemos nem alugamos seus dados. Eles passam apenas por empresas que nos ajudam a operar o serviço, cada uma só com o necessário:

| Empresa | O quê | Onde |
|---|---|---|
| Hospedagem do sistema: `[a definir]` | Todos os dados, guardados no nosso banco | `[a definir]` |
| Resend | Seu e-mail e o texto dos avisos | Fora do Brasil |
| Sentry | Dados técnicos de erros, sem seu nome, e-mail, telefone ou Pix | Fora do Brasil |

Quando os dados saem do Brasil, exigimos dessas empresas proteção compatível com a LGPD (art. 33).

O pagamento e a conversa acontecem **fora da plataforma**, no seu banco e no WhatsApp. Esses serviços seguem as políticas deles.

## 6. Por quanto tempo guardamos

- **Enquanto sua conta existir**, guardamos os dados do perfil, das viagens e das reservas.
- **Os avisos por e-mail** ficam guardados só até serem enviados. Os que não conseguimos enviar são apagados em até 7 dias.
- **Quando você exclui a conta**, apagamos ou anonimizamos na hora seu nome, e-mail, WhatsApp, chave Pix, foto e demais dados do perfil e encerramos suas sessões. As reservas antigas continuam no histórico de quem viajou com você, **sem nada que te identifique**.
- **Registros de acesso:** 6 meses, por obrigação legal.
- O login expira depois de 7 dias sem uso.

## 7. Seus direitos

Você pode, a qualquer momento:

- **ver e corrigir** seus dados na tela de perfil;
- **excluir sua conta** no próprio perfil, sem precisar pedir para ninguém;
- **remover a verificação universitária**, retirando o consentimento;
- pedir **uma cópia** dos seus dados ou saber **com quem eles foram compartilhados**, pelo contato da seção 9;
- reclamar à **Autoridade Nacional de Proteção de Dados (ANPD)**.

Respondemos aos pedidos em até 15 dias (LGPD, art. 19, II).

## 8. Segurança

Senhas com hash BCrypt, conexão sempre em HTTPS, login guardado no servidor (o cookie não pode ser lido por scripts), proteção contra CSRF e bloqueio de 15 minutos após 5 senhas erradas. Se acontecer um incidente que possa te prejudicar, avisamos você e a ANPD.

## 9. Contato

Dúvidas e pedidos sobre seus dados: `[a definir]`.

## 10. Mudanças nesta política

Se mudarmos algo importante, avisamos por e-mail e pedimos um novo aceite antes de você continuar usando a plataforma.
