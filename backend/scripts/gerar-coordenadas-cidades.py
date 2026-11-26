#!/usr/bin/env python3
"""
Gera a migration com a latitude e a longitude da sede de cada município, usadas para
estimar a distância entre a origem e o destino de uma viagem.

Uso, a partir de backend/:

    python3 scripts/gerar-coordenadas-cidades.py

Lê a tabela do projeto municipios-brasileiros (licença MIT, montada a partir de dados do
IBGE) e escreve src/main/resources/db/migration/V013__adicionar_coordenadas_em_cidades.sql.
A chave é o código do IBGE, o mesmo `id` da tabela `cidades`. Município sem coordenada
na fonte fica com as colunas nulas, e o app pede a distância ao motorista.

Migration aplicada nunca é editada: para atualizar, gere uma versão nova só com o `update`.
Só usa a biblioteca padrão do Python 3.
"""

import csv
import io
import sys
import urllib.request
from datetime import date
from pathlib import Path

URL_COORDENADAS = (
    "https://raw.githubusercontent.com/kelvins/municipios-brasileiros/main/csv/municipios.csv"
)
DESTINO = (
    Path(__file__).resolve().parent.parent
    / "src/main/resources/db/migration/V013__adicionar_coordenadas_em_cidades.sql"
)
LINHAS_POR_UPDATE = 500


def buscar_coordenadas() -> list[tuple[int, str, str]]:
    with urllib.request.urlopen(URL_COORDENADAS, timeout=60) as resposta:
        texto = resposta.read().decode("utf-8")
    linhas = csv.DictReader(io.StringIO(texto))
    coordenadas = []
    for linha in linhas:
        latitude, longitude = float(linha["latitude"]), float(linha["longitude"])
        # O Brasil inteiro cabe nesse retângulo; fora dele é erro na fonte
        if not (-34.0 <= latitude <= 6.0 and -74.0 <= longitude <= -28.0):
            sys.exit(f"Coordenada fora do Brasil para {linha['codigo_ibge']}; nada foi gravado.")
        coordenadas.append((int(linha["codigo_ibge"]), f"{latitude:.4f}", f"{longitude:.4f}"))
    return sorted(coordenadas)


def gerar_sql(coordenadas: list[tuple[int, str, str]]) -> str:
    linhas = [
        "-- Latitude e longitude da sede de cada município, para estimar a distância da viagem.",
        "-- Gerado por backend/scripts/gerar-coordenadas-cidades.py; não edite à mão.",
        f"-- Fonte: {URL_COORDENADAS}",
        "-- (municipios-brasileiros, licença MIT, (c) 2016 Kelvin S. do Prado, a partir de dados do IBGE)",
        f"-- Gerado em {date.today().isoformat()}: {len(coordenadas)} municípios com coordenada.",
        "",
        "alter table cidades",
        "    add column latitude  numeric(7, 4),",
        "    add column longitude numeric(7, 4);",
        "",
    ]
    for inicio in range(0, len(coordenadas), LINHAS_POR_UPDATE):
        lote = coordenadas[inicio : inicio + LINHAS_POR_UPDATE]
        valores = ",\n".join(f"    ({id}, {lat}, {lon})" for id, lat, lon in lote)
        linhas.append(
            "update cidades c set latitude = v.latitude, longitude = v.longitude\n"
            f"from (values\n{valores}\n) as v (id, latitude, longitude)\n"
            "where c.id = v.id;\n"
        )
    return "\n".join(linhas)


def main() -> None:
    coordenadas = buscar_coordenadas()
    if len(coordenadas) < 5500:
        sys.exit(f"A fonte devolveu só {len(coordenadas)} municípios; nada foi gravado.")
    DESTINO.write_text(gerar_sql(coordenadas), encoding="utf-8")
    print(f"{len(coordenadas)} coordenadas gravadas em {DESTINO}")


if __name__ == "__main__":
    main()
