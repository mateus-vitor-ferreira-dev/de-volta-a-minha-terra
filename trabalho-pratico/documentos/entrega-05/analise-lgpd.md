---
projeto: De volta à minha terra
tipo: entrega 5 — análise inicial de LGPD
data: 05/10/2026
---

# Análise inicial de LGPD

Análise do tratamento de dados pessoais descrito no [inventário](inventario-de-dados.md), à luz da Lei 13.709/2018 (LGPD). É uma **análise acadêmica inicial**, não um parecer jurídico. Antes de um lançamento público, ela precisaria passar por um profissional da área.

## 1. Bases legais

| Tratamento | Base legal (art. 7º) | Justificativa |
|---|---|---|
| Conta, perfil, viagens, reservas e e-mails de aviso | **V — execução de contrato** | Sem esses dados o serviço contratado (combinar e dividir caronas) não funciona. Por isso não dependem de consentimento separado |
| Exibir WhatsApp e chave Pix à outra parte | **V — execução de contrato** | Contato e pagamento acontecem fora do app (RN01). A exibição é limitada a quem tem reserva confirmada (RN07) |
| Verificação universitária (e-mail institucional, faculdade, curso) | **I — consentimento** | É opcional (RN03) e quem não verifica usa o app normalmente. O consentimento pode ser revogado removendo a verificação |
| Bloqueio por tentativas, limite por IP, logs e Sentry | **IX — legítimo interesse** | Segurança da conta e do serviço, com impacto mínimo no titular (só IDs nos logs) |
| Registros de acesso por 6 meses | **II — obrigação legal** | Marco Civil da Internet, art. 15 |
| Dados da pesquisa (entrevistas e testes) | **I — consentimento** | Pedido no início de cada entrevista ([roteiro](../../pesquisa/entrevistas/kit/roteiro.md)) |

**Dados sensíveis (art. 5º, II):** o app **não coleta** nenhum (origem racial, religião, saúde, biometria etc.). A **foto** de perfil vira dado biométrico só se for usada para reconhecimento facial, o que o app não faz.

**Crianças e adolescentes (art. 14):** o público são universitários. Mesmo assim, há calouros com 17 anos. Os termos exigem **18 anos ou mais** ([termos, cláusula 2](termos-de-uso.md#2-quem-pode-usar)), porque a carona entre desconhecidos envolve risco que os termos não deveriam assumir para menores.

**Transferência internacional (art. 33):** Resend e Sentry processam dados fora do Brasil. A base é o art. 33, II (cláusulas contratuais dos provedores) e o fato de a política de privacidade informar isso ao titular. Ver [pendência 4](#6-pendências).

## 2. Princípios (art. 6º) e como o projeto atende

| Princípio | Como o projeto atende |
|---|---|
| **Finalidade e adequação** | Cada dado tem uma finalidade ligada a um requisito (coluna "Finalidade" do inventário) |
| **Necessidade** | O cadastro pede só nome, e-mail e senha. WhatsApp e Pix entram só quando a pessoa vai usar (anunciar ou reservar). CPF, endereço, placa e documentos **não** são coletados |
| **Livre acesso e transparência** | Política de privacidade aceita no cadastro. Tela de perfil mostra tudo o que está guardado (RF02) |
| **Segurança e prevenção** | Ver seção 4 |
| **Não discriminação** | Sem verificação, o usuário anuncia, busca e reserva do mesmo jeito (RF09) |
| **Responsabilização** | Este inventário, a análise e o código aberto no repositório documentam as medidas |

## 3. Direitos do titular (art. 18)

| Direito | Como o app atende | Situação |
|---|---|---|
| I, II — confirmação e acesso | Tela de perfil (`GET /api/usuarios/eu`) | ✅ rota · 🗓️ tela completa (RF02) |
| III — correção | Edição do perfil (`PATCH /api/usuarios/eu`, RF02) | 🗓️ |
| IV, VI — anonimização, eliminação | **Excluir conta** no perfil (`DELETE /api/usuarios/eu`, RNF01, [#19](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/19)): anonimiza nome, e-mail, WhatsApp e Pix, encerra as sessões e preserva as reservas sem identificação | ✅ coluna `removido_em` e consultas que ignoram contas removidas · 🗓️ rota e tela |
| V — portabilidade | Pedido pelo canal de contato. Exportação automática fica fora do MVP | 🗓️ pendência 5 |
| VII — saber com quem os dados são compartilhados | Seção "Compartilhamento" da política de privacidade | ✅ documento |
| VIII, IX — não consentir e revogar | Só a verificação universitária depende de consentimento. Remover a verificação revoga | 🗓️ (RF09) |

## 4. Segurança (art. 46)

| Medida | Onde está | Situação |
|---|---|---|
| Senha com hash **BCrypt, custo 12** | `SegurancaConfig.kt` | ✅ |
| Sessão no servidor, cookie `HttpOnly; Secure; SameSite=Lax` | [ADR 0002](../../../docs/adr/0002-sessao-em-vez-de-jwt.md), Spring Session JDBC | ✅ |
| Proteção **CSRF** por cookie + cabeçalho `X-XSRF-TOKEN` | `SegurancaConfig.kt` | ✅ |
| **Bloqueio por 15 min após 5 senhas erradas** (RNF02) | `Usuario.registrarFalhaDeLogin` | ✅ |
| Rotas fechadas por padrão: só health, CSRF, cidades, faculdades, cadastro e login são públicas | `SegurancaConfig.kt` | ✅ |
| **HTTPS em 100% do tráfego** (RNF02) | Hospedagem | 🗓️ ([#3](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/3)) |
| WhatsApp e Pix só para participantes, conferido no serviço (não só no controller) | Arquitetura, seção 7 | 🗓️ (RF08) |
| Logs só com IDs | Arquitetura, seção 7 | 🗓️ |
| Limite de requisições por IP em login, cadastro e verificação | Bucket4j, arquitetura, seção 7 | 🗓️ |
| Segredos só em variáveis de ambiente, `.env` fora do Git | `.gitignore`, arquitetura, seção 7 | ✅ |

**Incidente de segurança (art. 48):** se houver vazamento, o controlador avisa a ANPD e os titulares afetados em prazo razoável (o Regulamento de Comunicação de Incidente da ANPD, Resolução CD/ANPD nº 15/2024, fala em 3 dias úteis). No MVP, o responsável por esse aviso é o encarregado ([pendência 2](#6-pendências)).

## 5. Riscos

| Risco | Impacto | Mitigação |
|---|---|---|
| WhatsApp e Pix vazarem para quem não reservou (falha de autorização) | Alto: assédio, golpes | RN07 testada com um teste de integração por caso de acesso negado (arquitetura, seção 7) |
| Viagens recorrentes revelam **rotina e cidade de origem** (quem sai de Lavras para Perdões toda sexta às 17h) | Médio: segurança física | Detalhes públicos mostram só o nome e a foto do motorista. *A avaliar:* esconder o sobrenome antes da reserva |
| Reserva falsa para colher contatos (reservar e cancelar só para ver o WhatsApp) | Médio | *A avaliar:* limitar reservas canceladas por usuário. Os cancelamentos ficam registrados (RF12) |
| E-mail de reserva leva Pix e WhatsApp para a caixa de entrada | Baixo: o e-mail vai ao próprio participante | Apagar o conteúdo de `emails_pendentes` depois do envio |
| Anonimização incompleta na exclusão de conta | Médio | O plano atual (#19) cita nome, e-mail, WhatsApp e Pix. **Faltam foto, consumo do carro e cidades** ([pendência 1](#6-pendências)) |
| Planilha da pesquisa com WhatsApp esquecida | Baixo | Apagar a coluna ao fim das entrevistas ([`acessos.md`](../../pesquisa/entrevistas/kit/acessos.md)) |

## 6. Pendências

O que este documento **não** resolve e precisa de decisão ou código:

1. **Ampliar a anonimização da #19:** além de nome, e-mail, WhatsApp e Pix, limpar `foto_url` (e apagar o arquivo da foto), `consumo_km_por_litro`, `cidade_natal_id`, `cidade_estudo_id` e a verificação universitária.
2. **Controlador e encarregado (DPO):** razão social e CNPJ simulados dependem da formalização ([#47](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/47)). Falta definir o encarregado e o e-mail de contato de privacidade. A política usa marcadores `[a definir]`.
3. **Prazos de guarda:** decidir os prazos marcados como *proposta* no inventário (token de verificação, e-mails enviados, histórico de viagens de contas ativas).
4. **Provedores:** confirmar a hospedagem final ([#3](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/3)) e a região dos servidores. Conferir se Resend e Sentry oferecem cláusulas de proteção de dados (DPA) no plano gratuito.
5. **Portabilidade:** decidir se o MVP terá "baixar meus dados" ou se o atendimento por e-mail basta.
6. **Páginas no app:** publicar os termos e a política em rotas do front (ex.: `/termos` e `/privacidade`) e linkar no checkbox do cadastro, que hoje só tem o texto do aceite ([#19](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/19)).
7. **Versão aceita:** `termos_aceitos_em` guarda quando a pessoa aceitou, mas não **qual versão**. Se os termos mudarem, será preciso guardar a versão e pedir novo aceite.
