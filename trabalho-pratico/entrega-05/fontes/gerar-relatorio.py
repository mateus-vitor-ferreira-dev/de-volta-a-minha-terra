#!/usr/bin/env python3
"""Gera o PDF do relatório final a partir do Markdown, com o Chrome.

Uso: python trabalho-pratico/entrega-05/fontes/gerar-relatorio.py
Precisa de Node (npx) e do Google Chrome ou do Microsoft Edge.
"""
from __future__ import annotations

import pathlib
import shutil
import subprocess
import sys
import tempfile

RAIZ = pathlib.Path(__file__).resolve().parents[3]
ENTREGA = RAIZ / "trabalho-pratico" / "entrega-05"
MARKDOWN = ENTREGA / "relatorio-final.md"
HTML = ENTREGA / "relatorio-final.html"
PDF = ENTREGA / "relatorio-final.pdf"

CSS = r"""
@page { size: A4; margin: 17mm 15mm 18mm; }
@page :first { margin: 0; }
* { box-sizing: border-box; }
html, body { margin: 0; padding: 0; }
body {
  font-family: "Segoe UI", Inter, Arial, sans-serif;
  font-size: 10pt;
  line-height: 1.42;
  color: #231a15;
  background: #fff;
  overflow-wrap: break-word;
}
h1 { color: #0a5c3c; font-size: 22pt; line-height: 1.15; margin: 0 0 6pt; }
h2 {
  color: #0a5c3c;
  font-size: 13.2pt;
  line-height: 1.2;
  margin: 15pt 0 5pt;
  padding-bottom: 2.5pt;
  border-bottom: 1pt solid #0a5c3c;
  break-after: avoid;
}
h3 {
  color: #231a15;
  font-size: 10.8pt;
  margin: 10pt 0 3pt;
  break-after: avoid;
}
p { margin: 0 0 5.5pt; text-align: justify; orphans: 3; widows: 3; }
ul, ol { margin: 3pt 0 6pt 15pt; padding: 0; }
ol { font-size: 9.3pt; line-height: 1.34; }
li { margin: 0 0 2.5pt; text-align: justify; }
a { color: #0a5c3c; text-decoration: none; overflow-wrap: anywhere; }
strong { color: #16261c; }
table {
  width: 100%;
  border-collapse: collapse;
  margin: 4pt 0 9pt;
  font-size: 8.2pt;
  line-height: 1.3;
  page-break-inside: auto;
}
thead { display: table-header-group; }
tr { break-inside: avoid; }
th, td {
  border: 0.55pt solid #cfd8d0;
  padding: 2.6pt 3.4pt;
  vertical-align: top;
  text-align: left;
}
th { background: #eef3ee; color: #16261c; font-weight: 600; }
td:first-child { overflow-wrap: anywhere; }
th { overflow-wrap: normal; }
blockquote {
  margin: 6pt 0;
  padding: 4pt 9pt;
  border-left: 2.5pt solid #0a5c3c;
  background: #eef3ee;
  color: #33443a;
}
code {
  font-family: Consolas, "Courier New", monospace;
  font-size: 8.3pt;
  background: #eef3ee;
  padding: 0 2pt;
}
img { display: block; max-width: 100%; margin: 6pt auto; break-inside: avoid; }
img[src$=".png"] { width: 92%; border: 0.6pt solid #cfd8d0; }
hr { border: 0; border-top: 0.6pt solid #cfd8d0; margin: 8pt 0; }
.page-break { break-before: page; }

.capa {
  height: 297mm;
  padding: 30mm 25mm 22mm;
  background: #0a5c3c;
  color: #fff;
  position: relative;
  break-after: page;
  overflow: hidden;
}
.capa .logo { width: 118mm; margin: 0 0 24mm 0; }
.capa .rotulo {
  font-size: 9pt;
  letter-spacing: 1.5pt;
  text-transform: uppercase;
  color: #bfe3cf;
  margin: 0 0 4mm 0;
}
.capa h1 {
  color: #fff;
  font-size: 38pt;
  line-height: 1.02;
  margin: 0 0 5mm 0;
  letter-spacing: -0.5pt;
}
.capa .subtitulo {
  color: #e7f4eb;
  font-size: 15pt;
  line-height: 1.3;
  margin: 0 0 7mm 0;
  max-width: 150mm;
}
.capa .curso {
  color: #bfe3cf;
  font-size: 10.5pt;
  margin: 0 0 12mm 0;
}
.capa .integrantes p {
  color: #fff;
  font-size: 11pt;
  margin: 0 0 2.2mm 0;
  text-align: left;
}
.capa .data {
  position: absolute;
  left: 25mm;
  bottom: 24mm;
  color: #fff;
  font-size: 10pt;
  margin: 0;
}
.capa .links {
  position: absolute;
  left: 25mm;
  right: 25mm;
  bottom: 12mm;
  color: #bfe3cf;
  font-size: 7.8pt;
  line-height: 1.35;
  margin: 0;
  text-align: left;
}
"""


def chrome() -> str | None:
    candidatos = [
        shutil.which("chrome"),
        shutil.which("google-chrome"),
        r"C:\Program Files\Google\Chrome\Application\chrome.exe",
        r"C:\Program Files (x86)\Google\Chrome\Application\chrome.exe",
        r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe",
        r"C:\Program Files\Microsoft\Edge\Application\msedge.exe",
    ]
    for candidato in candidatos:
        if candidato and pathlib.Path(candidato).exists():
            return str(candidato)
    return None


def main() -> int:
    texto = MARKDOWN.read_text(encoding="utf-8")
    if texto.startswith("---"):
        partes = texto.split("---", 2)
        if len(partes) == 3:
            texto = partes[2].lstrip("\n")

    with tempfile.TemporaryDirectory() as tmp:
        tmp_md = pathlib.Path(tmp) / "relatorio.md"
        tmp_html = pathlib.Path(tmp) / "corpo.html"
        tmp_md.write_text(texto, encoding="utf-8")
        subprocess.run(
            [*(["cmd", "/c"] if sys.platform == "win32" else []), "npx", "--yes", "marked@18", "--gfm", str(tmp_md), "-o", str(tmp_html)],
            check=True,
        )
        corpo = tmp_html.read_text(encoding="utf-8")

    html = f"""<!doctype html>
<html lang="pt-BR">
<head>
<meta charset="utf-8">
<title>Relatório final — De volta à minha terra</title>
<style>{CSS}</style>
</head>
<body>
{corpo}
</body>
</html>
"""
    HTML.write_text(html, encoding="utf-8")

    navegador = chrome()
    if not navegador:
        raise SystemExit("Chrome/Edge não encontrado: o HTML foi gerado, mas o PDF não.")
    subprocess.run(
        [
            navegador,
            "--headless=new",
            "--disable-gpu",
            "--no-pdf-header-footer",
            "--virtual-time-budget=15000",
            f"--print-to-pdf={PDF}",
            HTML.as_uri(),
        ],
        check=True,
        stderr=subprocess.DEVNULL,
    )
    print(f"Gerado: {PDF.name}")
    HTML.unlink(missing_ok=True)
    try:
        from pypdf import PdfReader

        leitor = PdfReader(str(PDF))
        print(f"Páginas: {len(leitor.pages)}")
        for numero, pagina in enumerate(leitor.pages, start=1):
            texto_pagina = (pagina.extract_text() or "").replace("\n", " ")
            marcos = [
                marco
                for marco in ("2. Resumo executivo", "44. Referências", "45. Apêndices")
                if marco in texto_pagina
            ]
            if marcos:
                print(f"  p. {numero}: {', '.join(marcos)}")
    except Exception as erro:  # pragma: no cover - diagnóstico
        print(f"Não foi possível contar as páginas: {erro}", file=sys.stderr)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
