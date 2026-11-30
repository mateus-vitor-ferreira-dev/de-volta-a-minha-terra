// Grava as telas do vídeo do pitch: os 19 slides e a demonstração do app em produção, com a
// passageira Helena e a motorista Ana em dois celulares lado a lado, e uma faixa de legenda por
// cena para os integrantes narrarem por cima. Roteiro e falas: ../roteiro-video.md.
//
//   npm install && npm run instalar     # uma vez
//   npm run gravar                      # cada gravação, depois do deploy/demonstracao/semear.sh
//
// O tempo de cada cena vem do roteiro: o tamanho da fala dela a ~2,3 palavras por segundo, mais
// uma folga. A senha das contas de demonstração vem de deploy/demonstracao/.senha-da-demonstracao
// (ou de DEMO_SENHA) e nunca aparece na tela: o campo de senha é mascarado.
//
// Os dois celulares são sessões separadas do navegador (cada uma com o próprio login); as telas
// delas são transmitidas para o palco, que é a única página gravada. Saída em video/saida/: o
// vídeo, os marcadores (início de cada cena) e as falas de cada integrante com esses tempos.
//
// Opções (variáveis de ambiente):
//   APP=https://…    endereço do app (padrão: produção no sslip.io, que abre na rede da UFLA)
//   RITMO=1.8        cenas mais longas (padrão 1.5, a base das durações do roteiro)
//   LEGENDA=nao      grava sem a faixa de legenda
//   MOSTRAR=sim      abre o navegador na tela durante a gravação (para ensaiar)

import { chromium } from "playwright";
import { execFileSync } from "node:child_process";
import fs from "node:fs";
import http from "node:http";
import path from "node:path";
import { fileURLToPath } from "node:url";
import { gerarFalas, NOMES, PITCH, ROTEIRO } from "./falas.mjs";

const AQUI = path.dirname(fileURLToPath(import.meta.url));
const RAIZ = path.resolve(PITCH, "../../..");
const SAIDA = path.join(AQUI, "saida");
const SLIDES = path.join(PITCH, "slides.html");
const ARQUIVO_SENHA = path.join(RAIZ, "deploy/demonstracao/.senha-da-demonstracao");
const APP = (process.env.APP ?? "https://elgditmwh6ckrzqhgxqu5xne.49.12.249.23.sslip.io").replace(/\/$/, "");
const RITMO = Number(process.env.RITMO ?? 1.5);
const ESCALA = RITMO / 1.5;
const COM_LEGENDA = process.env.LEGENDA !== "nao";
const PORTA_PALCO = 5198;
const PALAVRAS_POR_SEGUNDO = 2.3;
// Espaço reservado para a câmera de quem narra (o montar.mjs põe o rosto exatamente aqui).
export const CAMERA = { x: 44, y: 876, diametro: 176 };
const CELULAR = { width: 390, height: 760 };
const CONTAS = { helena: "helena@demo.devolta.invalid", ana: "ana@demo.devolta.invalid" };

// ---------- roteiro: título, quem narra e duração de cada cena ----------

function lerRoteiro() {
  const corpo = fs.readFileSync(ROTEIRO, "utf8").split("\n## 3. Roteiro")[1]?.split("\n## 4. ")[0];
  if (!corpo) throw new Error(`não achei a seção "3. Roteiro" em ${ROTEIRO}`);
  const cenas = {};
  for (const bloco of corpo.split("\n### ").slice(1)) {
    const m = bloco.split("\n")[0].match(/^(\d+[a-z]?)\.\s+(.*?)\s+·\s+\*(.+?)\*/);
    if (!m) continue;
    const fala = bloco.split("\n").filter((l) => l.startsWith(">")).join(" ").match(/"([^"]+)"/g)?.join(" ") ?? "";
    const palavras = fala.split(/\s+/).filter(Boolean).length;
    cenas[m[1]] = { titulo: m[2], quem: m[3], segundos: palavras / PALAVRAS_POR_SEGUNDO + 1.5 };
  }
  return cenas;
}

// ---------- datas da demonstração (as mesmas do semear.sql) ----------

function datasDaDemo() {
  const hoje = new Date(new Date().toLocaleString("en-US", { timeZone: "America/Sao_Paulo" }));
  const isodow = hoje.getDay() === 0 ? 7 : hoje.getDay();
  const somar = (dias) => {
    const d = new Date(hoje);
    d.setDate(d.getDate() + dias);
    return d.toISOString().slice(0, 10);
  };
  const sexta = (5 - isodow + 7) % 7;
  // quinta antes da sexta da demo; se a sexta é hoje, a quinta da semana que vem não tem viagem
  return { sexta: somar(sexta), quinta: somar(sexta === 0 ? 6 : sexta - 1), sabado: somar(sexta + 1) };
}

// ---------- palco ----------

const PALCO = `<!doctype html><html lang="pt-BR"><head><meta charset="utf-8"><title>De volta à minha terra</title>
<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Overpass:wght@400..800&display=swap">
<style>
  * { box-sizing: border-box; }
  body { margin: 0; width: 1920px; height: 1080px; overflow: hidden; background: #0b4d32;
         font-family: Overpass, system-ui, sans-serif; color: #f3f1ea; }
  .area { position: absolute; left: 0; right: 0; top: 0; height: 856px; display: grid; place-items: center; }
  #slide { width: 1920px; height: 1080px; border: 0; transform: scale(0.76); transform-origin: center;
           border-radius: 18px; box-shadow: 0 18px 50px rgba(0,0,0,.35); background: #efeee8; }
  #celulares { display: flex; gap: 120px; align-items: center; opacity: 0; transition: opacity .5s; }
  #celulares.visivel { opacity: 1; }
  .lado { display: flex; flex-direction: column; align-items: center; gap: 14px; }
  .rotulo { font: 700 24px Overpass, sans-serif; padding: 6px 20px; border-radius: 999px;
            border: 2px solid #f3f1ea55; color: #f3f1eacc; transition: all .3s; }
  .cel { width: ${CELULAR.width + 28}px; height: ${CELULAR.height + 28}px; border-radius: 44px; background: #0d0d0d;
         padding: 14px; border: 3px solid #f3f1ea33; transition: border-color .3s; }
  .cel img { width: ${CELULAR.width}px; height: ${CELULAR.height}px; border-radius: 30px; background: #fff; display: block; }
  .lado.ativo .rotulo { background: #e9a23b; border-color: #e9a23b; color: #0b4d32; }
  .lado.ativo .cel { border-color: #e9a23b; }
  #slide-area.oculta { display: none; }
  footer { position: absolute; left: 32px; right: 32px; bottom: 16px; height: 200px; display: flex;
           gap: 26px; align-items: center; padding: 12px 30px 12px 12px; border-radius: 16px; background: #f3f1ea;
           color: #0b4d32; border: 3px solid #0b4d32; box-shadow: 6px 6px 0 #e9a23b; z-index: 4; }
  footer.oculto { display: none; }
  footer .cam { width: ${CAMERA.diametro}px; height: ${CAMERA.diametro}px; flex: none; border-radius: 50%;
                background: #0b4d32; color: #e9a23b; display: grid; place-items: center;
                font: 800 54px Overpass, system-ui; border: 4px solid #e9a23b; }
  footer .n { font: 800 40px Overpass, system-ui; color: #b4651d; min-width: 72px; text-align: center; }
  footer h2 { margin: 0 0 4px; font-size: 30px; }
  footer p { margin: 0; font-size: 21px; color: #3d5a4b; }
  footer .quem { margin-left: auto; text-align: right; white-space: nowrap; }
  footer .quem b { display: block; font-size: 30px; }
  footer .quem span { font-size: 17px; color: #3d5a4b; text-transform: uppercase; letter-spacing: 1px; }
</style></head><body>
<div class="area" id="slide-area"><iframe id="slide" src="/slides.html"></iframe></div>
<div class="area"><div id="celulares">
  <div class="lado" id="lado-helena"><div class="rotulo">Helena · passageira</div><div class="cel"><img id="tela-helena" alt=""></div></div>
  <div class="lado" id="lado-ana"><div class="rotulo">Ana · motorista</div><div class="cel"><img id="tela-ana" alt=""></div></div>
</div></div>
<footer id="legenda" class="oculto"><div class="cam" id="leg-cam"></div><div class="n" id="leg-n"></div>
  <div><h2 id="leg-t"></h2><p id="leg-s"></p></div><div class="quem"><span id="leg-r"></span><b id="leg-q"></b></div></footer>
<script>
  window.legenda = (n, titulo, texto, quem) => {
    document.getElementById("legenda").classList.toggle("oculto", !n);
    document.getElementById("leg-n").textContent = n || "";
    document.getElementById("leg-t").textContent = titulo || "";
    document.getElementById("leg-s").textContent = texto || "";
    document.getElementById("leg-q").textContent = quem || "";
    document.getElementById("leg-r").textContent = quem ? "narra" : "";
    // iniciais de quem narra no espaço da câmera, até o montar.mjs pôr o rosto
    document.getElementById("leg-cam").textContent = (quem || "").split(" ").map((p) => p[0]).join("").slice(0, 2);
  };
  window.slide = (n) => {
    document.getElementById("slide-area").classList.remove("oculta");
    document.getElementById("celulares").classList.remove("visivel");
    const doc = document.getElementById("slide").contentDocument;
    doc.querySelectorAll("section").forEach((s, i) => { s.style.display = i === n - 1 ? "" : "none"; });
  };
  window.celulares = (ativo) => {
    document.getElementById("slide-area").classList.add("oculta");
    document.getElementById("celulares").classList.add("visivel");
    for (const l of ["helena", "ana"]) document.getElementById("lado-" + l).classList.toggle("ativo", ativo === l);
  };
  window.quadro = (quem, dados) => { document.getElementById("tela-" + quem).src = "data:image/jpeg;base64," + dados; };
</script></body></html>`;

const ESTILO_SLIDES = `<style>html,body{margin:0;padding:0;overflow:hidden;background:#efeee8}
section{width:1920px;height:1080px;box-sizing:border-box;overflow:hidden}section aside{display:none}</style>`;

// ---------- utilidades de cena ----------

const espera = (p, s) => p.waitForTimeout(s * 1000 * RITMO);

async function destacar(alvo) {
  await alvo.scrollIntoViewIfNeeded();
  await alvo.evaluate((el) => {
    el.style.transition = "outline .2s";
    el.style.outline = "4px solid #e9a23b";
    el.style.outlineOffset = "3px";
  });
  await new Promise((r) => setTimeout(r, 650 * RITMO));
  await alvo.evaluate((el) => {
    el.style.outline = "";
    el.style.outlineOffset = "";
  });
}

async function clicar(alvo) {
  await destacar(alvo);
  await alvo.click();
}

async function digitar(alvo, texto) {
  await alvo.scrollIntoViewIfNeeded();
  await alvo.click();
  await alvo.fill("");
  await alvo.pressSequentially(String(texto), { delay: 45 * RITMO });
}

async function escolherCidade(pagina, rotulo, cidade) {
  const campo = pagina.getByRole("combobox", { name: rotulo });
  await digitar(campo, cidade.slice(0, 5));
  const opcao = pagina.getByRole("option", { name: new RegExp(`^${cidade} \\(MG\\)`) }).first();
  await opcao.waitFor({ timeout: 15000 });
  await clicar(opcao);
}

async function rolar(pagina, y) {
  await pagina.evaluate((dy) => window.scrollBy({ top: dy, behavior: "smooth" }), y);
  await new Promise((r) => setTimeout(r, 700));
}

// ---------- gravação ----------

async function main() {
  const senha = process.env.DEMO_SENHA ?? (fs.existsSync(ARQUIVO_SENHA) ? fs.readFileSync(ARQUIVO_SENHA, "utf8").trim() : "");
  if (!senha) throw new Error(`sem senha da demonstração: rode deploy/demonstracao/semear.sh (cria ${ARQUIVO_SENHA})`);
  const roteiro = lerRoteiro();
  const datas = datasDaDemo();
  const r = await fetch(APP).catch((e) => ({ status: 0, statusText: e.message }));
  if (!r.status || r.status >= 500) throw new Error(`o app não respondeu em ${APP} (${r.status} ${r.statusText ?? ""})`);

  const slidesHtml = fs.readFileSync(SLIDES, "utf8").replace("</head>", `${ESTILO_SLIDES}</head>`);
  fs.mkdirSync(SAIDA, { recursive: true });
  const palco = http
    .createServer((q, s) => {
      s.writeHead(200, { "Content-Type": "text/html; charset=utf-8" });
      s.end(q.url === "/slides.html" ? slidesHtml : PALCO);
    })
    .listen(PORTA_PALCO);

  const navegador = await chromium.launch({ headless: process.env.MOSTRAR !== "sim" });

  // os dois celulares: sessões separadas, transmitidas para o palco
  const celular = async () => {
    const ctx = await navegador.newContext({ viewport: CELULAR, deviceScaleFactor: 2, locale: "pt-BR",
      timezoneId: "America/Sao_Paulo" });
    return ctx.newPage();
  };
  const helena = await celular();
  const ana = await celular();

  console.log("preparando: Ana entra no app (fora do vídeo)…");
  await ana.goto(`${APP}/entrar`);
  await ana.getByLabel("E-mail").fill(CONTAS.ana);
  await ana.getByLabel("Senha", { exact: true }).fill(senha);
  await ana.getByRole("button", { name: "Entrar", exact: true }).click();
  await ana.waitForURL((u) => !u.pathname.startsWith("/entrar"), { timeout: 20000 });
  await helena.goto(`${APP}/entrar`);
  await helena.getByLabel("E-mail").waitFor();

  const contexto = await navegador.newContext({
    viewport: { width: 1920, height: 1080 },
    recordVideo: { dir: SAIDA, size: { width: 1920, height: 1080 } },
  });
  const p = await contexto.newPage();
  await p.goto(`http://localhost:${PORTA_PALCO}/`);
  await p.frameLocator("#slide").locator("section").first().waitFor();
  await p.evaluate(() => document.fonts.ready);

  // As telas dos celulares chegam ao palco por capturas contínuas: o navegador sem janela não
  // envia quadros de abas fora de foco, mas a captura força cada uma a desenhar a tela.
  let transmitindo = true;
  const transmitir = async (nome, pagina) => {
    while (transmitindo) {
      try {
        const quadro = await pagina.screenshot({ type: "jpeg", quality: 82 });
        await p.evaluate(([n, d]) => window.quadro(n, d), [nome, quadro.toString("base64")]);
      } catch {
        await new Promise((r) => setTimeout(r, 100));
      }
    }
  };
  const transmissoes = [transmitir("helena", helena), transmitir("ana", ana)];
  await p.waitForTimeout(1500);

  const inicio = Date.now();
  const marcadores = [];
  let atual = null;
  let inicioCena = Date.now();
  const fecharCena = async () => {
    if (!atual) return;
    const falta = (roteiro[atual]?.segundos ?? 6) * ESCALA * 1000 - (Date.now() - inicioCena);
    if (falta > 0) await p.waitForTimeout(falta);
  };
  const cena = async (id, legenda) => {
    await fecharCena();
    const r = roteiro[id];
    if (!r) console.warn(`cena ${id} não está no roteiro: usando 6 s`);
    atual = id;
    inicioCena = Date.now();
    marcadores.push({ t: (Date.now() - inicio) / 1000, id, titulo: r?.titulo ?? id, quem: r?.quem ?? "" });
    console.log(`cena ${id.padEnd(3)} ${r?.titulo ?? ""}`);
    await p.evaluate(([n, t, s, q]) => window.legenda(n, t, s, q),
      COM_LEGENDA ? [id, r?.titulo ?? id, legenda, NOMES[r?.quem] ?? r?.quem] : [null, "", "", ""]);
  };
  const cenaSlide = async (id, n, legenda = "") => {
    await cena(id, legenda);
    await p.evaluate((x) => window.slide(x), n);
  };

  // 1 a 9: abertura, problema, evidências, proposta, mercado e MVP
  await cenaSlide("1", 1, "Carona para casa, na data certa, para estudantes da UFLA");
  await cenaSlide("2", 2, "A sexta-feira no grupo de carona");
  await cenaSlide("3", 3, "32 pessoas ouvidas: o horário é a dificuldade número um");
  await cenaSlide("4", 4, "Passageiro sem carro e motorista que já divide o custo");
  await cenaSlide("5", 5, "6 entrevistas e 28 respostas, sem apresentar a solução");
  await cenaSlide("6", 6, "De carona segura para a carona da sua rota na data certa");
  await cenaSlide("7", 7, "A viagem vira um link para o grupo");
  await cenaSlide("8", 8, "O concorrente principal é o grupo de WhatsApp");
  await cenaSlide("9", 9, "A hipótese do MVP e o fluxo principal");

  // 10: demonstração no app em produção
  await cenaSlide("10a", 10, "Pessoas e viagens de demonstração, criadas para esta gravação");
  await espera(p, 3);
  await p.evaluate(() => window.celulares("helena"));
  await digitar(helena.getByLabel("E-mail"), CONTAS.helena);
  await helena.getByLabel("Senha", { exact: true }).fill(senha);
  await clicar(helena.getByRole("button", { name: "Entrar", exact: true }));
  await helena.waitForURL((u) => !u.pathname.startsWith("/entrar"), { timeout: 20000 });
  await espera(p, 2);
  await rolar(helena, 320);

  await cena("10b", `Lavras → Guapé na sexta, ${datas.sexta.split("-").reverse().slice(0, 2).join("/")}`);
  await clicar(helena.getByRole("link", { name: "Buscar", exact: true }));
  await escolherCidade(helena, "Saindo de", "Lavras");
  await escolherCidade(helena, "Indo para", "Guapé");
  const atalhoSexta = helena.getByRole("group", { name: "Atalhos de data" }).getByRole("button", { name: /^Sexta/ });
  if (await atalhoSexta.count()) await clicar(atalhoSexta.first());
  else await helena.getByLabel("Quando").fill(datas.sexta);
  await clicar(helena.getByRole("button", { name: "Buscar", exact: true }));
  const cartaoAna = helena.getByRole("link", { name: /Ana Clara Ribeiro/ }).first();
  await cartaoAna.waitFor({ timeout: 20000 });
  const resultadosSexta = helena.url();
  await espera(p, 1);
  await destacar(cartaoAna);
  await destacar(helena.getByText("Última vaga").first());

  await cena("10c", "Sem viagem na quinta: o app mostra as datas próximas");
  await helena.goto(resultadosSexta.replace(/data=[\d-]+/, `data=${datas.quinta}`));
  await helena.getByRole("status").filter({ hasText: "Não encontramos" }).first().waitFor({ timeout: 20000 }).catch(() => {});
  await espera(p, 2);
  await rolar(helena, 300);

  await cena("10d", "WhatsApp e Pix só aparecem depois da reserva (LGPD)");
  await helena.goto(resultadosSexta);
  await clicar(helena.getByRole("link", { name: /Ana Clara Ribeiro/ }).first());
  await helena.getByRole("button", { name: /^Reservar/ }).waitFor({ timeout: 20000 });
  await espera(p, 2);
  await destacar(helena.getByText("WhatsApp e Pix do motorista aparecem depois da reserva.").first());

  await cena("10e", "Vaga garantida: valor, chave Pix e WhatsApp da motorista");
  await clicar(helena.getByRole("button", { name: /^Reservar/ }));
  await helena.getByText("Sua vaga está garantida").first().waitFor({ timeout: 20000 });
  await espera(p, 2);
  await rolar(helena, 280);
  await clicar(helena.getByRole("button", { name: "Copiar" }).first());
  await espera(p, 1);
  await destacar(helena.getByRole("link", { name: "Chamar no WhatsApp" }).first());

  await cena("10f", "Viagem semanal: a Ana não precisa anunciar toda semana");
  await p.evaluate(() => window.celulares("ana"));
  await clicar(ana.getByRole("link", { name: "Viagens", exact: true }));
  await ana.getByText("Viagens recorrentes ativas").first().waitFor({ timeout: 20000 });
  await espera(p, 2);
  await rolar(ana, 300);

  await cena("10g", "A reserva da Helena já aparece na viagem de sexta");
  const viagemSexta = ana.getByRole("link").filter({ hasText: "2 de 3" }).first();
  await viagemSexta.waitFor({ timeout: 20000 });
  await clicar(viagemSexta);
  const passageiros = ana.getByRole("heading", { name: /Passageiros confirmados/ }).first();
  await passageiros.waitFor({ timeout: 20000 });
  await passageiros.scrollIntoViewIfNeeded();
  await destacar(ana.getByText("Helena Souza").first());

  await cena("10h", "Calculadora do valor justo: só divide o custo, sem lucro");
  await ana.goto(`${APP}/viagens/nova`);
  await escolherCidade(ana, "Saindo de", "Lavras");
  await escolherCidade(ana, "Indo para", "Guapé");
  const unica = ana.getByLabel("Única", { exact: true });
  if (await unica.count()) await unica.check();
  await ana.getByLabel("Data da 1ª viagem").fill(datas.sabado);
  await ana.getByLabel("Hora").fill("14:00");
  await digitar(ana.getByLabel("Ponto de encontro"), "Portaria principal da UFLA (demonstração)");
  const divide = ana.getByLabel("Sim", { exact: true });
  if (await divide.count()) await divide.check();
  await clicar(ana.getByRole("button", { name: "Calcular o valor justo" }));
  const litro = ana.getByLabel("Litro (R$)");
  if ((await litro.count()) && !(await litro.inputValue())) await digitar(litro, "6,30");
  await espera(p, 1);
  await clicar(ana.getByRole("button", { name: /^Usar R\$/ }));

  await cena("10i", "A mensagem pronta para o grupo de carona, com o link da viagem");
  await clicar(ana.getByRole("button", { name: /^Publicar/ }));
  const publicar = ana.getByRole("button", { name: "Publicar mesmo assim" });
  if (await publicar.isVisible().catch(() => false)) await clicar(publicar);
  await ana.getByRole("heading", { name: "Sua viagem está no ar" }).waitFor({ timeout: 20000 });
  await espera(p, 2);
  await destacar(ana.locator("blockquote").first());

  await cena("10j", "Minhas reservas: tudo o que a Helena precisa para sexta");
  await p.evaluate(() => window.celulares("helena"));
  // a confirmação da reserva não tem o menu de baixo: se ele não estiver na tela, abre a página direto
  const menuReservas = helena.getByRole("link", { name: "Reservas", exact: true });
  if (await menuReservas.isVisible().catch(() => false)) await clicar(menuReservas);
  else await helena.goto(`${APP}/reservas`);
  await helena.getByText(/Ana Clara Ribeiro|Guapé/).first().waitFor({ timeout: 20000 });

  // 11 a 19: validação, negócio, formalização, clientes e fechamento
  await cenaSlide("11", 11, "5 testes no campus em 10/11: todos concluíram sem ajuda");
  await cenaSlide("12", 12, "Taxa de 10% da vaga, com mínimo de R$ 2,00, paga pelo passageiro");
  await cenaSlide("13", 13, "Simulação: custos fixos pagos com 27 passageiros ativos por mês");
  await cenaSlide("14", 14, "No ar, com testes automáticos, em autoatendimento e com a LGPD");
  await cenaSlide("15", 15, "Sociedade limitada, Simples Nacional, 20% para cada sócio");
  await cenaSlide("16", 16, "Marca livre no INPI, código da empresa, documentos de privacidade");
  await cenaSlide("17", 17, "Lavras–Guapé primeiro, motoristas antes de passageiros");
  await cenaSlide("18", 18, "Testar de novo, ouvir um advogado, depois cobrar a taxa");
  await cenaSlide("19", 19, APP.replace(/^https?:\/\//, ""));
  await fecharCena();
  const duracao = (Date.now() - inicio) / 1000;
  transmitindo = false;
  await Promise.all(transmissoes);

  const video = p.video();
  await contexto.close();
  await navegador.close();
  palco.close();

  const carimbo = new Date().toISOString().slice(0, 16).replace(/[:T]/g, "-");
  const webm = path.join(SAIDA, `pitch-telas-${carimbo}.webm`);
  fs.renameSync(await video.path(), webm);
  const mp4 = webm.replace(/\.webm$/, ".mp4");
  execFileSync("ffmpeg", ["-y", "-loglevel", "error", "-i", webm, "-c:v", "libx264", "-preset", "medium",
    "-crf", "20", "-pix_fmt", "yuv420p", "-movflags", "+faststart", mp4]);
  const mmss = (s) => `${String(Math.floor(s / 60)).padStart(2, "0")}:${String(Math.floor(s % 60)).padStart(2, "0")}`;
  const linhas = marcadores.map((m) => `${mmss(m.t)}  ${m.id.padEnd(3)} ${m.titulo}  (narra: ${m.quem})`);
  linhas.push(`${mmss(duracao)}  fim`);
  const arquivoMarcadores = path.join(SAIDA, `marcadores-${carimbo}.txt`);
  fs.writeFileSync(arquivoMarcadores, linhas.join("\n") + "\n");
  const falas = gerarFalas(arquivoMarcadores, path.join(SAIDA, `falas-${carimbo}.md`));
  console.log(`\nvídeo: ${mp4}\nfalas por integrante: ${falas}\nmarcadores:\n${linhas.join("\n")}`);
}

if (process.argv[1] === fileURLToPath(import.meta.url)) {
  main().catch((erro) => {
    console.error(`\nfalhou: ${erro.message}`);
    process.exit(1);
  });
}
