// Monta o vídeo final: a gravação das telas (gravar.mjs) com o rosto e a voz de cada
// integrante, gravados no celular.
//
//   node montar.mjs                                   # usa a gravação mais recente e clipes/
//   node montar.mjs --video saida/pitch-telas-<data>.mp4 --clipes ~/Downloads/clipes
//   node montar.mjs --rapido 0.9 --folga 0.8                # vídeo mais longo, se ficar com menos de 10 min
//
// Clipes: um vídeo por integrante, gravado de uma vez, com todas as falas dele na ordem do
// roteiro e uma pausa de uns 2 segundos entre uma cena e outra. O nome do arquivo começa pelo
// nome da pessoa: carlos-eduardo.mp4, thales.mov, maike rosa.m4a… Serve vídeo do celular (em pé
// ou deitado: o rosto vai para o círculo da faixa de legenda) ou só áudio (m4a, mp3, ogg, opus,
// wav; o círculo fica com as iniciais).
//
// O montador acha onde cada cena começa dentro do clipe: divide a fala pelo número de palavras de
// cada cena e ajusta cada corte para a pausa mais próxima. Se um corte cair errado, crie um arquivo
// com o mesmo nome e extensão .cenas (carlos-eduardo.cenas), uma linha por cena, "<id> <segundo
// em que a fala da cena começa>"; as cenas que estiverem nele usam esse tempo:
//   10a 61.5
//   10b 79.0
//
// Em cada cena, a velocidade das telas é ajustada para durar o mesmo que a fala (de 0,6× a 1,6×;
// além disso, a tela congela ou a fala termina antes), então a tela acompanha quem fala. Cena sem
// clipe fica sem som e com as iniciais no círculo. O volume é igualado em cada cena (vozes de
// celulares diferentes ficam no mesmo nível) e de novo no fim; saem o vídeo final e os
// marcadores com os tempos novos.

import { execFileSync, spawnSync } from "node:child_process";
import fs from "node:fs";
import os from "node:os";
import path from "node:path";
import { fileURLToPath } from "node:url";
import { lerCenas, NOMES } from "./falas.mjs";
import { CAMERA } from "./gravar.mjs";

const AQUI = path.dirname(fileURLToPath(import.meta.url));
const SAIDA = path.join(AQUI, "saida");
const EXTENSOES = [".mp4", ".mov", ".m4v", ".3gp", ".webm", ".mkv", ".m4a", ".mp3", ".ogg", ".opus", ".wav", ".aac"];
const JANELA = 6; // segundos ao redor do corte estimado em que se procura uma pausa

function argumento(nome, padrao) {
  const i = process.argv.indexOf(`--${nome}`);
  return i >= 0 ? process.argv[i + 1] : padrao;
}

// As falas somam menos que as telas, e o vídeo precisa de 10 a 15 min (enunciado, seção 20):
// --rapido 0.9 --folga 0.8 encurtam menos as telas e alongam a pausa entre as falas.
const FOLGA = Number(argumento("folga", 0.4)); // segundos depois do fim da fala antes de passar ao próximo trecho
const LENTO = 1.6; // limite do ajuste de velocidade das telas quando a fala é mais longa
const RAPIDO = Number(argumento("rapido", 0.6)); // limite quando a fala é mais curta

function maisRecente(padrao) {
  const arquivos = fs.existsSync(SAIDA) ? fs.readdirSync(SAIDA).filter((a) => padrao.test(a)) : [];
  arquivos.sort((a, b) => fs.statSync(path.join(SAIDA, b)).mtimeMs - fs.statSync(path.join(SAIDA, a)).mtimeMs);
  return arquivos[0] ? path.join(SAIDA, arquivos[0]) : null;
}

const ffmpeg = (args) => execFileSync("ffmpeg", ["-y", "-loglevel", "error", ...args], { stdio: ["ignore", "ignore", "inherit"] });
const sonda = (args, arquivo) => execFileSync("ffprobe", ["-v", "error", ...args, "-of", "csv=p=0", arquivo]).toString().trim();
const duracao = (arquivo) => Number(sonda(["-show_entries", "format=duration"], arquivo));
const temAudio = (arquivo) => sonda(["-select_streams", "a", "-show_entries", "stream=index"], arquivo).length > 0;
const temVideo = (arquivo) => sonda(["-select_streams", "v", "-show_entries", "stream=index"], arquivo).length > 0;
const mmss = (s) => `${String(Math.floor(s / 60)).padStart(2, "0")}:${String(Math.floor(s % 60)).padStart(2, "0")}`;

function lerMarcadores(arquivo) {
  const cenas = [];
  let fim = null;
  for (const linha of fs.readFileSync(arquivo, "utf8").split("\n")) {
    const m = linha.match(/^(\d+):(\d+)\s+(\S+)\s*(.*)$/);
    if (!m) continue;
    const t = Number(m[1]) * 60 + Number(m[2]);
    if (m[3] === "fim") fim = t;
    else cenas.push({ id: m[3], resto: m[4], inicio: t });
  }
  cenas.forEach((c, i) => (c.fim = i + 1 < cenas.length ? cenas[i + 1].inicio : fim));
  return cenas;
}

const semAcento = (s) => s.normalize("NFD").replace(/[̀-ͯ]/g, "").toLowerCase();

/** O clipe de cada integrante: o arquivo cujo nome começa pelo nome dele (inteiro ou só o primeiro). */
function acharClipes(pastaClipes, pessoas) {
  const arquivos = fs.existsSync(pastaClipes)
    ? fs.readdirSync(pastaClipes).filter((a) => EXTENSOES.includes(path.extname(a).toLowerCase()))
    : [];
  const clipes = {};
  for (const quem of pessoas) {
    const nomes = [NOMES[quem] ?? quem, quem].map((n) => semAcento(n).replace(/\s+/g, "[-_ ]?"));
    const achado = arquivos.find((a) => nomes.some((n) => new RegExp(`^${n}([-_ .]|$)`).test(semAcento(a))));
    if (achado) clipes[quem] = path.join(pastaClipes, achado);
  }
  return clipes;
}

/** Pausas do clipe (início e fim de cada silêncio), pelo silencedetect do ffmpeg. */
function pausas(clipe) {
  const r = spawnSync("ffmpeg", ["-hide_banner", "-i", clipe, "-vn", "-af", "silencedetect=noise=-35dB:d=0.5", "-f", "null", "-"], { encoding: "utf8" });
  const lista = [];
  let inicio = null;
  for (const linha of r.stderr.split("\n")) {
    const a = linha.match(/silence_start: ([\d.]+)/);
    const b = linha.match(/silence_end: ([\d.]+)/);
    if (a) inicio = Number(a[1]);
    if (b && inicio != null) {
      lista.push({ de: inicio, ate: Number(b[1]) });
      inicio = null;
    }
  }
  if (inicio != null) lista.push({ de: inicio, ate: Infinity });
  return lista;
}

function lerTemposDoClipe(clipe) {
  const arquivo = clipe.replace(/\.[^.]+$/, ".cenas");
  if (!fs.existsSync(arquivo)) return {};
  const tempos = {};
  for (const linha of fs.readFileSync(arquivo, "utf8").split("\n")) {
    const m = linha.trim().match(/^(\S+)\s+([\d.]+)/);
    if (m) tempos[m[1]] = Number(m[2]);
  }
  return tempos;
}

/** Onde a fala de cada cena começa e termina dentro do clipe de quem narra. */
function cortarClipe(clipe, cenasDaPessoa) {
  const total = duracao(clipe);
  const silencios = pausas(clipe);
  // a fala começa no fim do silêncio do começo e termina no começo do silêncio do fim
  const primeira = silencios.find((s) => s.de < 0.3);
  const ultima = silencios.find((s) => s.ate === Infinity || s.ate > total - 0.3);
  const comeco = primeira ? primeira.ate : 0;
  const fim = ultima && ultima !== primeira ? ultima.de : total;
  const palavras = cenasDaPessoa.reduce((s, c) => s + c.palavras, 0);
  const fixos = lerTemposDoClipe(clipe);
  const inicios = [Math.max(0, comeco - 0.15)];
  let acumulado = 0;
  for (let k = 1; k < cenasDaPessoa.length; k++) {
    acumulado += cenasDaPessoa[k - 1].palavras;
    const id = cenasDaPessoa[k].id;
    if (fixos[id] != null) {
      inicios.push(fixos[id]);
      continue;
    }
    const estimado = comeco + ((fim - comeco) * acumulado) / palavras;
    const anterior = inicios.at(-1) + 1;
    // nota de cada pausa: perto do corte estimado e longa (a pausa entre cenas é maior que a de uma vírgula)
    const nota = (s) => Math.abs((s.de + s.ate) / 2 - estimado) - 2 * (s.ate - s.de);
    const perto = silencios
      .filter((s) => s.ate !== Infinity && s.ate > anterior && Math.abs((s.de + s.ate) / 2 - estimado) <= JANELA)
      .sort((x, y) => nota(x) - nota(y));
    inicios.push(perto.length ? Math.max(perto[0].ate - 0.15, anterior) : estimado);
  }
  if (fixos[cenasDaPessoa[0].id] != null) inicios[0] = fixos[cenasDaPessoa[0].id];
  const cortes = {};
  cenasDaPessoa.forEach((c, k) => {
    const ate = k + 1 < cenasDaPessoa.length ? inicios[k + 1] : Math.min(total, fim + 0.3);
    cortes[c.id] = { de: inicios[k], ate };
  });
  return cortes;
}

/** Trechos: uma cena por trecho, com o pedaço da fala de quem narra (ou sem clipe). */
function montarTrechos(cenas, pastaClipes) {
  const roteiro = lerCenas();
  const pessoas = [...new Set(roteiro.map((c) => c.quem))];
  const clipes = acharClipes(pastaClipes, pessoas);
  const cortes = {};
  for (const quem of pessoas) {
    if (!clipes[quem]) {
      console.log(`  sem clipe de ${NOMES[quem] ?? quem}: as cenas dele ficam sem voz`);
      continue;
    }
    const minhas = roteiro.filter((c) => c.quem === quem);
    const pedacos = cortarClipe(clipes[quem], minhas);
    console.log(`  ${path.basename(clipes[quem])}: ${minhas.map((c) => `${c.id}@${pedacos[c.id].de.toFixed(1)}`).join(" ")}`);
    for (const c of minhas) cortes[c.id] = { clipe: clipes[quem], ...pedacos[c.id] };
  }
  const quemNarra = Object.fromEntries(roteiro.map((c) => [c.id, c.quem]));
  return cenas.map((c) => {
    const corte = cortes[c.id];
    if (!corte && quemNarra[c.id] === undefined) console.warn(`  cena ${c.id} não está no roteiro`);
    return corte ? { cenas: [c], clipe: corte.clipe, de: corte.de, ate: corte.ate, ultimo: true } : { cenas: [c], clipe: null };
  });
}

function main() {
  const video = argumento("video", maisRecente(/^pitch-telas-.*\d\.mp4$/));
  if (!video) throw new Error("não achei a gravação das telas; rode antes o gravar.mjs ou use --video");
  const marcadores = argumento("marcadores", video.replace(/pitch-telas-/, "marcadores-").replace(/\.mp4$/, ".txt"));
  const pastaClipes = argumento("clipes", path.join(AQUI, "clipes"));
  const cenas = lerMarcadores(marcadores);
  const total = duracao(video);
  if (cenas.at(-1).fim == null || cenas.at(-1).fim > total) cenas.at(-1).fim = total;
  const trechos = montarTrechos(cenas, pastaClipes);

  const tmp = fs.mkdtempSync(path.join(os.tmpdir(), "pitch-montagem-"));
  const D = CAMERA.diametro;
  const segmentos = [];
  const novos = [];
  let relogio = 0;
  console.log(`montando ${path.basename(video)} com os clipes de ${pastaClipes}`);

  for (const [i, t] of trechos.entries()) {
    const inicio = t.cenas[0].inicio;
    const tela = Math.max(0.5, t.cenas.at(-1).fim - inicio);
    const fala = t.clipe ? t.ate - t.de : 0;
    const folga = t.clipe && t.ultimo ? FOLGA : 0;
    // fator de velocidade das telas: >1 deixa a tela mais lenta (fala mais longa que a cena)
    const desejado = t.clipe ? (fala + folga) / tela : 1;
    const fator = Math.min(LENTO, Math.max(RAPIDO, desejado));
    const telaAjustada = tela * fator;
    const L = t.clipe ? Math.max(telaAjustada, fala + folga) : tela;
    const congelar = Math.max(0, L - telaAjustada);
    const seg = path.join(tmp, `seg-${String(i).padStart(2, "0")}.mp4`);
    const fundo =
      `[0:v]trim=duration=${tela.toFixed(3)},setpts=(PTS-STARTPTS)*${fator.toFixed(4)},fps=30,` +
      `tpad=stop_mode=clone:stop_duration=${congelar.toFixed(3)},format=yuv420p`;
    const codecs = ["-c:v", "libx264", "-preset", "veryfast", "-crf", "19", "-pix_fmt", "yuv420p", "-r", "30",
      "-c:a", "aac", "-b:a", "160k", "-ar", "48000", "-ac", "2"];
    if (t.clipe) {
      // em pé: quadrado do centro; deitado: aproxima (65% da altura, um pouco acima do meio),
      // porque a câmera deitada pega o rosto pequeno
      const lado = "if(gt(iw,ih),ih*0.65,min(iw,ih))";
      const cam = `[1:v]crop='${lado}':'${lado}':'(iw-ow)/2':'if(gt(iw,ih),ih*0.55-oh/2,(ih-oh)/2)',scale=${D}:${D},fps=30,format=yuva420p,` +
        `geq=lum='p(X,Y)':cb='p(X,Y)':cr='p(X,Y)':a='if(lte(hypot(X-W/2,Y-H/2),W/2-1),255,0)'[cam]`;
      const audio = temAudio(t.clipe)
        ? `[1:a]loudnorm=I=-16:TP=-1.5:LRA=11,aresample=48000,aformat=channel_layouts=stereo,apad,atrim=0:${L.toFixed(3)}[a]`
        : `anullsrc=r=48000:cl=stereo,atrim=0:${L.toFixed(3)}[a]`;
      const rosto = temVideo(t.clipe)
        ? [`${fundo}[fundo]`, cam, `[fundo][cam]overlay=${CAMERA.x}:${CAMERA.y}:eof_action=pass[v]`]
        : [`${fundo}[v]`];
      ffmpeg(["-ss", String(inicio), "-t", tela.toFixed(3), "-i", video,
        "-ss", t.de.toFixed(3), "-t", fala.toFixed(3), "-i", t.clipe, "-filter_complex",
        [...rosto, audio].join(";"),
        "-map", "[v]", "-map", "[a]", "-t", L.toFixed(3), ...codecs, seg]);
    } else {
      ffmpeg(["-ss", String(inicio), "-t", tela.toFixed(3), "-i", video,
        "-f", "lavfi", "-t", L.toFixed(3), "-i", "anullsrc=r=48000:cl=stereo",
        "-filter_complex", `${fundo}[v]`, "-map", "[v]", "-map", "1:a", "-t", L.toFixed(3), ...codecs, seg]);
    }
    segmentos.push(seg);
    for (const c of t.cenas) {
      novos.push(`${mmss(relogio + (c.inicio - inicio) * fator)}  ${c.id.padEnd(3)} ${c.resto}${t.clipe ? "" : "  [sem clipe]"}`);
    }
    const ids = `${t.cenas[0].id}${t.cenas.length > 1 ? ` a ${t.cenas.at(-1).id}` : ""}`;
    const aviso = desejado > LENTO ? `, fala longa: +${congelar.toFixed(1)} s de tela congelada`
      : desejado < RAPIDO ? ", fala curta: o fim do trecho fica sem voz" : "";
    console.log(`  cenas ${ids.padEnd(9)} ${t.clipe ? `${path.basename(t.clipe)} ${t.de.toFixed(0)}s: ${fala.toFixed(1)} s de fala, telas a ${fator.toFixed(2)}× (${tela.toFixed(0)} s → ${L.toFixed(0)} s)${aviso}` : "sem clipe"}`);
    relogio += L;
  }

  const lista = path.join(tmp, "lista.txt");
  fs.writeFileSync(lista, segmentos.map((s) => `file '${s}'`).join("\n"));
  const juntos = path.join(tmp, "juntos.mp4");
  ffmpeg(["-f", "concat", "-safe", "0", "-i", lista, "-c", "copy", juntos]);
  const carimbo = path.basename(video).replace(/^pitch-telas-/, "").replace(/\.mp4$/, "");
  const final = path.join(SAIDA, `pitch-video-final-${carimbo}.mp4`);
  ffmpeg(["-i", juntos, "-c:v", "copy", "-af", "loudnorm=I=-16:TP=-1.5:LRA=11", "-ar", "48000",
    "-c:a", "aac", "-b:a", "160k", "-movflags", "+faststart", final]);
  novos.push(`${mmss(relogio)}  fim`);
  fs.writeFileSync(path.join(SAIDA, `marcadores-final-${carimbo}.txt`), novos.join("\n") + "\n");
  fs.rmSync(tmp, { recursive: true, force: true });
  console.log(`\nvídeo final: ${final} (${mmss(relogio)})`);
}

try {
  main();
} catch (erro) {
  console.error(`\nfalhou: ${erro.message}`);
  process.exit(1);
}
