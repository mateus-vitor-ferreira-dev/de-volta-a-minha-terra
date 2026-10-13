#!/usr/bin/env python3
"""
Gera a migration que carrega os municípios do IBGE na tabela `cidades` (ADR 0003).

Uso, a partir de backend/:

    python3 scripts/gerar-cidades-ibge.py

Busca a lista oficial na API de localidades do IBGE e escreve
src/main/resources/db/migration/V004__carregar_cidades_ibge.sql.

Migration aplicada nunca é editada. Para atualizar a lista (município novo, nome
corrigido), gere o SQL de novo com outro nome de arquivo, numa versão nova, e troque
o `insert` por um `insert ... on conflict (id) do update`.
Só usa a biblioteca padrão do Python 3.
"""

import gzip
import json
import sys
import urllib.request
from datetime import date
from pathlib import Path

URL_MUNICIPIOS = "https://servicodados.ibge.gov.br/api/v1/localidades/municipios?view=nivelado"
DESTINO = (
    Path(__file__).resolve().parent.parent
    / "src/main/resources/db/migration/V004__carregar_cidades_ibge.sql"
)
LINHAS_POR_INSERT = 500


def buscar_municipios() -> list[dict]:
    with urllib.request.urlopen(URL_MUNICIPIOS, timeout=60) as resposta:
        corpo = resposta.read()
    # A API responde em gzip mesmo sem o cliente pedir
    if corpo[:2] == b"\x1f\x8b":
        corpo = gzip.decompress(corpo)
    municipios = json.loads(corpo)
    return sorted(municipios, key=lambda m: m["municipio-id"])


def texto_sql(valor: str) -> str:
    return "'" + valor.replace("'", "''") + "'"


def gerar_sql(municipios: list[dict]) -> str:
    linhas = [
        "-- Municípios brasileiros, da API de localidades do IBGE (ADR 0003).",
        "-- Gerado por backend/scripts/gerar-cidades-ibge.py; não edite à mão.",
        f"-- Fonte: {URL_MUNICIPIOS}",
        f"-- Gerado em {date.today().isoformat()}: {len(municipios)} municípios.",
        "",
    ]
    for inicio in range(0, len(municipios), LINHAS_POR_INSERT):
        lote = municipios[inicio : inicio + LINHAS_POR_INSERT]
        valores = ",\n".join(
            f"    ({m['municipio-id']}, {texto_sql(m['municipio-nome'])}, '{m['UF-sigla']}')"
            for m in lote
        )
        linhas.append(f"insert into cidades (id, nome, uf) values\n{valores};\n")
    return "\n".join(linhas)


def main() -> None:
    municipios = buscar_municipios()
    if len(municipios) < 5500:
        sys.exit(f"A API do IBGE devolveu só {len(municipios)} municípios; nada foi gravado.")
    DESTINO.write_text(gerar_sql(municipios), encoding="utf-8")
    print(f"{len(municipios)} municípios gravados em {DESTINO}")


if __name__ == "__main__":
    main()
