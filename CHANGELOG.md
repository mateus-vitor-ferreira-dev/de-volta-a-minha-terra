# Changelog

Mudanças do De volta à minha terra por versão. As versões seguem o [SemVer](https://semver.org/lang/pt-BR/).

## [1.1.1] — 30/11/2026

Fechamento da Entrega 5: relatório final, vídeo do pitch e índice do pacote final. Nada muda no app.

### Adicionado

- Relatório final da Entrega 5 em PDF, com as 45 seções do enunciado, e o script que gera o PDF a partir do Markdown (`trabalho-pratico/entrega-05/`).
- Índice dos 21 itens do pacote final no README da Entrega 5, com o link de cada item.
- Link do vídeo do pitch no YouTube (https://youtu.be/rRDeVXUiVns) no README, no índice e no relatório.
- Opções `--rapido` e `--folga` no montador do vídeo do pitch, para o vídeo ficar com mais de 10 minutos.

### Alterado

- Falas da gravação organizadas por integrante, na ordem em que cada um grava.
- Análise de viabilidade com os dados do Teste 01 da ficha registrada.

## [1.1.0] — 30/11/2026

Veículo do motorista, ponto de encontro combinável, materiais do vídeo do pitch e o repositório público.

### Adicionado

- Veículo do motorista (modelo, cor e placa) no perfil, copiado para cada viagem e viagem recorrente.
- Ponto de encontro fixo ou combinável com o motorista, na viagem e na viagem recorrente.
- Roteiro do vídeo do pitch cena a cena, documento de falas para o grupo e scripts que gravam os slides e a demonstração e montam o vídeo com a voz de cada integrante (`trabalho-pratico/entrega-05/pitch/`).
- Documentos de formalização da Entrega 5 (dossiê, contrato social, acordo de fundadores), conclusão de marca e propriedade intelectual e registro das contribuições dos integrantes.

### Alterado

- Busca de faculdade num campo só, e correções no selo de verificação.
- E-mail enviado fica marcado com a data de envio, e o corpo, que tem dados pessoais, é apagado depois do envio.
- Slide de validação com os cinco testes da Entrega 4 e PDF revisado da Entrega 4.

### Removido

- Número de WhatsApp pessoal do kit de entrevistas e dos testes, antes de o repositório ficar público.

## [1.0.1] — 26/11/2026

Ajustes do teste manual em produção. A partir desta versão, produção é publicada a partir da `main`.

### Corrigido

- Verificação universitária aceita subdomínios, como `estudante.ufla.br`, e qualquer faculdade do e-MEC: a de domínio cadastrado só aceita os domínios dela, e as outras aceitam e-mail `.br` que não seja de provedor pessoal. O filtro "Só da minha faculdade" compara a faculdade, e não o domínio.
- Viagem recorrente começa na data da 1ª viagem escolhida, e a quinzenal conta as semanas a partir dela.
- E-mails saem por SMTP com STARTTLS, e o remetente aceita "Nome <endereço>". A falha de envio registra o código SMTP.

### Alterado

- Chave Pix com o tipo escolhido antes (CPF, CNPJ, celular, e-mail ou chave aleatória), máscara de cada tipo e conferência no servidor, inclusive dos dígitos verificadores.
- WhatsApp com máscara enquanto a pessoa digita.
- Cidade natal e cidade de estudo podem ser a mesma; nesse caso, a Minha rota leva para a busca.
- A busca de faculdade diz quantas encontrou, ou que não encontrou nenhuma.
- Horário da viagem recorrente sem os segundos.

### Adicionado

- Scripts para criar e apagar dados de demonstração em produção (`deploy/demonstracao/`).
- Slides e roteiro do pitch (`trabalho-pratico/entrega-05/pitch/`).

## [1.0.0] — 26/11/2026

Primeira versão estável do MVP, entregue na Entrega 5 da disciplina. Produção: <https://elgditmwh6ckrzqhgxqu5xne.49.12.249.23.sslip.io>.

### Fluxo principal

- Cadastro e login com qualquer e-mail, com as cidades do IBGE (RF01).
- Perfil com foto, WhatsApp, chave Pix, curso e cidade natal (RF02).
- Anunciar viagem única, com ponto de encontro, vagas, divisão de custos e valor por passageiro (RF03).
- Buscar viagens por rota e data, mostrando as datas próximas quando não há viagem no dia (RF05).
- Detalhes da viagem e compartilhamento no WhatsApp com mensagem pronta e prévia do link (RF06, RF18).
- Reserva com confirmação automática (RF07).
- Valor, chave Pix e WhatsApp visíveis depois da reserva, só para quem viaja junto (RF08).

### Além do fluxo principal

- Viagem recorrente, semanal ou quinzenal, e vaga cativa para o passageiro de sempre (RF04, RF14).
- Verificação universitária opcional pelo e-mail institucional, com selo no perfil, nos anúncios e nas reservas, e o filtro "Só da minha faculdade" na busca (RF09).
- Caronas da minha rota e a próxima viagem na página inicial (RF10).
- Calculadora do valor justo por passageiro, com distância estimada e rota com pedágios no Google Maps (RF11).
- Minhas viagens e reservas, com cancelamento de reserva, remoção de passageiro e cancelamento de viagem (RF12).
- Notificações por e-mail de nova reserva, confirmação e cancelamento, em HTML e em texto (RF13).
- Termos de uso, política de privacidade, sair e excluir a conta (RNF01).
- Taxa de reserva de 10% do valor da vaga, com mínimo de R$ 2,00, exibida só nas sessões de teste da Entrega 4. Nada é cobrado ([ADR 0007](docs/adr/0007-taxa-de-reserva-de-10-por-cento.md)).

### Infraestrutura

- Imagem Docker única com o frontend e a API.
- CI com lint, testes e build do backend e do frontend, e deploy automático no Coolify depois que tudo passa, conferindo que produção serve o commit publicado.
- Banco PostgreSQL com backup diário.

[1.0.1]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/releases/tag/v1.0.1
[1.0.0]: https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/releases/tag/v1.0.0
