// Documentos de falas a partir do roteiro do vídeo (../roteiro-video.md). PRAZO="…" põe o prazo
// de envio no topo do documento para gravar.
//
//   node falas.mjs saida/marcadores-<data>.txt [destino.md]
//       falas de cada parte com os minutos de uma gravação (o gravar.mjs gera sozinho)
//   node falas.mjs para-gravar [destino.md] [link da pasta de envio]
//       o documento para o grupo gravar: como gravar, como mandar e o texto de cada parte
//
// Cada integrante grava um vídeo só, com todas as falas dele na ordem e uma pausa entre elas;
// o montar.mjs corta esse vídeo e põe cada fala na sua cena.

import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const AQUI = path.dirname(fileURLToPath(import.meta.url));
export const PITCH = path.resolve(AQUI, "..");
export const ROTEIRO = path.join(PITCH, "roteiro-video.md");
export const NOMES = {
  Mateus: "Mateus Vitor",
  Carlos: "Carlos Eduardo",
  Gabriel: "Gabriel Cantanhede",
  Thales: "Thales Negrão",
  Maike: "Maike Rosa",
};
const PALAVRAS_POR_SEGUNDO = 2.3;
const nome = (quem) => NOMES[quem] ?? quem;
const slug = (texto) => texto.normalize("NFD").replace(/[̀-ͯ]/g, "").toLowerCase().replace(/\s+/g, "-");

/** Cenas do roteiro, na ordem: id, título, quem narra, o que aparece e a fala. */
export function lerCenas(roteiro = ROTEIRO) {
  const corpo = fs.readFileSync(roteiro, "utf8").split("\n## 3. Roteiro")[1]?.split("\n## 4. ")[0];
  if (!corpo) throw new Error(`não achei a seção "3. Roteiro" em ${roteiro}`);
  const cenas = [];
  for (const bloco of corpo.split("\n### ").slice(1)) {
    const linhas = bloco.split("\n");
    const m = linhas[0].match(/^(\d+[a-z]?)\.\s+(.*?)\s+·\s+\*(.+?)\*/);
    if (!m) continue;
    const tela = (linhas.find((l) => l.startsWith("**Na tela:**")) ?? "").replace("**Na tela:**", "").trim();
    const fala = (linhas.filter((l) => l.startsWith(">")).join(" ").match(/"([^"]+)"/g) ?? [])
      .map((f) => f.slice(1, -1))
      .join(" ");
    cenas.push({ id: m[1], titulo: m[2], quem: m[3], tela, fala, palavras: fala.split(/\s+/).filter(Boolean).length });
  }
  return cenas;
}

/** Partes: os trechos seguidos de cenas com o mesmo narrador, numeradas a partir de 1. */
export function lerPartes(cenas = lerCenas()) {
  const partes = [];
  for (const c of cenas) {
    const ultima = partes.at(-1);
    if (ultima && ultima.quem === c.quem) ultima.cenas.push(c);
    else partes.push({ n: partes.length + 1, quem: c.quem, nome: nome(c.quem), slug: slug(nome(c.quem)), cenas: [c] });
  }
  return partes;
}

const mmss = (s) => `${Math.floor(s / 60)}:${String(Math.round(s % 60)).padStart(2, "0")}`;
const segundosDeFala = (cenas) => cenas.reduce((s, c) => s + c.palavras / PALAVRAS_POR_SEGUNDO, 0);

function lerMarcadores(arquivo) {
  const tempos = {};
  let fim = null;
  for (const linha of fs.readFileSync(arquivo, "utf8").split("\n")) {
    const m = linha.match(/^(\d+):(\d+)\s+(\S+)/);
    if (!m) continue;
    const s = Number(m[1]) * 60 + Number(m[2]);
    if (m[3] === "fim") fim = s;
    else tempos[m[3]] = s;
  }
  return { tempos, fim };
}

/** Falas de cada parte com os minutos de uma gravação das telas. */
export function gerarFalas(arquivoMarcadores, destino) {
  const cenas = lerCenas();
  const partes = lerPartes(cenas);
  const { tempos, fim } = lerMarcadores(arquivoMarcadores);
  const faltando = cenas.filter((c) => tempos[c.id] === undefined).map((c) => c.id);
  if (faltando.length) throw new Error(`cenas sem tempo nos marcadores: ${faltando.join(", ")}`);
  cenas.forEach((c, i) => {
    c.inicio = tempos[c.id];
    c.fim = i + 1 < cenas.length ? tempos[cenas[i + 1].id] : fim ?? c.inicio + 10;
  });
  const video = path.basename(arquivoMarcadores).replace(/^marcadores-/, "pitch-telas-").replace(/\.txt$/, ".mp4");
  const o = [];
  o.push("# Falas por parte, sincronizadas com o vídeo das telas");
  o.push("");
  o.push(`Gerado a partir de \`roteiro-video.md\` e dos tempos da gravação \`${video}\` (${mmss(fim ?? cenas.at(-1).fim)} de vídeo). Para outra gravação: \`node video/falas.mjs video/saida/marcadores-<data>.txt\`. Para gravar as falas, use [\`falas-para-gravar.md\`](falas-para-gravar.md).`);
  o.push("");
  o.push("| Parte | Quem narra | Cenas | Do minuto | Até | Fala |");
  o.push("| --- | --- | --- | --- | --- | --- |");
  for (const p of partes) {
    o.push(`| ${p.n} | ${p.nome} | ${p.cenas[0].id} a ${p.cenas.at(-1).id} | ${mmss(p.cenas[0].inicio)} | ${mmss(p.cenas.at(-1).fim)} | ~${mmss(segundosDeFala(p.cenas))} |`);
  }
  for (const p of partes) {
    o.push("");
    o.push(`## Parte ${p.n} · ${p.nome}`);
    for (const c of p.cenas) {
      o.push("");
      o.push(`### ${mmss(c.inicio)} a ${mmss(c.fim)} · cena ${c.id} · ${c.titulo}`);
      o.push("");
      o.push(`- **Na tela:** ${c.tela}`);
      o.push(`- **Tamanho:** ${c.palavras} palavras, cerca de ${Math.round(c.palavras / PALAVRAS_POR_SEGUNDO)} s de fala em ${c.fim - c.inicio} s de cena.`);
      o.push("");
      o.push(`> ${c.fala}`);
    }
  }
  o.push("");
  fs.writeFileSync(destino, o.join("\n"));
  return destino;
}

/** O documento para o grupo: como gravar, como mandar e as falas de cada integrante, na ordem. */
export function gerarParaGravar(destino, pasta, prazo) {
  const cenas = lerCenas();
  const total = cenas.reduce((s, c) => s + c.palavras / PALAVRAS_POR_SEGUNDO, 0);
  const pessoas = [...new Set(cenas.map((c) => c.quem))];
  const o = [];
  o.push("# De volta à minha terra · falas para gravar o vídeo do pitch");
  o.push("");
  if (prazo) {
    o.push(`> **Prazo: ${prazo}.** Mande no grupo, como documento, com o nome do arquivo da tabela.`);
    o.push("");
  }
  o.push(`O vídeo tem cerca de ${Math.round(total / 60) + 1} minutos. Os slides e a demonstração do app já estão gravados, com uma faixa de legenda embaixo. Falta **o rosto e a voz de cada um**. **Cada integrante grava um vídeo só, de uma vez, lendo todas as falas dele na ordem.** A montagem corta o seu vídeo e põe cada fala na cena certa: o seu rosto aparece num círculo no canto, com o seu nome, e a sua voz vira a narração. É assim que cada um fica identificável (seção 20.1 do enunciado).`);
  o.push("");
  o.push("## Quem grava o quê");
  o.push("");
  o.push("| Integrante | Arquivo | Falas | Tempo de fala |");
  o.push("| --- | --- | --- | --- |");
  for (const quem of pessoas) {
    const minhas = cenas.filter((c) => c.quem === quem);
    o.push(`| ${nome(quem)} | \`${slug(nome(quem))}.mp4\` | ${minhas.length} | ~${mmss(segundosDeFala(minhas))} |`);
  }
  o.push("");
  o.push("## Como gravar");
  o.push("");
  o.push("1. **Celular em pé, câmera da frente**, na altura dos olhos (apoiado em livros ou num suporte).");
  o.push("2. **Rosto no centro**, com um pouco de espaço acima da cabeça: o vídeo recorta um círculo do meio da imagem.");
  o.push("3. **Lugar silencioso e luz de frente** (de frente para a janela, nunca de costas para ela).");
  o.push("4. **Um vídeo só, do começo ao fim:** aperte gravar, espere 2 segundos e leia as suas falas na ordem. **Entre uma fala e a próxima, faça uma pausa de 2 segundos em silêncio**: é por essa pausa que a montagem sabe onde cortar. No fim, espere 2 segundos e pare.");
  o.push("5. **Ritmo calmo e constante**, sem pausas longas no meio de uma fala. O tempo indicado é uma referência.");
  o.push("6. **Fale com as suas palavras** se ficar mais natural, sem mudar os números: **nenhum número que não esteja nas entregas**.");
  o.push("7. **Errou?** Tropeço pequeno: siga em frente, sem parar. Errou feio: grave o vídeo inteiro de novo, são só uns 2 minutos. Não repita uma fala no meio do vídeo, porque a montagem corta pelas pausas e a fala repetida sai duas vezes.");
  o.push("8. **Sem câmera?** Pode mandar só o áudio, gravado do mesmo jeito; no vídeo, o círculo fica com as suas iniciais. Com câmera é melhor, porque mostra quem fala.");
  o.push("");
  o.push("## Como mandar");
  o.push("");
  o.push("- **Nome do arquivo:** o seu nome, como na tabela acima.");
  if (pasta) o.push(`- **Envie para a pasta do Drive:** ${pasta} (se não tiver acesso, peça ao Mateus).`);
  o.push("- No WhatsApp, **envie como documento**, não como vídeo: como vídeo, o WhatsApp diminui a qualidade.");
  for (const quem of pessoas) {
    const minhas = cenas.filter((c) => c.quem === quem);
    o.push("");
    o.push(`## ${nome(quem)} · \`${slug(nome(quem))}.mp4\` · cerca de ${mmss(segundosDeFala(minhas))} de fala`);
    o.push("");
    o.push(`Leia as ${minhas.length} falas abaixo em sequência, no mesmo vídeo, com **2 segundos de silêncio** entre uma e outra.`);
    minhas.forEach((c, k) => {
      o.push("");
      o.push(`### ${k + 1}. ${c.titulo} (cena ${c.id}, ~${Math.round(c.palavras / PALAVRAS_POR_SEGUNDO)} s)`);
      o.push("");
      o.push(`*No vídeo, enquanto você fala:* ${c.tela.replace(/`/g, "")}`);
      o.push("");
      o.push(`> ${c.fala}`);
      if (k + 1 < minhas.length) {
        o.push("");
        o.push("*(pausa de 2 segundos)*");
      }
    });
  }
  o.push("");
  fs.writeFileSync(destino, o.join("\n"));
  return destino;
}

if (process.argv[1] === fileURLToPath(import.meta.url)) {
  const [primeiro, segundo, terceiro] = process.argv.slice(2);
  if (primeiro === "para-gravar") {
    const destino = segundo ?? path.join(PITCH, "falas-para-gravar.md");
    console.log(`para gravar: ${gerarParaGravar(destino, terceiro, process.env.PRAZO)}`);
  } else if (primeiro) {
    const destino = segundo ?? primeiro.replace(/marcadores-([^/]+)\.txt$/, "falas-$1.md");
    console.log(`falas: ${gerarFalas(primeiro, destino)}`);
  } else {
    console.error("uso: node falas.mjs saida/marcadores-<data>.txt [destino.md]\n     node falas.mjs para-gravar [destino.md] [link da pasta]");
    process.exit(2);
  }
}
