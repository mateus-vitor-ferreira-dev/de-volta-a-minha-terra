# Inventário de dependências do projeto

Gerado a partir dos lockfiles npm committed em 2026-11-07. Inclui as dependências npm diretas e transitivas, de runtime e desenvolvimento, com versões resolvidas.

- `raiz`: ferramentas de build/relatório do repositório.
- `frontend`: aplicação e ferramentas de frontend.
- Licenças são transcritas do campo `license` de cada entrada do lockfile; `NAO DECLARADA` indica ausência desse metadado no lock.
- A seção de backend lista as dependências e plugins declarados em `backend/build.gradle.kts`. O projeto ainda não tem lockfile Gradle; portanto, as versões transitivas efetivamente resolvidas não podem ser afirmadas neste inventário.

Total npm: 609 entradas instaladas nos lockfiles (inclui repetições entre os dois escopos).

| Escopo | Pacote | Versão bloqueada | Licença declarada | Uso |
|---|---|---:|---|---|
| frontend | `@asamuzakjp/css-color` | 7.1.2 | MIT | desenvolvimento |
| frontend | `@asamuzakjp/dom-selector` | 9.2.2 | MIT | desenvolvimento |
| frontend | `@babel/code-frame` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/compat-data` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/core` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/core/node_modules/semver` | 6.3.1 | ISC | desenvolvimento |
| frontend | `@babel/generator` | 7.29.8 | MIT | desenvolvimento |
| frontend | `@babel/helper-annotate-as-pure` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/helper-compilation-targets` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/helper-compilation-targets/node_modules/lru-cache` | 5.1.1 | ISC | desenvolvimento |
| frontend | `@babel/helper-compilation-targets/node_modules/semver` | 6.3.1 | ISC | desenvolvimento |
| frontend | `@babel/helper-create-class-features-plugin` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/helper-create-class-features-plugin/node_modules/semver` | 6.3.1 | ISC | desenvolvimento |
| frontend | `@babel/helper-globals` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/helper-member-expression-to-functions` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/helper-module-imports` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/helper-module-transforms` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/helper-optimise-call-expression` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/helper-plugin-utils` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/helper-replace-supers` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/helper-skip-transparent-expression-wrappers` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/helper-string-parser` | 7.29.7 | MIT | runtime |
| frontend | `@babel/helper-validator-identifier` | 7.29.7 | MIT | runtime |
| frontend | `@babel/helper-validator-option` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/helpers` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/parser` | 7.29.9 | MIT | runtime |
| frontend | `@babel/plugin-proposal-decorators` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/plugin-syntax-decorators` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/plugin-syntax-import-attributes` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/plugin-syntax-import-meta` | 7.10.4 | MIT | desenvolvimento |
| frontend | `@babel/plugin-syntax-jsx` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/plugin-syntax-typescript` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/plugin-transform-typescript` | 7.29.9 | MIT | desenvolvimento |
| frontend | `@babel/template` | 7.29.7 | MIT | desenvolvimento |
| frontend | `@babel/traverse` | 7.29.8 | MIT | desenvolvimento |
| frontend | `@babel/types` | 7.29.8 | MIT | runtime |
| frontend | `@bramus/specificity` | 2.4.2 | MIT | desenvolvimento |
| frontend | `@cacheable/memory` | 2.2.0 | MIT | desenvolvimento |
| frontend | `@cacheable/utils` | 2.5.0 | MIT | desenvolvimento |
| frontend | `@csstools/color-helpers` | 6.1.2 | MIT-0 | desenvolvimento |
| frontend | `@csstools/css-calc` | 3.4.1 | MIT | desenvolvimento |
| frontend | `@csstools/css-color-parser` | 4.2.4 | MIT | desenvolvimento |
| frontend | `@csstools/css-parser-algorithms` | 4.0.1 | MIT | desenvolvimento |
| frontend | `@csstools/css-syntax-patches-for-csstree` | 1.1.14 | MIT-0 | desenvolvimento |
| frontend | `@csstools/css-tokenizer` | 4.0.2 | MIT | desenvolvimento |
| frontend | `@eslint-community/eslint-utils` | 4.10.1 | MIT | desenvolvimento |
| frontend | `@eslint-community/regexpp` | 4.12.2 | MIT | desenvolvimento |
| frontend | `@eslint/config-array` | 0.23.5 | Apache-2.0 | desenvolvimento |
| frontend | `@eslint/config-helpers` | 0.7.0 | Apache-2.0 | desenvolvimento |
| frontend | `@eslint/core` | 1.2.1 | Apache-2.0 | desenvolvimento |
| frontend | `@eslint/object-schema` | 3.0.5 | Apache-2.0 | desenvolvimento |
| frontend | `@eslint/plugin-kit` | 0.7.3 | Apache-2.0 | desenvolvimento |
| frontend | `@exodus/bytes` | 1.16.0 | MIT | desenvolvimento |
| frontend | `@fontsource-variable/overpass` | 5.3.0 | OFL-1.1 | runtime |
| frontend | `@humanfs/core` | 0.19.2 | Apache-2.0 | desenvolvimento |
| frontend | `@humanfs/node` | 0.16.8 | Apache-2.0 | desenvolvimento |
| frontend | `@humanfs/types` | 0.15.0 | Apache-2.0 | desenvolvimento |
| frontend | `@humanwhocodes/module-importer` | 1.0.1 | Apache-2.0 | desenvolvimento |
| frontend | `@humanwhocodes/retry` | 0.4.3 | Apache-2.0 | desenvolvimento |
| frontend | `@jridgewell/gen-mapping` | 0.3.13 | MIT | runtime |
| frontend | `@jridgewell/remapping` | 2.3.5 | MIT | runtime |
| frontend | `@jridgewell/resolve-uri` | 3.1.2 | MIT | runtime |
| frontend | `@jridgewell/sourcemap-codec` | 1.6.0 | MIT | runtime |
| frontend | `@jridgewell/trace-mapping` | 0.3.31 | MIT | runtime |
| frontend | `@keyv/bigmap` | 1.3.1 | MIT | desenvolvimento |
| frontend | `@keyv/serialize` | 1.1.1 | MIT | desenvolvimento |
| frontend | `@nodelib/fs.scandir` | 2.1.5 | MIT | desenvolvimento |
| frontend | `@nodelib/fs.stat` | 2.0.5 | MIT | desenvolvimento |
| frontend | `@nodelib/fs.walk` | 1.2.8 | MIT | desenvolvimento |
| frontend | `@one-ini/wasm` | 0.2.1 | MIT | desenvolvimento |
| frontend | `@oxc-project/types` | 0.151.0 | MIT | runtime |
| frontend | `@oxlint/binding-android-arm-eabi` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-android-arm64` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-darwin-arm64` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-darwin-x64` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-freebsd-x64` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-linux-arm-gnueabihf` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-linux-arm-musleabihf` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-linux-arm64-gnu` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-linux-arm64-musl` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-linux-ppc64-gnu` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-linux-riscv64-gnu` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-linux-riscv64-musl` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-linux-s390x-gnu` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-linux-x64-gnu` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-linux-x64-musl` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-openharmony-arm64` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-win32-arm64-msvc` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-win32-ia32-msvc` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@oxlint/binding-win32-x64-msvc` | 1.82.0 | MIT | desenvolvimento |
| frontend | `@polka/url` | 1.0.0-next.29 | MIT | desenvolvimento |
| frontend | `@rolldown/binding-android-arm-eabi` | 1.2.11 | MIT | runtime |
| frontend | `@rolldown/binding-android-arm64` | 1.2.11 | MIT | runtime |
| frontend | `@rolldown/binding-darwin-arm64` | 1.2.11 | MIT | runtime |
| frontend | `@rolldown/binding-darwin-x64` | 1.2.11 | MIT | runtime |
| frontend | `@rolldown/binding-freebsd-x64` | 1.2.11 | MIT | runtime |
| frontend | `@rolldown/binding-linux-arm-gnueabihf` | 1.2.11 | MIT | runtime |
| frontend | `@rolldown/binding-linux-arm64-gnu` | 1.2.11 | MIT | runtime |
| frontend | `@rolldown/binding-linux-arm64-musl` | 1.2.11 | MIT | runtime |
| frontend | `@rolldown/binding-linux-ppc64-gnu` | 1.2.11 | MIT | runtime |
| frontend | `@rolldown/binding-linux-s390x-gnu` | 1.2.11 | MIT | runtime |
| frontend | `@rolldown/binding-linux-x64-gnu` | 1.2.11 | MIT | runtime |
| frontend | `@rolldown/binding-linux-x64-musl` | 1.2.11 | MIT | runtime |
| frontend | `@rolldown/binding-openharmony-arm64` | 1.2.11 | MIT | runtime |
| frontend | `@rolldown/binding-win32-arm64-msvc` | 1.2.11 | MIT | runtime |
| frontend | `@rolldown/binding-win32-x64-msvc` | 1.2.11 | MIT | runtime |
| frontend | `@rolldown/pluginutils` | 1.0.1 | MIT | runtime |
| frontend | `@standard-schema/spec` | 1.1.0 | MIT | desenvolvimento |
| frontend | `@tailwindcss/node` | 4.3.3 | MIT | desenvolvimento |
| frontend | `@tailwindcss/node/node_modules/lightningcss` | 1.32.0 | MPL-2.0 | desenvolvimento |
| frontend | `@tailwindcss/node/node_modules/lightningcss-android-arm64` | 1.32.0 | MPL-2.0 | desenvolvimento |
| frontend | `@tailwindcss/node/node_modules/lightningcss-darwin-arm64` | 1.32.0 | MPL-2.0 | desenvolvimento |
| frontend | `@tailwindcss/node/node_modules/lightningcss-darwin-x64` | 1.32.0 | MPL-2.0 | desenvolvimento |
| frontend | `@tailwindcss/node/node_modules/lightningcss-freebsd-x64` | 1.32.0 | MPL-2.0 | desenvolvimento |
| frontend | `@tailwindcss/node/node_modules/lightningcss-linux-arm-gnueabihf` | 1.32.0 | MPL-2.0 | desenvolvimento |
| frontend | `@tailwindcss/node/node_modules/lightningcss-linux-arm64-gnu` | 1.32.0 | MPL-2.0 | desenvolvimento |
| frontend | `@tailwindcss/node/node_modules/lightningcss-linux-arm64-musl` | 1.32.0 | MPL-2.0 | desenvolvimento |
| frontend | `@tailwindcss/node/node_modules/lightningcss-linux-x64-gnu` | 1.32.0 | MPL-2.0 | desenvolvimento |
| frontend | `@tailwindcss/node/node_modules/lightningcss-linux-x64-musl` | 1.32.0 | MPL-2.0 | desenvolvimento |
| frontend | `@tailwindcss/node/node_modules/lightningcss-win32-arm64-msvc` | 1.32.0 | MPL-2.0 | desenvolvimento |
| frontend | `@tailwindcss/node/node_modules/lightningcss-win32-x64-msvc` | 1.32.0 | MPL-2.0 | desenvolvimento |
| frontend | `@tailwindcss/oxide` | 4.3.3 | MIT | desenvolvimento |
| frontend | `@tailwindcss/oxide-android-arm64` | 4.3.3 | MIT | desenvolvimento |
| frontend | `@tailwindcss/oxide-darwin-arm64` | 4.3.3 | MIT | desenvolvimento |
| frontend | `@tailwindcss/oxide-darwin-x64` | 4.3.3 | MIT | desenvolvimento |
| frontend | `@tailwindcss/oxide-freebsd-x64` | 4.3.3 | MIT | desenvolvimento |
| frontend | `@tailwindcss/oxide-linux-arm-gnueabihf` | 4.3.3 | MIT | desenvolvimento |
| frontend | `@tailwindcss/oxide-linux-arm64-gnu` | 4.3.3 | MIT | desenvolvimento |
| frontend | `@tailwindcss/oxide-linux-arm64-musl` | 4.3.3 | MIT | desenvolvimento |
| frontend | `@tailwindcss/oxide-linux-x64-gnu` | 4.3.3 | MIT | desenvolvimento |
| frontend | `@tailwindcss/oxide-linux-x64-musl` | 4.3.3 | MIT | desenvolvimento |
| frontend | `@tailwindcss/oxide-wasm32-wasi` | 4.3.3 | MIT | desenvolvimento |
| frontend | `@tailwindcss/oxide-win32-arm64-msvc` | 4.3.3 | MIT | desenvolvimento |
| frontend | `@tailwindcss/oxide-win32-x64-msvc` | 4.3.3 | MIT | desenvolvimento |
| frontend | `@tailwindcss/vite` | 4.3.3 | MIT | desenvolvimento |
| frontend | `@tsconfig/node24` | 24.0.5 | MIT | desenvolvimento |
| frontend | `@types/chai` | 5.2.3 | MIT | desenvolvimento |
| frontend | `@types/deep-eql` | 4.0.2 | MIT | desenvolvimento |
| frontend | `@types/esrecurse` | 4.3.1 | MIT | desenvolvimento |
| frontend | `@types/estree` | 1.0.9 | MIT | desenvolvimento |
| frontend | `@types/jsdom` | 30.0.0 | MIT | desenvolvimento |
| frontend | `@types/json-schema` | 7.0.15 | MIT | desenvolvimento |
| frontend | `@types/node` | 24.19.0 | MIT | runtime |
| frontend | `@types/node/node_modules/undici-types` | 7.24.6 | MIT | runtime |
| frontend | `@types/tough-cookie` | 4.0.5 | MIT | desenvolvimento |
| frontend | `@typescript-eslint/eslint-plugin` | 8.71.0 | MIT | desenvolvimento |
| frontend | `@typescript-eslint/eslint-plugin/node_modules/ignore` | 7.0.10 | MIT | desenvolvimento |
| frontend | `@typescript-eslint/parser` | 8.71.0 | MIT | desenvolvimento |
| frontend | `@typescript-eslint/project-service` | 8.71.0 | MIT | desenvolvimento |
| frontend | `@typescript-eslint/scope-manager` | 8.71.0 | MIT | desenvolvimento |
| frontend | `@typescript-eslint/tsconfig-utils` | 8.71.0 | MIT | desenvolvimento |
| frontend | `@typescript-eslint/type-utils` | 8.71.0 | MIT | desenvolvimento |
| frontend | `@typescript-eslint/types` | 8.71.0 | MIT | desenvolvimento |
| frontend | `@typescript-eslint/typescript-estree` | 8.71.0 | MIT | desenvolvimento |
| frontend | `@typescript-eslint/utils` | 8.71.0 | MIT | desenvolvimento |
| frontend | `@typescript-eslint/visitor-keys` | 8.71.0 | MIT | desenvolvimento |
| frontend | `@typescript-eslint/visitor-keys/node_modules/eslint-visitor-keys` | 5.0.1 | Apache-2.0 | desenvolvimento |
| frontend | `@vitejs/plugin-vue` | 6.0.9 | MIT | desenvolvimento |
| frontend | `@vitest/eslint-plugin` | 1.6.27 | MIT | desenvolvimento |
| frontend | `@vitest/expect` | 4.1.11 | MIT | desenvolvimento |
| frontend | `@vitest/mocker` | 4.1.11 | MIT | desenvolvimento |
| frontend | `@vitest/mocker/node_modules/estree-walker` | 3.0.3 | MIT | desenvolvimento |
| frontend | `@vitest/pretty-format` | 4.1.11 | MIT | desenvolvimento |
| frontend | `@vitest/runner` | 4.1.11 | MIT | desenvolvimento |
| frontend | `@vitest/snapshot` | 4.1.11 | MIT | desenvolvimento |
| frontend | `@vitest/spy` | 4.1.11 | MIT | desenvolvimento |
| frontend | `@vitest/utils` | 4.1.11 | MIT | desenvolvimento |
| frontend | `@volar/language-core` | 2.4.28 | MIT | desenvolvimento |
| frontend | `@volar/source-map` | 2.4.28 | MIT | desenvolvimento |
| frontend | `@volar/typescript` | 2.4.28 | MIT | desenvolvimento |
| frontend | `@vue-macros/common` | 3.1.4 | MIT | runtime |
| frontend | `@vue/babel-helper-vue-transform-on` | 1.5.0 | MIT | desenvolvimento |
| frontend | `@vue/babel-plugin-jsx` | 1.5.0 | MIT | desenvolvimento |
| frontend | `@vue/babel-plugin-resolve-type` | 1.5.0 | MIT | desenvolvimento |
| frontend | `@vue/compiler-core` | 3.5.43 | MIT | runtime |
| frontend | `@vue/compiler-dom` | 3.5.43 | MIT | runtime |
| frontend | `@vue/compiler-sfc` | 3.5.43 | MIT | runtime |
| frontend | `@vue/compiler-ssr` | 3.5.43 | MIT | runtime |
| frontend | `@vue/devtools-api` | 8.2.1 | MIT | runtime |
| frontend | `@vue/devtools-core` | 8.2.1 | MIT | desenvolvimento |
| frontend | `@vue/devtools-kit` | 8.2.1 | MIT | runtime |
| frontend | `@vue/devtools-shared` | 8.2.1 | MIT | runtime |
| frontend | `@vue/eslint-config-typescript` | 14.9.0 | MIT | desenvolvimento |
| frontend | `@vue/language-core` | 3.3.11 | MIT | desenvolvimento |
| frontend | `@vue/language-core/node_modules/picomatch` | 4.0.7 | MIT | desenvolvimento |
| frontend | `@vue/reactivity` | 3.5.43 | MIT | runtime |
| frontend | `@vue/runtime-core` | 3.5.43 | MIT | runtime |
| frontend | `@vue/runtime-dom` | 3.5.43 | MIT | runtime |
| frontend | `@vue/server-renderer` | 3.5.43 | MIT | runtime |
| frontend | `@vue/shared` | 3.5.43 | MIT | runtime |
| frontend | `@vue/test-utils` | 2.5.1 | MIT | desenvolvimento |
| frontend | `@vue/tsconfig` | 0.9.1 | MIT | desenvolvimento |
| frontend | `abbrev` | 5.0.0 | ISC | desenvolvimento |
| frontend | `acorn` | 8.18.0 | MIT | runtime |
| frontend | `acorn-jsx` | 5.3.2 | MIT | desenvolvimento |
| frontend | `ajv` | 6.15.0 | MIT | desenvolvimento |
| frontend | `alien-signals` | 3.2.1 | MIT | desenvolvimento |
| frontend | `ansi-styles` | 7.0.0 | MIT | desenvolvimento |
| frontend | `ansis` | 4.4.0 | ISC | desenvolvimento |
| frontend | `assertion-error` | 2.0.1 | MIT | desenvolvimento |
| frontend | `ast-kit` | 2.2.0 | MIT | runtime |
| frontend | `ast-walker-scope` | 0.9.0 | MIT | runtime |
| frontend | `balanced-match` | 4.0.4 | MIT | desenvolvimento |
| frontend | `baseline-browser-mapping` | 2.11.26 | Apache-2.0 | desenvolvimento |
| frontend | `bidi-js` | 1.1.0 | MIT | desenvolvimento |
| frontend | `birpc` | 2.9.0 | MIT | runtime |
| frontend | `boolbase` | 1.0.0 | ISC | desenvolvimento |
| frontend | `brace-expansion` | 5.0.12 | MIT | desenvolvimento |
| frontend | `braces` | 3.0.3 | MIT | desenvolvimento |
| frontend | `browserslist` | 4.29.2 | MIT | desenvolvimento |
| frontend | `bundle-name` | 4.1.1 | MIT | desenvolvimento |
| frontend | `cacheable` | 2.5.0 | MIT | desenvolvimento |
| frontend | `caniuse-lite` | 1.0.30001813 | CC-BY-4.0 | desenvolvimento |
| frontend | `chai` | 6.2.2 | MIT | desenvolvimento |
| frontend | `chokidar` | 5.0.0 | MIT | runtime |
| frontend | `commander` | 14.0.3 | MIT | desenvolvimento |
| frontend | `confbox` | 0.2.4 | MIT | runtime |
| frontend | `config-chain` | 1.1.13 | MIT | desenvolvimento |
| frontend | `convert-source-map` | 2.0.0 | MIT | desenvolvimento |
| frontend | `cross-spawn` | 7.0.6 | MIT | desenvolvimento |
| frontend | `css-tree` | 3.2.1 | MIT | desenvolvimento |
| frontend | `cssesc` | 3.0.0 | MIT | desenvolvimento |
| frontend | `csstype` | 3.2.3 | MIT | runtime |
| frontend | `data-urls` | 7.0.0 | MIT | desenvolvimento |
| frontend | `data-urls/node_modules/whatwg-url` | 16.0.1 | MIT | desenvolvimento |
| frontend | `debug` | 4.4.3 | MIT | desenvolvimento |
| frontend | `decimal.js` | 10.6.0 | MIT | desenvolvimento |
| frontend | `deep-is` | 0.1.4 | MIT | desenvolvimento |
| frontend | `default-browser` | 5.5.1 | MIT | desenvolvimento |
| frontend | `default-browser-id` | 5.0.1 | MIT | desenvolvimento |
| frontend | `define-lazy-prop` | 3.0.0 | MIT | desenvolvimento |
| frontend | `detect-libc` | 2.1.2 | Apache-2.0 | runtime |
| frontend | `editorconfig` | 3.0.2 | MIT | desenvolvimento |
| frontend | `electron-to-chromium` | 1.5.440 | ISC | desenvolvimento |
| frontend | `enhanced-resolve` | 5.26.0 | MIT | desenvolvimento |
| frontend | `entities` | 7.0.1 | BSD-2-Clause | runtime |
| frontend | `error-stack-parser-es` | 1.0.5 | MIT | desenvolvimento |
| frontend | `es-module-lexer` | 2.3.2 | MIT | desenvolvimento |
| frontend | `escalade` | 3.2.0 | MIT | desenvolvimento |
| frontend | `escape-string-regexp` | 4.0.0 | MIT | desenvolvimento |
| frontend | `eslint` | 10.11.0 | MIT | desenvolvimento |
| frontend | `eslint-config-prettier` | 10.1.8 | MIT | desenvolvimento |
| frontend | `eslint-plugin-oxlint` | 1.82.0 | MIT | desenvolvimento |
| frontend | `eslint-plugin-vue` | 10.11.1 | MIT | desenvolvimento |
| frontend | `eslint-scope` | 9.1.2 | BSD-2-Clause | desenvolvimento |
| frontend | `eslint-visitor-keys` | 3.4.3 | Apache-2.0 | desenvolvimento |
| frontend | `eslint/node_modules/eslint-visitor-keys` | 5.0.1 | Apache-2.0 | desenvolvimento |
| frontend | `espree` | 11.2.0 | BSD-2-Clause | desenvolvimento |
| frontend | `espree/node_modules/eslint-visitor-keys` | 5.0.1 | Apache-2.0 | desenvolvimento |
| frontend | `esquery` | 1.7.0 | BSD-3-Clause | desenvolvimento |
| frontend | `esrecurse` | 4.3.0 | BSD-2-Clause | desenvolvimento |
| frontend | `estraverse` | 5.3.0 | BSD-2-Clause | desenvolvimento |
| frontend | `estree-walker` | 2.0.2 | MIT | runtime |
| frontend | `esutils` | 2.0.3 | BSD-2-Clause | desenvolvimento |
| frontend | `expect-type` | 1.4.0 | Apache-2.0 | desenvolvimento |
| frontend | `exsolve` | 1.1.1 | MIT | runtime |
| frontend | `fast-deep-equal` | 3.1.3 | MIT | desenvolvimento |
| frontend | `fast-glob` | 3.3.3 | MIT | desenvolvimento |
| frontend | `fast-glob/node_modules/glob-parent` | 5.1.2 | ISC | desenvolvimento |
| frontend | `fast-json-stable-stringify` | 2.1.0 | MIT | desenvolvimento |
| frontend | `fast-levenshtein` | 2.0.6 | MIT | desenvolvimento |
| frontend | `fastq` | 1.20.3 | ISC | desenvolvimento |
| frontend | `file-entry-cache` | 11.1.5 | MIT | desenvolvimento |
| frontend | `fill-range` | 7.1.1 | MIT | desenvolvimento |
| frontend | `find-up` | 5.0.0 | MIT | desenvolvimento |
| frontend | `flat-cache` | 6.1.23 | MIT | desenvolvimento |
| frontend | `flatted` | 3.4.4 | ISC | desenvolvimento |
| frontend | `fsevents` | 2.3.3 | MIT | runtime |
| frontend | `gensync` | 1.0.0-beta.2 | MIT | desenvolvimento |
| frontend | `glob` | 13.0.6 | BlueOak-1.0.0 | desenvolvimento |
| frontend | `glob-parent` | 6.0.2 | ISC | desenvolvimento |
| frontend | `graceful-fs` | 4.2.11 | ISC | desenvolvimento |
| frontend | `hashery` | 1.5.1 | MIT | desenvolvimento |
| frontend | `hookable` | 5.5.3 | MIT | runtime |
| frontend | `hookified` | 1.15.1 | MIT | desenvolvimento |
| frontend | `html-encoding-sniffer` | 7.0.0 | MIT | desenvolvimento |
| frontend | `ignore` | 5.3.2 | MIT | desenvolvimento |
| frontend | `imurmurhash` | 0.1.4 | MIT | desenvolvimento |
| frontend | `ini` | 1.3.8 | ISC | desenvolvimento |
| frontend | `is-docker` | 3.0.0 | MIT | desenvolvimento |
| frontend | `is-extglob` | 2.1.1 | MIT | desenvolvimento |
| frontend | `is-glob` | 4.0.3 | MIT | desenvolvimento |
| frontend | `is-in-ssh` | 1.0.0 | MIT | desenvolvimento |
| frontend | `is-inside-container` | 1.0.0 | MIT | desenvolvimento |
| frontend | `is-number` | 7.0.0 | MIT | desenvolvimento |
| frontend | `is-potential-custom-element-name` | 1.0.1 | MIT | desenvolvimento |
| frontend | `is-wsl` | 3.1.1 | MIT | desenvolvimento |
| frontend | `isexe` | 2.0.0 | ISC | desenvolvimento |
| frontend | `jiti` | 2.7.0 | MIT | runtime |
| frontend | `js-beautify` | 2.0.3 | MIT | desenvolvimento |
| frontend | `js-cookie` | 3.0.8 | MIT | desenvolvimento |
| frontend | `js-tokens` | 4.0.0 | MIT | desenvolvimento |
| frontend | `jsdom` | 30.1.1 | MIT | desenvolvimento |
| frontend | `jsesc` | 3.1.0 | MIT | desenvolvimento |
| frontend | `json-parse-even-better-errors` | 6.0.0 | MIT | desenvolvimento |
| frontend | `json-schema-traverse` | 0.4.1 | MIT | desenvolvimento |
| frontend | `json-stable-stringify-without-jsonify` | 1.0.1 | MIT | desenvolvimento |
| frontend | `json5` | 2.2.3 | MIT | desenvolvimento |
| frontend | `jsonc-parser` | 3.3.1 | MIT | desenvolvimento |
| frontend | `keyv` | 5.6.0 | MIT | desenvolvimento |
| frontend | `kolorist` | 1.8.0 | MIT | desenvolvimento |
| frontend | `levn` | 0.4.1 | MIT | desenvolvimento |
| frontend | `lightningcss` | 1.33.0 | MPL-2.0 | runtime |
| frontend | `lightningcss-android-arm64` | 1.33.0 | MPL-2.0 | runtime |
| frontend | `lightningcss-darwin-arm64` | 1.33.0 | MPL-2.0 | runtime |
| frontend | `lightningcss-darwin-x64` | 1.33.0 | MPL-2.0 | runtime |
| frontend | `lightningcss-freebsd-x64` | 1.33.0 | MPL-2.0 | runtime |
| frontend | `lightningcss-linux-arm-gnueabihf` | 1.33.0 | MPL-2.0 | runtime |
| frontend | `lightningcss-linux-arm64-gnu` | 1.33.0 | MPL-2.0 | runtime |
| frontend | `lightningcss-linux-arm64-musl` | 1.33.0 | MPL-2.0 | runtime |
| frontend | `lightningcss-linux-x64-gnu` | 1.33.0 | MPL-2.0 | runtime |
| frontend | `lightningcss-linux-x64-musl` | 1.33.0 | MPL-2.0 | runtime |
| frontend | `lightningcss-win32-arm64-msvc` | 1.33.0 | MPL-2.0 | runtime |
| frontend | `lightningcss-win32-x64-msvc` | 1.33.0 | MPL-2.0 | runtime |
| frontend | `local-pkg` | 1.2.1 | MIT | runtime |
| frontend | `locate-path` | 6.0.0 | MIT | desenvolvimento |
| frontend | `lru-cache` | 11.5.3 | BlueOak-1.0.0 | desenvolvimento |
| frontend | `magic-string` | 0.30.21 | MIT | runtime |
| frontend | `magic-string-ast` | 1.0.3 | MIT | runtime |
| frontend | `mdn-data` | 2.27.1 | CC0-1.0 | desenvolvimento |
| frontend | `memorystream` | 0.3.1 | NAO DECLARADA | desenvolvimento |
| frontend | `merge2` | 1.4.1 | MIT | desenvolvimento |
| frontend | `micromatch` | 4.0.8 | MIT | desenvolvimento |
| frontend | `minimatch` | 10.2.6 | BlueOak-1.0.0 | desenvolvimento |
| frontend | `minipass` | 7.1.3 | BlueOak-1.0.0 | desenvolvimento |
| frontend | `mlly` | 1.8.2 | MIT | runtime |
| frontend | `mlly/node_modules/confbox` | 0.1.8 | MIT | runtime |
| frontend | `mlly/node_modules/pkg-types` | 1.3.1 | MIT | runtime |
| frontend | `mrmime` | 2.0.1 | MIT | desenvolvimento |
| frontend | `ms` | 2.1.3 | MIT | desenvolvimento |
| frontend | `muggle-string` | 0.4.1 | MIT | runtime |
| frontend | `nanoid` | 3.3.19 | MIT | runtime |
| frontend | `natural-compare` | 1.4.0 | MIT | desenvolvimento |
| frontend | `node-releases` | 2.0.57 | MIT | desenvolvimento |
| frontend | `nopt` | 10.0.1 | ISC | desenvolvimento |
| frontend | `nostics` | 1.3.0 | MIT | runtime |
| frontend | `npm-normalize-package-bin` | 6.0.0 | ISC | desenvolvimento |
| frontend | `npm-run-all2` | 9.0.3 | MIT | desenvolvimento |
| frontend | `npm-run-all2/node_modules/isexe` | 4.0.0 | BlueOak-1.0.0 | desenvolvimento |
| frontend | `npm-run-all2/node_modules/picomatch` | 4.0.7 | MIT | desenvolvimento |
| frontend | `npm-run-all2/node_modules/which` | 7.0.0 | ISC | desenvolvimento |
| frontend | `nth-check` | 2.1.1 | BSD-2-Clause | desenvolvimento |
| frontend | `obug` | 2.2.1 | MIT | desenvolvimento |
| frontend | `ohash` | 2.0.12 | MIT | desenvolvimento |
| frontend | `open` | 11.0.4 | MIT | desenvolvimento |
| frontend | `optionator` | 0.9.4 | MIT | desenvolvimento |
| frontend | `oxlint` | 1.82.0 | MIT | desenvolvimento |
| frontend | `p-limit` | 3.1.0 | MIT | desenvolvimento |
| frontend | `p-locate` | 5.0.0 | MIT | desenvolvimento |
| frontend | `parse5` | 8.0.1 | MIT | desenvolvimento |
| frontend | `parse5/node_modules/entities` | 8.1.0 | BSD-2-Clause | desenvolvimento |
| frontend | `path-browserify` | 1.0.1 | MIT | desenvolvimento |
| frontend | `path-exists` | 4.0.0 | MIT | desenvolvimento |
| frontend | `path-key` | 3.1.1 | MIT | desenvolvimento |
| frontend | `path-scurry` | 2.0.2 | BlueOak-1.0.0 | desenvolvimento |
| frontend | `pathe` | 2.0.3 | MIT | runtime |
| frontend | `perfect-debounce` | 2.1.0 | MIT | runtime |
| frontend | `picocolors` | 1.1.1 | ISC | runtime |
| frontend | `picomatch` | 2.3.2 | MIT | desenvolvimento |
| frontend | `pidtree` | 1.0.0 | MIT | desenvolvimento |
| frontend | `pinia` | 4.0.3 | MIT | runtime |
| frontend | `pkg-types` | 2.3.3 | MIT | runtime |
| frontend | `pkg-types/node_modules/confbox` | 0.3.1 | MIT | runtime |
| frontend | `postcss` | 8.5.28 | MIT | runtime |
| frontend | `postcss-selector-parser` | 7.1.6 | MIT | desenvolvimento |
| frontend | `powershell-utils` | 0.2.1 | MIT | desenvolvimento |
| frontend | `prelude-ls` | 1.2.1 | MIT | desenvolvimento |
| frontend | `prettier` | 3.9.6 | MIT | desenvolvimento |
| frontend | `proto-list` | 1.2.4 | ISC | desenvolvimento |
| frontend | `punycode` | 2.3.1 | MIT | desenvolvimento |
| frontend | `qified` | 0.10.1 | MIT | desenvolvimento |
| frontend | `qified/node_modules/hookified` | 2.2.0 | MIT | desenvolvimento |
| frontend | `quansync` | 0.2.11 | MIT | runtime |
| frontend | `queue-microtask` | 1.2.3 | MIT | desenvolvimento |
| frontend | `read-package-json-fast` | 6.0.0 | ISC | desenvolvimento |
| frontend | `readdirp` | 5.1.1 | MIT | runtime |
| frontend | `require-from-string` | 2.0.2 | MIT | desenvolvimento |
| frontend | `reusify` | 1.1.0 | MIT | desenvolvimento |
| frontend | `rolldown` | 1.2.11 | MIT | runtime |
| frontend | `run-applescript` | 7.1.0 | MIT | desenvolvimento |
| frontend | `run-parallel` | 1.2.0 | MIT | desenvolvimento |
| frontend | `saxes` | 6.0.0 | ISC | desenvolvimento |
| frontend | `scule` | 1.3.0 | MIT | runtime |
| frontend | `semver` | 7.8.5 | ISC | desenvolvimento |
| frontend | `shebang-command` | 2.0.0 | MIT | desenvolvimento |
| frontend | `shebang-regex` | 3.0.0 | MIT | desenvolvimento |
| frontend | `shell-quote` | 1.11.0 | MIT | desenvolvimento |
| frontend | `siginfo` | 2.0.0 | ISC | desenvolvimento |
| frontend | `sirv` | 3.0.2 | MIT | desenvolvimento |
| frontend | `source-map-js` | 1.2.1 | BSD-3-Clause | runtime |
| frontend | `stackback` | 0.0.2 | MIT | desenvolvimento |
| frontend | `std-env` | 4.3.0 | MIT | desenvolvimento |
| frontend | `tailwindcss` | 4.3.3 | MIT | desenvolvimento |
| frontend | `tapable` | 2.3.3 | MIT | desenvolvimento |
| frontend | `tinybench` | 2.9.0 | MIT | desenvolvimento |
| frontend | `tinyexec` | 1.3.1 | MIT | desenvolvimento |
| frontend | `tinyglobby` | 0.2.17 | MIT | runtime |
| frontend | `tinyglobby/node_modules/fdir` | 6.5.0 | MIT | runtime |
| frontend | `tinyglobby/node_modules/picomatch` | 4.0.7 | MIT | runtime |
| frontend | `tinyrainbow` | 3.1.1 | MIT | desenvolvimento |
| frontend | `tldts` | 7.4.16 | MIT | desenvolvimento |
| frontend | `tldts-core` | 7.4.16 | MIT | desenvolvimento |
| frontend | `to-regex-range` | 5.0.1 | MIT | desenvolvimento |
| frontend | `totalist` | 3.0.1 | MIT | desenvolvimento |
| frontend | `tough-cookie` | 6.0.2 | BSD-3-Clause | desenvolvimento |
| frontend | `tr46` | 6.0.0 | MIT | desenvolvimento |
| frontend | `ts-api-utils` | 2.5.0 | MIT | desenvolvimento |
| frontend | `type-check` | 0.4.0 | MIT | desenvolvimento |
| frontend | `typescript` | 6.0.3 | Apache-2.0 | runtime |
| frontend | `typescript-eslint` | 8.71.0 | MIT | desenvolvimento |
| frontend | `ufo` | 1.6.4 | MIT | runtime |
| frontend | `undici` | 8.11.2 | MIT | desenvolvimento |
| frontend | `undici-types` | 8.11.2 | MIT | desenvolvimento |
| frontend | `unplugin` | 3.4.0 | MIT | runtime |
| frontend | `unplugin-utils` | 0.3.2 | MIT | runtime |
| frontend | `unplugin-utils/node_modules/picomatch` | 4.0.7 | MIT | runtime |
| frontend | `unplugin/node_modules/picomatch` | 4.0.7 | MIT | runtime |
| frontend | `update-browserslist-db` | 1.3.3 | MIT | desenvolvimento |
| frontend | `uri-js` | 4.4.1 | BSD-2-Clause | desenvolvimento |
| frontend | `util-deprecate` | 1.0.2 | MIT | desenvolvimento |
| frontend | `vite` | 8.3.1 | MIT | runtime |
| frontend | `vite-dev-rpc` | 2.0.0 | MIT | desenvolvimento |
| frontend | `vite-dev-rpc/node_modules/birpc` | 4.2.0 | MIT | desenvolvimento |
| frontend | `vite-hot-client` | 2.2.0 | MIT | desenvolvimento |
| frontend | `vite-plugin-inspect` | 11.4.1 | MIT | desenvolvimento |
| frontend | `vite-plugin-vue-devtools` | 8.2.1 | MIT | desenvolvimento |
| frontend | `vite-plugin-vue-inspector` | 6.0.0 | MIT | desenvolvimento |
| frontend | `vite/node_modules/picomatch` | 4.0.7 | MIT | runtime |
| frontend | `vitest` | 4.1.11 | MIT | desenvolvimento |
| frontend | `vitest/node_modules/picomatch` | 4.0.7 | MIT | desenvolvimento |
| frontend | `vscode-uri` | 3.2.0 | MIT | desenvolvimento |
| frontend | `vue` | 3.5.43 | MIT | runtime |
| frontend | `vue-component-type-helpers` | 3.3.11 | MIT | desenvolvimento |
| frontend | `vue-eslint-parser` | 10.4.1 | MIT | desenvolvimento |
| frontend | `vue-eslint-parser/node_modules/eslint-visitor-keys` | 5.0.1 | Apache-2.0 | desenvolvimento |
| frontend | `vue-router` | 5.3.1 | MIT | runtime |
| frontend | `vue-router/node_modules/picomatch` | 4.0.7 | MIT | runtime |
| frontend | `vue-tsc` | 3.3.11 | MIT | desenvolvimento |
| frontend | `w3c-xmlserializer` | 6.0.0 | MIT | desenvolvimento |
| frontend | `webidl-conversions` | 8.0.1 | BSD-2-Clause | desenvolvimento |
| frontend | `webpack-virtual-modules` | 0.6.2 | MIT | runtime |
| frontend | `whatwg-mimetype` | 5.0.0 | MIT | desenvolvimento |
| frontend | `whatwg-url` | 17.1.2 | MIT | desenvolvimento |
| frontend | `which` | 2.0.2 | ISC | desenvolvimento |
| frontend | `why-is-node-running` | 2.3.0 | MIT | desenvolvimento |
| frontend | `word-wrap` | 1.2.5 | MIT | desenvolvimento |
| frontend | `wsl-utils` | 1.0.0 | MIT | desenvolvimento |
| frontend | `wsl-utils/node_modules/powershell-utils` | 0.1.0 | MIT | desenvolvimento |
| frontend | `xml-name-validator` | 5.0.0 | Apache-2.0 | desenvolvimento |
| frontend | `xmlchars` | 2.2.0 | MIT | desenvolvimento |
| frontend | `yallist` | 3.1.1 | ISC | desenvolvimento |
| frontend | `yocto-queue` | 0.1.0 | MIT | desenvolvimento |
| raiz | `@commander-js/extra-typings` | 15.0.0 | MIT | desenvolvimento |
| raiz | `@gar/promise-retry` | 1.0.3 | MIT | desenvolvimento |
| raiz | `@isaacs/fs-minipass` | 4.0.1 | ISC | desenvolvimento |
| raiz | `@isaacs/string-locale-compare` | 1.1.0 | ISC | desenvolvimento |
| raiz | `@npmcli/agent` | 5.0.2 | ISC | desenvolvimento |
| raiz | `@npmcli/arborist` | 10.0.4 | ISC | desenvolvimento |
| raiz | `@npmcli/fs` | 6.0.0 | ISC | desenvolvimento |
| raiz | `@npmcli/git` | 8.0.0 | ISC | desenvolvimento |
| raiz | `@npmcli/installed-package-contents` | 5.0.0 | ISC | desenvolvimento |
| raiz | `@npmcli/map-workspaces` | 6.0.0 | ISC | desenvolvimento |
| raiz | `@npmcli/metavuln-calculator` | 10.0.0 | ISC | desenvolvimento |
| raiz | `@npmcli/name-from-folder` | 5.0.0 | ISC | desenvolvimento |
| raiz | `@npmcli/node-gyp` | 6.0.0 | ISC | desenvolvimento |
| raiz | `@npmcli/package-json` | 8.0.0 | ISC | desenvolvimento |
| raiz | `@npmcli/promise-spawn` | 10.0.1 | ISC | desenvolvimento |
| raiz | `@npmcli/query` | 5.0.0 | ISC | desenvolvimento |
| raiz | `@npmcli/redact` | 5.0.0 | ISC | desenvolvimento |
| raiz | `@npmcli/run-script` | 11.0.0 | ISC | desenvolvimento |
| raiz | `@sigstore/bundle` | 5.0.1 | Apache-2.0 | desenvolvimento |
| raiz | `@sigstore/core` | 4.0.1 | Apache-2.0 | desenvolvimento |
| raiz | `@sigstore/protobuf-specs` | 0.5.2 | Apache-2.0 | desenvolvimento |
| raiz | `@sigstore/sign` | 5.1.0 | Apache-2.0 | desenvolvimento |
| raiz | `@sigstore/tuf` | 5.0.1 | Apache-2.0 | desenvolvimento |
| raiz | `@sigstore/verify` | 4.1.3 | Apache-2.0 | desenvolvimento |
| raiz | `@tufjs/canonical-json` | 2.0.0 | MIT | desenvolvimento |
| raiz | `@tufjs/models` | 5.0.2 | MIT | desenvolvimento |
| raiz | `abbrev` | 5.0.0 | ISC | desenvolvimento |
| raiz | `agent-base` | 9.0.0 | MIT | desenvolvimento |
| raiz | `ansi-colors` | 4.1.3 | MIT | desenvolvimento |
| raiz | `ansi-regex` | 5.0.1 | MIT | desenvolvimento |
| raiz | `ansi-styles` | 4.3.0 | MIT | desenvolvimento |
| raiz | `argparse` | 3.0.4 | PSF-2.0 | desenvolvimento |
| raiz | `balanced-match` | 4.0.4 | MIT | desenvolvimento |
| raiz | `base64-js` | 1.5.1 | MIT | desenvolvimento |
| raiz | `bin-links` | 7.0.1 | ISC | desenvolvimento |
| raiz | `bl` | 4.1.0 | MIT | desenvolvimento |
| raiz | `brace-expansion` | 5.0.12 | MIT | desenvolvimento |
| raiz | `buffer` | 5.7.1 | MIT | desenvolvimento |
| raiz | `cacache` | 21.0.1 | ISC | desenvolvimento |
| raiz | `chalk` | 4.1.2 | MIT | desenvolvimento |
| raiz | `chownr` | 3.0.0 | BlueOak-1.0.0 | desenvolvimento |
| raiz | `cli-cursor` | 3.1.0 | MIT | desenvolvimento |
| raiz | `cli-spinners` | 3.4.0 | MIT | desenvolvimento |
| raiz | `clone` | 1.0.4 | MIT | desenvolvimento |
| raiz | `cmd-shim` | 9.0.2 | ISC | desenvolvimento |
| raiz | `color-convert` | 2.0.1 | MIT | desenvolvimento |
| raiz | `color-name` | 1.1.4 | MIT | desenvolvimento |
| raiz | `commander` | 15.0.0 | MIT | desenvolvimento |
| raiz | `common-ancestor-path` | 2.0.0 | BlueOak-1.0.0 | desenvolvimento |
| raiz | `content-type` | 2.1.0 | MIT | desenvolvimento |
| raiz | `cosmiconfig` | 10.0.1 | MIT | desenvolvimento |
| raiz | `cssesc` | 3.0.0 | MIT | desenvolvimento |
| raiz | `debug` | 4.4.3 | MIT | desenvolvimento |
| raiz | `defaults` | 1.0.4 | MIT | desenvolvimento |
| raiz | `diff` | 8.0.4 | BSD-3-Clause | desenvolvimento |
| raiz | `enquirer` | 2.4.1 | MIT | desenvolvimento |
| raiz | `env-paths` | 2.2.1 | MIT | desenvolvimento |
| raiz | `exponential-backoff` | 3.1.3 | Apache-2.0 | desenvolvimento |
| raiz | `fdir` | 6.5.0 | MIT | desenvolvimento |
| raiz | `fs-minipass` | 3.0.3 | ISC | desenvolvimento |
| raiz | `generate-license-file` | 4.2.5 | ISC | desenvolvimento |
| raiz | `glob` | 13.0.7 | BlueOak-1.0.0 | desenvolvimento |
| raiz | `graceful-fs` | 4.2.11 | ISC | desenvolvimento |
| raiz | `has-flag` | 4.0.0 | MIT | desenvolvimento |
| raiz | `hosted-git-info` | 10.1.1 | ISC | desenvolvimento |
| raiz | `http-cache-semantics` | 4.3.0 | BSD-2-Clause | desenvolvimento |
| raiz | `http-proxy-agent` | 9.1.0 | MIT | desenvolvimento |
| raiz | `https-proxy-agent` | 9.1.0 | MIT | desenvolvimento |
| raiz | `iconv-lite` | 0.7.3 | MIT | desenvolvimento |
| raiz | `ieee754` | 1.2.1 | BSD-3-Clause | desenvolvimento |
| raiz | `ignore-walk` | 9.0.0 | ISC | desenvolvimento |
| raiz | `inherits` | 2.0.4 | ISC | desenvolvimento |
| raiz | `ini` | 7.0.0 | ISC | desenvolvimento |
| raiz | `ip-address` | 10.7.6 | MIT | desenvolvimento |
| raiz | `is-interactive` | 1.0.0 | MIT | desenvolvimento |
| raiz | `is-unicode-supported` | 0.1.0 | MIT | desenvolvimento |
| raiz | `isexe` | 4.0.0 | BlueOak-1.0.0 | desenvolvimento |
| raiz | `js-yaml` | 5.5.0 | MIT | desenvolvimento |
| raiz | `json-parse-even-better-errors` | 6.0.0 | MIT | desenvolvimento |
| raiz | `json-stringify-nice` | 1.1.4 | ISC | desenvolvimento |
| raiz | `json5` | 2.2.3 | MIT | desenvolvimento |
| raiz | `jsonparse` | 1.3.1 | MIT | desenvolvimento |
| raiz | `just-diff` | 6.0.2 | MIT | desenvolvimento |
| raiz | `just-diff-apply` | 5.5.0 | MIT | desenvolvimento |
| raiz | `log-symbols` | 4.1.0 | MIT | desenvolvimento |
| raiz | `lru-cache` | 11.5.3 | BlueOak-1.0.0 | desenvolvimento |
| raiz | `make-fetch-happen` | 16.0.1 | ISC | desenvolvimento |
| raiz | `mimic-fn` | 2.1.0 | MIT | desenvolvimento |
| raiz | `minimatch` | 10.2.6 | BlueOak-1.0.0 | desenvolvimento |
| raiz | `minipass` | 7.1.3 | BlueOak-1.0.0 | desenvolvimento |
| raiz | `minipass-collect` | 2.0.1 | ISC | desenvolvimento |
| raiz | `minipass-fetch` | 6.0.0 | MIT | desenvolvimento |
| raiz | `minipass-flush` | 1.0.7 | BlueOak-1.0.0 | desenvolvimento |
| raiz | `minipass-flush/node_modules/minipass` | 3.3.6 | ISC | desenvolvimento |
| raiz | `minipass-flush/node_modules/yallist` | 4.0.0 | ISC | desenvolvimento |
| raiz | `minipass-pipeline` | 1.2.4 | ISC | desenvolvimento |
| raiz | `minipass-pipeline/node_modules/minipass` | 3.3.6 | ISC | desenvolvimento |
| raiz | `minipass-pipeline/node_modules/yallist` | 4.0.0 | ISC | desenvolvimento |
| raiz | `minipass-sized` | 2.0.0 | ISC | desenvolvimento |
| raiz | `minizlib` | 3.1.0 | MIT | desenvolvimento |
| raiz | `ms` | 2.1.3 | MIT | desenvolvimento |
| raiz | `negotiator` | 1.1.0 | MIT | desenvolvimento |
| raiz | `node-gyp` | 13.1.0 | MIT | desenvolvimento |
| raiz | `nopt` | 10.0.1 | ISC | desenvolvimento |
| raiz | `npm-bundled` | 6.0.0 | ISC | desenvolvimento |
| raiz | `npm-install-checks` | 9.0.0 | BSD-2-Clause | desenvolvimento |
| raiz | `npm-normalize-package-bin` | 6.0.0 | ISC | desenvolvimento |
| raiz | `npm-package-arg` | 14.0.0 | ISC | desenvolvimento |
| raiz | `npm-packlist` | 11.3.0 | ISC | desenvolvimento |
| raiz | `npm-pick-manifest` | 12.0.0 | ISC | desenvolvimento |
| raiz | `npm-registry-fetch` | 20.0.1 | ISC | desenvolvimento |
| raiz | `onetime` | 5.1.2 | MIT | desenvolvimento |
| raiz | `ora` | 5.4.1 | MIT | desenvolvimento |
| raiz | `ora/node_modules/cli-spinners` | 2.9.2 | MIT | desenvolvimento |
| raiz | `p-map` | 7.1.1 | MIT | desenvolvimento |
| raiz | `pacote` | 22.0.1 | ISC | desenvolvimento |
| raiz | `parse-conflict-json` | 6.0.0 | ISC | desenvolvimento |
| raiz | `path-scurry` | 2.0.2 | BlueOak-1.0.0 | desenvolvimento |
| raiz | `picomatch` | 4.0.7 | MIT | desenvolvimento |
| raiz | `postcss-selector-parser` | 7.1.7 | MIT | desenvolvimento |
| raiz | `proc-log` | 7.0.0 | ISC | desenvolvimento |
| raiz | `proggy` | 4.0.0 | ISC | desenvolvimento |
| raiz | `promise-all-reject-late` | 1.0.1 | ISC | desenvolvimento |
| raiz | `promise-call-limit` | 3.0.2 | ISC | desenvolvimento |
| raiz | `proxy-agent-negotiate` | 1.1.0 | MIT | desenvolvimento |
| raiz | `read-cmd-shim` | 7.0.1 | ISC | desenvolvimento |
| raiz | `readable-stream` | 3.6.2 | MIT | desenvolvimento |
| raiz | `restore-cursor` | 3.1.0 | MIT | desenvolvimento |
| raiz | `safe-buffer` | 5.2.1 | MIT | desenvolvimento |
| raiz | `safer-buffer` | 2.1.2 | MIT | desenvolvimento |
| raiz | `semver` | 7.8.6 | ISC | desenvolvimento |
| raiz | `signal-exit` | 3.0.7 | ISC | desenvolvimento |
| raiz | `sigstore` | 5.0.1 | Apache-2.0 | desenvolvimento |
| raiz | `smart-buffer` | 4.2.0 | MIT | desenvolvimento |
| raiz | `socks` | 2.8.10 | MIT | desenvolvimento |
| raiz | `socks-proxy-agent` | 10.1.0 | MIT | desenvolvimento |
| raiz | `spdx-exceptions` | 2.5.0 | CC-BY-3.0 | desenvolvimento |
| raiz | `spdx-expression-parse` | 4.0.0 | MIT | desenvolvimento |
| raiz | `spdx-license-ids` | 3.0.24 | CC0-1.0 | desenvolvimento |
| raiz | `ssri` | 14.0.0 | ISC | desenvolvimento |
| raiz | `string_decoder` | 1.3.0 | MIT | desenvolvimento |
| raiz | `strip-ansi` | 6.0.1 | MIT | desenvolvimento |
| raiz | `supports-color` | 7.2.0 | MIT | desenvolvimento |
| raiz | `tar` | 7.5.22 | BlueOak-1.0.0 | desenvolvimento |
| raiz | `tinyglobby` | 0.2.17 | MIT | desenvolvimento |
| raiz | `treeverse` | 3.0.0 | ISC | desenvolvimento |
| raiz | `tuf-js` | 6.0.2 | MIT | desenvolvimento |
| raiz | `undici` | 8.12.4 | MIT | desenvolvimento |
| raiz | `util-deprecate` | 1.0.2 | MIT | desenvolvimento |
| raiz | `validate-npm-package-name` | 8.0.0 | ISC | desenvolvimento |
| raiz | `walk-up-path` | 4.0.0 | ISC | desenvolvimento |
| raiz | `wcwidth` | 1.0.1 | MIT | desenvolvimento |
| raiz | `which` | 7.0.0 | ISC | desenvolvimento |
| raiz | `write-file-atomic` | 8.0.0 | ISC | desenvolvimento |
| raiz | `write-file-atomic/node_modules/signal-exit` | 4.1.0 | ISC | desenvolvimento |
| raiz | `yallist` | 5.0.0 | BlueOak-1.0.0 | desenvolvimento |
| raiz | `zod` | 4.6.7 | MIT | desenvolvimento |

## Backend: dependências declaradas no Gradle

As versões abaixo são as declaradas diretamente no `backend/build.gradle.kts`. Os artefatos sem versão explícita são geridos pelo Spring Boot / Spring Dependency Management. Não são uma lista resolvida de dependências transitivas.

### Plugins

| Plugin | Versão declarada |
|---|---:|
| Kotlin JVM | 2.3.21 |
| Kotlin Spring | 2.3.21 |
| Kotlin JPA | 2.3.21 |
| Spring Boot Gradle Plugin | 4.1.1 |
| Spring Dependency Management | 1.1.7 |
| ktlint Gradle Plugin (`org.jlleitschuh.gradle.ktlint`) | 14.2.0 |

### Aplicação

| Coordenada Gradle | Configuração |
|---|---|
| `org.springframework.boot:spring-boot-starter-actuator` | implementation |
| `org.springframework.boot:spring-boot-starter-data-jpa` | implementation |
| `org.springframework.boot:spring-boot-starter-flyway` | implementation |
| `org.springframework.boot:spring-boot-starter-mail` | implementation |
| `org.springframework.boot:spring-boot-starter-security` | implementation |
| `org.springframework.boot:spring-boot-starter-session-jdbc` | implementation |
| `org.springframework.boot:spring-boot-starter-validation` | implementation |
| `org.springframework.boot:spring-boot-starter-webmvc` | implementation |
| `org.flywaydb:flyway-database-postgresql` | implementation |
| `org.jetbrains.kotlin:kotlin-reflect` | implementation |
| `tools.jackson.module:jackson-module-kotlin` | implementation |
| `org.postgresql:postgresql` | runtimeOnly |

### Testes

| Coordenada Gradle | Configuração |
|---|---|
| `org.springframework.boot:spring-boot-starter-actuator-test` | testImplementation |
| `org.springframework.boot:spring-boot-starter-data-jpa-test` | testImplementation |
| `org.springframework.boot:spring-boot-starter-flyway-test` | testImplementation |
| `org.springframework.boot:spring-boot-starter-mail-test` | testImplementation |
| `org.springframework.boot:spring-boot-starter-security-test` | testImplementation |
| `org.springframework.boot:spring-boot-starter-session-jdbc-test` | testImplementation |
| `org.springframework.boot:spring-boot-starter-validation-test` | testImplementation |
| `org.springframework.boot:spring-boot-starter-webmvc-test` | testImplementation |
| `org.springframework.boot:spring-boot-testcontainers` | testImplementation |
| `org.jetbrains.kotlin:kotlin-test-junit5` | testImplementation |
| `org.testcontainers:testcontainers-junit-jupiter` | testImplementation |
| `org.testcontainers:testcontainers-postgresql` | testImplementation |
| `org.junit.platform:junit-platform-launcher` | testRuntimeOnly |

### Ambiente de build e execução

| Ferramenta | Versão/configuração encontrada |
|---|---|
| Gradle Wrapper | 9.7.1 (`backend/gradle/wrapper/gradle-wrapper.properties`) |
| Java | 21 (toolchain declarada no build) |
| PostgreSQL | 17 (versão indicada nos arquivos de deploy e configuração do projeto) |
| Node.js/npm | intervalo Node declarado no `frontend/package.json`; versões de pacotes npm estão listadas acima conforme o lockfile |

## Limitações e atualização

- O inventário npm é reproduzível a partir de `package-lock.json` e `frontend/package-lock.json`; o mesmo nome de pacote pode aparecer mais de uma vez quando versões ou posições na árvore diferem.
- O backend não possui lockfile Gradle. Assim, versões transitivas e metadados de licença do grafo Gradle não estão incluídos; o Gradle resolve essas versões pelas regras de gerenciamento e repositórios na hora do build.
- Para tornar o inventário Gradle integralmente reproduzível, habilite dependency locking para as configurações de produção e teste e atualize este documento após cada mudança de dependências. Uma revisão de licença deve avaliar os textos e obrigações dos artefatos efetivamente resolvidos, não somente o nome do framework ou a licença declarada no lock npm.
