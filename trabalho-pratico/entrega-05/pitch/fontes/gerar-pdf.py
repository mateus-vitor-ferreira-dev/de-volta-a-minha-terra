#!/usr/bin/env python3
"""Junta os slides do pitch num HTML só e gera o PDF com o Chrome, uma página por slide.

Uso: python3 trabalho-pratico/entrega-05/pitch/fontes/gerar-pdf.py
Precisa do Google Chrome (ou Chromium) e de internet, para a fonte Overpass.
"""
import json
import pathlib
import shutil
import subprocess

fontes = pathlib.Path(__file__).resolve().parent
pitch = fontes.parent
deck = json.loads((fontes / "deck.json").read_text(encoding="utf-8"))
css = (fontes / "deck.css").read_text(encoding="utf-8")
slides = "\n".join((fontes / "slides" / f"{i}.html").read_text(encoding="utf-8") for i in deck["order"])
links = "\n".join(f'<link rel="stylesheet" href="{f["href"]}">' for f in deck["faces"].values() if "href" in f)

html = f"""<!doctype html>
<html lang="pt-BR">
<head>
<meta charset="utf-8">
<title>{deck["title"]}</title>
{links}
<style>
@page {{ size: 1920px 1080px; margin: 0; }}
html, body {{ margin: 0; padding: 0; }}
{css}
section {{ position: relative; width: 1920px; height: 1080px; box-sizing: border-box; overflow: hidden; break-after: page; }}
section aside {{ display: none; }}
* {{ animation: none !important; }}
</style>
</head>
<body>
{slides}
</body>
</html>
"""
saida_html = pitch / "slides.html"
saida_html.write_text(html, encoding="utf-8")

chrome = next(filter(None, map(shutil.which, ["google-chrome", "google-chrome-stable", "chromium", "chromium-browser"])), None)
if chrome is None:
    raise SystemExit("Chrome não encontrado: o HTML foi gerado, mas o PDF não.")
subprocess.run(
    [chrome, "--headless=new", "--no-pdf-header-footer", "--virtual-time-budget=10000",
     f"--print-to-pdf={pitch / 'slides.pdf'}", saida_html.as_uri()],
    check=True, stderr=subprocess.DEVNULL,
)
print(f"Gerados {saida_html} e {pitch / 'slides.pdf'}")
