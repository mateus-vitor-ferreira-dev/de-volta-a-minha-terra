# Third-Party Notices

Este é um parecer preliminar de licenças, baseado nos campos `license` dos lockfiles npm. Não substitui revisão jurídica nem a leitura dos textos integrais das licenças.

## Escopo verificado

Os lockfiles `package-lock.json` e `frontend/package-lock.json` contêm 609 entradas de pacotes (incluindo pacotes repetidos em árvores/escopos diferentes). Os metadados indicam licenças MIT, Apache-2.0, BSD, ISC, BlueOak-1.0.0, CC0, CC-BY, OFL-1.1, PSF-2.0, MIT-0 e MPL-2.0.

Não foi encontrado identificador GPL/AGPL/LGPL/EPL/CDDL/SSPL/BUSL nos campos de licença desses lockfiles. Isso não prova, por si só, a compatibilidade das dependências: metadados podem estar incompletos e dependências Gradle não foram resolvidas neste ambiente.

## Pontos que precisam de atenção

- **MPL-2.0:** o frontend inclui Lightning CSS (`1.33.0`) e pacotes de plataforma. Eles são usados na etapa de build; o [Dockerfile](./Dockerfile) copia apenas `dist` para a imagem de backend e não copia `node_modules` do frontend. Assim, os pacotes não parecem ser redistribuídos na imagem final. Se forem distribuídos separadamente ou modificados, cumpra as obrigações da MPL para os arquivos cobertos.
- **Licença não declarada:** `memorystream@0.3.1` não tem campo `license` no lockfile e está marcado como dependência de desenvolvimento. Confirme a licença upstream antes de redistribuir o pacote ou seus binários; o metadado ausente não é evidência de licença permissiva.
- **CC-BY-3.0 / CC-BY-4.0:** os registros são `spdx-exceptions` (ferramenta de desenvolvimento) e `caniuse-lite` (ferramenta/dados de build). Não parecem ser incluídos como pacotes na imagem final. Se forem redistribuídos, verifique o conteúdo licenciado e cumpra atribuição conforme os termos aplicáveis.
- **Gradle:** o backend não tem lockfile; dependências transitivas e suas licenças não foram verificadas. O inventário declarado está em [DEPENDENCIAS.md](./DEPENDENCIAS.md). Para concluir a avaliação, resolva e registre os artefatos Gradle (incluindo plugins) e suas licenças.
- **Código do projeto:** não foi identificada uma licença do próprio projeto neste escopo. A licença das dependências não concede automaticamente uma licença aos arquivos do projeto.

## Conclusão

Não há indício nos metadados npm analisados de uma licença copyleft forte que impeça, por si só, o uso do software. Porém, não é possível afirmar que **todas** as dependências estão aprovadas para qualquer forma de distribuição antes de verificar `memorystream`, cumprir as obrigações MPL/CC-BY quando aplicáveis e auditar o grafo Gradle completo. Esta é uma análise técnica preliminar, não aconselhamento jurídico.
