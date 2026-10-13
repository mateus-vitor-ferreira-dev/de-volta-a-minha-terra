#!/usr/bin/env bash
# Gera ../../entregas/entrega-02/entrega-02.pdf a partir de entrega-02.md.
# Uso: ./gerar-pdf.sh   (precisa de Node e do Google Chrome ou Chromium)
set -euo pipefail
cd "$(dirname "$0")"

python3 analise.py > /dev/null

corpo=$(awk 'NR==1 && /^---$/ {f=1; next} f && /^---$/ {f=0; next} !f' entrega-02.md | npx --yes marked@18 --gfm)

cat > entrega-02.html <<HTML
<!doctype html>
<html lang="pt-BR">
<head>
<meta charset="utf-8">
<title>Entrega 2 — De volta à minha terra</title>
<style>
  @page { size: A4; margin: 18mm 16mm 20mm; }
  :root { --placa: #0a5c3c; --tinta: #231a15; --apoio: #5c6b62; --linha: #d5dcd4; --neblina: #eef1ec; }
  body { font-family: Inter, "Segoe UI", Arial, sans-serif; color: var(--tinta); background: #fff;
         font-size: 10.5pt; line-height: 1.5; }
  h1 { color: var(--placa); font-size: 21pt; margin: 0 0 6pt; }
  h2 { color: var(--placa); font-size: 14pt; margin: 18pt 0 6pt; padding-bottom: 3pt;
       border-bottom: 1.5pt solid var(--placa); break-after: avoid; }
  h3 { font-size: 11.5pt; margin: 12pt 0 4pt; break-after: avoid; }
  p, li { orphans: 3; widows: 3; }
  a { color: var(--placa); }
  table { width: 100%; border-collapse: collapse; margin: 6pt 0 10pt; font-size: 9pt; break-inside: auto; }
  tr { break-inside: avoid; }
  th, td { border: 0.75pt solid var(--linha); padding: 3.5pt 5pt; text-align: left; vertical-align: top; }
  th { background: var(--neblina); }
  blockquote { margin: 8pt 0; padding: 4pt 10pt; border-left: 3pt solid var(--placa); background: var(--neblina); }
  code { font-size: 8.5pt; background: var(--neblina); padding: 0 2pt; border-radius: 2pt; }
  img { display: block; max-width: 100%; margin: 6pt auto; break-inside: avoid; }
  img[src\$=".svg"] { width: 15cm; }
  img[src\$=".png"] { border: 0.75pt solid var(--linha); }
  em { color: var(--apoio); }
</style>
</head>
<body>
$corpo
</body>
</html>
HTML

chrome=$(command -v google-chrome || command -v chromium || command -v chromium-browser)
"$chrome" --headless --disable-gpu --no-pdf-header-footer --print-to-pdf="$PWD/../../entregas/entrega-02/entrega-02.pdf" \
  "file://$PWD/entrega-02.html" 2>/dev/null
rm entrega-02.html
echo "PDF gerado: $(realpath ../../entregas/entrega-02/entrega-02.pdf)"
