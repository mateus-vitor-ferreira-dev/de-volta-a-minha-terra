#!/usr/bin/env python3
"""
Gera a migration que carrega as faculdades do e-MEC e as cidades onde cada uma tem
cursos presenciais (ADR 0004).

1. Baixe pelo navegador, em https://dadosabertos.mec.gov.br/indicadores-sobre-ensino-superior,
   os arquivos "Instituições de Educação Superior do Brasil" e "Cursos de Graduação do Brasil"
   e salve em backend/scripts/dados/ (a pasta fica fora do Git: o de cursos passa de 200 MB).
2. A partir de backend/, rode:

       python3 scripts/gerar-faculdades-emec.py

Escreve src/main/resources/db/migration/V007__carregar_faculdades_emec.sql.

Regras:
- Entram as instituições com situação "Ativa" ou "Em atividade".
- Uma faculdade está numa cidade quando tem curso presencial em atividade nela, ou quando
  é a sua sede. EAD fica de fora: não diz onde o estudante mora.
- Nomes em caixa alta viram "Universidade Federal de Lavras"; a sigla fica como veio.
- Só entram cidades que existem na V004 (municípios do IBGE).

Migration aplicada nunca é editada: para atualizar, gere numa versão nova com
`insert ... on conflict do update`. Só usa a biblioteca padrão do Python 3.
"""

import csv
import re
import sys
from collections import Counter
from datetime import date
from pathlib import Path

RAIZ = Path(__file__).resolve().parent.parent
DADOS = RAIZ / "scripts/dados"
ARQUIVO_INSTITUICOES = DADOS / "PDA_Lista_Instituicoes_Ensino_Superior_do_Brasil_EMEC.csv"
ARQUIVO_CURSOS = DADOS / "PDA_Dados_Cursos_Graduacao_Brasil.csv"
MIGRATION_CIDADES = RAIZ / "src/main/resources/db/migration/V004__carregar_cidades_ibge.sql"
DESTINO = RAIZ / "src/main/resources/db/migration/V007__carregar_faculdades_emec.sql"

SITUACOES_ATIVAS = {"Ativa", "Em atividade"}
LINHAS_POR_INSERT = 500
PALAVRAS_MINUSCULAS = {"a", "as", "o", "os", "e", "de", "da", "das", "do", "dos", "em", "na", "nas", "no", "nos", "para"}
NUMERAIS_ROMANOS = re.compile(r"^(?=[ivxlc]+$)c{0,3}(xc|xl|l?x{0,3})(ix|iv|v?i{0,3})$")


def codigo_municipio(texto: str) -> int | None:
    texto = texto.strip()
    return int(texto) if texto.isdigit() and int(texto) > 0 else None


def nome_legivel(nome: str) -> str:
    """Só mexe em nome todo em caixa alta: "UNIVERSIDADE FEDERAL DE LAVRAS" -> "Universidade Federal de Lavras"."""
    nome = " ".join(nome.split())
    if nome != nome.upper():
        return nome
    palavras = []
    for indice, palavra in enumerate(nome.lower().split(" ")):
        if NUMERAIS_ROMANOS.match(palavra):
            palavras.append(palavra.upper())
        elif indice > 0 and palavra in PALAVRAS_MINUSCULAS:
            palavras.append(palavra)
        else:
            palavras.append("-".join(parte[:1].upper() + parte[1:] for parte in palavra.split("-")))
    return " ".join(palavras)


def ler_cidades_do_ibge() -> set[int]:
    sql = MIGRATION_CIDADES.read_text(encoding="utf-8")
    return {int(codigo) for codigo in re.findall(r"^\s+\((\d{7}), ", sql, flags=re.MULTILINE)}


def ler_faculdades(cidades: set[int]) -> dict[int, dict]:
    faculdades = {}
    with ARQUIVO_INSTITUICOES.open(encoding="utf-8", newline="") as arquivo:
        for linha in csv.DictReader(arquivo):
            if linha["SITUACAO_IES"].strip() not in SITUACOES_ATIVAS:
                continue
            sede = codigo_municipio(linha["CODIGO_MUNICIPIO_IBGE"])
            faculdades[int(linha["CODIGO_DA_IES"])] = {
                "nome": nome_legivel(linha["NOME_DA_IES"]),
                "sigla": linha["SIGLA"].strip() or None,
                "sede": sede if sede in cidades else None,
            }
    return faculdades


def contar_cursos_presenciais(faculdades: dict[int, dict], cidades: set[int]) -> Counter:
    cursos = Counter()
    with ARQUIVO_CURSOS.open(encoding="utf-8", newline="") as arquivo:
        for linha in csv.DictReader(arquivo):
            if linha["MODALIDADE"] != "Educação Presencial" or linha["SITUACAO_CURSO"] != "Em atividade":
                continue
            faculdade = int(linha["CODIGO_IES"])
            cidade = codigo_municipio(linha["CODIGO_MUNICIPIO"])
            if faculdade in faculdades and cidade in cidades:
                cursos[(faculdade, cidade)] += 1
    # A sede entra mesmo sem curso presencial listado
    for faculdade, dados in faculdades.items():
        if dados["sede"] is not None:
            cursos[(faculdade, dados["sede"])] += 0
    return cursos


def texto_sql(valor: str | None) -> str:
    return "null" if valor is None else "'" + valor.replace("'", "''") + "'"


def inserts(tabela: str, colunas: str, valores: list[str]) -> list[str]:
    return [
        f"insert into {tabela} ({colunas}) values\n" + ",\n".join(valores[i : i + LINHAS_POR_INSERT]) + ";\n"
        for i in range(0, len(valores), LINHAS_POR_INSERT)
    ]


def gerar_sql(faculdades: dict[int, dict], cursos: Counter) -> str:
    valores_faculdades = [
        f"    ({codigo}, {texto_sql(f['nome'])}, {texto_sql(f['sigla'])}, {f['sede'] if f['sede'] else 'null'})"
        for codigo, f in sorted(faculdades.items())
    ]
    valores_cidades = [
        f"    ({faculdade}, {cidade}, {quantidade})" for (faculdade, cidade), quantidade in sorted(cursos.items())
    ]
    cabecalho = [
        "-- Faculdades do cadastro e-MEC e as cidades onde têm cursos presenciais (ADR 0004).",
        "-- Gerado por backend/scripts/gerar-faculdades-emec.py; não edite à mão.",
        "-- Fonte: dados abertos do MEC, Instituições de Educação Superior e Cursos de Graduação do Brasil.",
        f"-- Gerado em {date.today().isoformat()}: {len(faculdades)} faculdades em {len(cursos)} pares faculdade-cidade.",
        "",
    ]
    return "\n".join(
        cabecalho
        + inserts("faculdades", "id, nome, sigla, cidade_sede_id", valores_faculdades)
        + inserts("faculdades_cidades", "faculdade_id, cidade_id, cursos_presenciais", valores_cidades)
    )


def main() -> None:
    for arquivo in (ARQUIVO_INSTITUICOES, ARQUIVO_CURSOS):
        if not arquivo.exists():
            sys.exit(f"Arquivo não encontrado: {arquivo}\nVeja no topo deste script como baixar.")
    cidades = ler_cidades_do_ibge()
    faculdades = ler_faculdades(cidades)
    cursos = contar_cursos_presenciais(faculdades, cidades)
    DESTINO.write_text(gerar_sql(faculdades, cursos), encoding="utf-8")
    print(f"{len(faculdades)} faculdades e {len(cursos)} pares faculdade-cidade gravados em {DESTINO}")


if __name__ == "__main__":
    main()
