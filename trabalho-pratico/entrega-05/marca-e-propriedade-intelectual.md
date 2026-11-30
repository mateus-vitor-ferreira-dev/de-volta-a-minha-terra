---
projeto: De volta à minha terra
tipo: entrega 5 — pesquisa de marca e propriedade intelectual (item 16 do pacote)
data: 30/11/2026
tarefa: "#48"
---

# Marca, propriedade intelectual e licenças

Conclusão da pesquisa de marca e de propriedade intelectual, feita a partir de três fontes do repositório: a [busca no INPI](pesquisa-no-inpi.png), o [levantamento de licenças das dependências](../../docs/Licenças%20das%20dependencias.md) e o [contrato social](contrato-social.pdf) com o [acordo de fundadores](acordo-de-fundadores.pdf). É uma **simulação acadêmica**: a empresa não existe juridicamente e nada aqui é parecer jurídico.

## 1. Marca

| O quê | Resultado |
|---|---|
| Onde | Base de dados do INPI, pesquisa básica de marca |
| Quando | 06/11/2026, com a base atualizada até 03/11/2026 |
| Termo pesquisado | "De volta a minha terra" |
| Resultado | Nenhum registro ou pedido encontrado |

O próprio INPI avisa que uma busca sem resultado não garante o registro: no pedido, o órgão faz nova busca e um exame técnico decide se o sinal pode ser registrado. A pesquisa foi feita só com o nome exato, sem variações nem nomes alternativos.

**Conclusão:** o nome está livre na base do INPI na data da busca, e o grupo pode seguir com ele. Registrar exige um pedido pago no INPI e passa por exame. No fluxo de abertura do [dossiê](dossie-de-formalizacao.pdf), esse pedido fica para depois da abertura do CNPJ, já em nome da empresa. Antes de pedir, vale repetir a busca com variações ("De Volta à Minha Terra", "Volta à Minha Terra") e por classe de produto ou serviço.

## 2. Software

**Titularidade.** A cláusula 11ª do contrato social diz que código-fonte, repositórios, marcas, domínios e bancos de dados pertencem à sociedade, não a cada sócio. Ela também prevê sigilo por 5 anos e não concorrência direta por 24 meses depois de um desligamento. O item 5 do acordo de fundadores completa: repositórios, nuvem, domínio e bancos ficam em contas da empresa, com 2FA e pelo menos 2 administradores.

**Proteção e licença do repositório.** No Brasil, o programa de computador é protegido pela Lei nº 9.609/1998 sem precisar de registro. O registro no INPI é opcional e serve como prova de autoria e de data. O repositório no GitHub é público, para que a avaliação da disciplina possa ler o código e o histórico, mas não tem licença própria. Sem licença, valem todos os direitos reservados: qualquer pessoa pode ler o código, mas não pode usar, copiar, modificar ou distribuir sem autorização. A licença das dependências não dá automaticamente uma licença ao código do projeto. Não adotar uma licença aberta combina com o modelo de negócio, porque o app é o produto da empresa.

**Licenças das dependências.** O levantamento olhou as 609 entradas dos lockfiles npm e encontrou licenças permissivas (MIT, Apache-2.0, BSD, ISC e semelhantes). Não apareceu nenhuma licença copyleft forte (GPL, AGPL, LGPL). Ficaram três pontos para conferir antes de distribuir o software fora da imagem Docker:

- `memorystream`, dependência de desenvolvimento sem licença declarada;
- Lightning CSS (MPL-2.0) e os dados de `caniuse-lite` (CC-BY), usados só no build e que não vão para a imagem final;
- as dependências Gradle do backend, que não têm lockfile e não foram auditadas. A lista declarada está em [`DEPENDENCIAS.md`](../../DEPENDENCIAS.md).

**Conclusão:** o código pertence à empresa por contrato, já está protegido por lei sem registro e, mesmo num repositório público, fica com todos os direitos reservados, porque não tem licença aberta. As dependências não impedem esse uso. O registro do software no INPI é opcional e só valeria a pena com investidor ou parceiro que peça prova formal de autoria.

## 3. Dados pessoais

A parte de dados está nos documentos de privacidade desta entrega: [inventário de dados](inventario-de-dados.md), [análise LGPD](analise-lgpd.md), [política de privacidade](politica-de-privacidade.md) e [termos de uso](termos-de-uso.md). O usuário aceita os dois últimos no cadastro.

## Conclusão geral

| Ativo | Situação | Próximo passo |
|---|---|---|
| Marca "De volta à minha terra" | Livre na base do INPI em 06/11/2026 | Repetir a busca com variações e pedir o registro depois da abertura do CNPJ |
| Código-fonte | Pertence à sociedade (cláusula 11ª), repositório público sem licença aberta: todos os direitos reservados | Não adotar licença aberta; registro no INPI opcional |
| Dependências | Sem licença copyleft forte nos lockfiles npm | Conferir `memorystream` e auditar o Gradle |
| Dados pessoais | Inventário, análise LGPD, política e termos simulados | Revisar os documentos se o app passar a cobrar pelo Pix ([#114](https://github.com/mateus-vitor-ferreira-dev/de-volta-a-minha-terra/issues/114)) |
