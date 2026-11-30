// Gera o PDF das falas para mandar no grupo, a partir de ../falas-para-gravar.md.
//
//   PRAZO="hoje, até as 12h" node falas.mjs para-gravar && node documento-pdf.mjs
//
// Precisa de internet para a fonte Overpass. Sai em ../falas-para-gravar.pdf.

import { chromium } from "playwright";
import { execFileSync } from "node:child_process";
import fs from "node:fs";
import path from "node:path";
import { PITCH } from "./falas.mjs";

const markdown = path.join(PITCH, "falas-para-gravar.md");
const destino = path.join(PITCH, "falas-para-gravar.pdf");
const corpo = execFileSync("npx", ["-y", "marked@15", "--gfm", "-i", markdown]).toString();
const css = `body{font-family:Overpass,"Helvetica Neue",Arial,sans-serif;font-size:11pt;color:#1d2a22;line-height:1.5}
h1{font-size:20pt;color:#0b4d32;margin:0 0 8px}
h2{font-size:15pt;color:#0b4d32;border-bottom:3px solid #e9a23b;padding-bottom:4px;margin:26px 0 10px;break-after:avoid}
h3{font-size:12pt;color:#0b4d32;background:#f3f1ea;padding:6px 10px;border-left:4px solid #0b4d32;margin:16px 0 8px;break-after:avoid}
blockquote{margin:6px 0 10px;padding:8px 14px;background:#fbf7ea;border-left:4px solid #e9a23b;font-size:12pt;break-inside:avoid}
blockquote p{margin:0}
table{border-collapse:collapse;width:100%;font-size:10pt;margin:8px 0}
th,td{border:1px solid #d6d3c8;padding:5px 8px;text-align:left}th{background:#f3f1ea}
code{font-family:monospace;background:#f3f1ea;padding:1px 4px;border-radius:3px}
h2{break-before:page}h2:first-of-type,h2:nth-of-type(2),h2:nth-of-type(3){break-before:auto}`;

const navegador = await chromium.launch();
const pagina = await navegador.newPage();
await pagina.setContent(
  `<!doctype html><html lang="pt-BR"><head><meta charset="utf-8"><link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Overpass:wght@400..800&display=swap"><style>${css}</style></head><body>${corpo}</body></html>`,
  { waitUntil: "networkidle" },
);
await pagina.pdf({
  path: destino, format: "A4", printBackground: true,
  margin: { top: "16mm", bottom: "16mm", left: "16mm", right: "16mm" },
  displayHeaderFooter: true, headerTemplate: "<span></span>",
  footerTemplate: `<div style="font-size:8px;color:#777;width:100%;padding:0 16mm;display:flex;justify-content:space-between"><span>De volta à minha terra · falas do vídeo do pitch</span><span><span class="pageNumber"></span>/<span class="totalPages"></span></span></div>`,
});
await navegador.close();
fs.existsSync(destino) && console.log(`PDF: ${destino}`);
