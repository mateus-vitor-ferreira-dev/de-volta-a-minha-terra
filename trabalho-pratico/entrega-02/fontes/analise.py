"""Processa as respostas do questionário da Entrega 2 e gera os gráficos.

Uso: python3 analise.py   (a partir desta pasta; só usa a biblioteca padrão)

Lê trabalho-pratico/pesquisa/questionario/respostas.csv, imprime as contagens e os
cruzamentos usados no documento e grava os gráficos em graficos/*.svg.
"""

import csv
from collections import Counter
from html import escape
from pathlib import Path

AQUI = Path(__file__).parent
RESPOSTAS = AQUI / "../../pesquisa/questionario/respostas.csv"
GRAFICOS = AQUI / "graficos"

DISTANCIAS = ["Até 100 km", "De 100 a 300 km", "De 300 a 500 km", "Mais de 500 km"]
FREQUENCIAS = ["Toda semana", "A cada 15 dias", "Uma vez por mês", "Menos que isso"]
MEIOS = [
    "Carona achada em grupo de WhatsApp ou Facebook",
    "Carona por aplicativo (BlaBlaCar ou outro)",
    "Ônibus",
    "Carona com amigo ou conhecido",
    "Meu próprio carro ou moto",
    "Alguém da família me buscou",
]
MEIOS_CURTOS = {
    MEIOS[0]: "Grupo de WhatsApp/Facebook",
    MEIOS[1]: "Aplicativo (BlaBlaCar)",
    MEIOS[2]: "Ônibus",
    MEIOS[3]: "Carona com amigo",
    MEIOS[4]: "Carro próprio",
    MEIOS[5]: "Família buscou",
}
DIFICULDADES = {
    "horario": "Achar um horário que servisse",
    "preco": "O preço",
    "confiavel": "Achar alguém confiável",
    "vaga": "Vaga em cima da hora*",
    "combinar": "Combinar encontro e saída*",
    "nada": "Nada, foi tranquilo",
}
GASTOS = ["Nada", "Até R$ 30", "De R$ 30 a R$ 60", "De R$ 60 a R$ 100", "Mais de R$ 100"]

COR = "#0a5c3c"  # --placa, a cor da marca
TINTA = "#231a15"
APOIO = "#5c6b62"
LINHA = "#d5dcd4"


def carregar():
    with open(RESPOSTAS, encoding="utf-8") as arquivo:
        todas = list(csv.DictReader(arquivo))
    validas = [r for r in todas if r["publico"] == "Sim"]
    for r in validas:
        r["dificuldades"] = r["o_que_deu_trabalho"].split(";")
        r["teve_dificuldade"] = r["dificuldades"] != ["nada"]
        r["frequente"] = r["frequencia"] in ("Toda semana", "A cada 15 dias")
    return todas, validas


def pct(parte, total):
    return f"{round(100 * parte / total)}%"


def tabela(titulo, ordem, contagem, total, rotulos=None):
    print(f"\n{titulo} (n = {total})")
    for chave in ordem:
        nome = (rotulos or {}).get(chave, chave)
        print(f"  {nome:<34} {contagem[chave]:>3}  {pct(contagem[chave], total):>4}")


def grafico(arquivo, titulo, itens, total):
    """Barras horizontais de uma série só, com o valor na ponta de cada barra."""
    largura, rotulo, margem_dir = 640, 210, 70
    altura_faixa, espessura = 34, 20
    topo = 40
    altura = topo + altura_faixa * len(itens) + 12
    maximo = max(v for _, v in itens) or 1
    area = largura - rotulo - margem_dir
    partes = [
        f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {largura} {altura}" '
        f'width="{largura}" height="{altura}" font-family="Inter, Arial, sans-serif" role="img" '
        f'aria-label="{escape(titulo)}">',
        f'<text x="0" y="18" font-size="15" font-weight="600" fill="{TINTA}">{escape(titulo)}</text>',
        f'<line x1="{rotulo}" y1="{topo - 6}" x2="{rotulo}" y2="{altura - 8}" stroke="{LINHA}" stroke-width="1"/>',
    ]
    for i, (nome, valor) in enumerate(itens):
        y = topo + i * altura_faixa
        w = area * valor / maximo
        meio = y + espessura / 2
        partes.append(
            f'<text x="{rotulo - 10}" y="{meio + 5}" font-size="13" text-anchor="end" fill="{TINTA}">{escape(nome)}</text>'
        )
        if valor:
            r = min(4, w / 2)
            # Ponta arredondada só no fim da barra; o começo fica reto, preso à linha de base.
            partes.append(
                f'<path d="M{rotulo},{y} H{rotulo + w - r} Q{rotulo + w},{y} {rotulo + w},{y + r} '
                f'V{y + espessura - r} Q{rotulo + w},{y + espessura} {rotulo + w - r},{y + espessura} '
                f'H{rotulo} Z" fill="{COR}"/>'
            )
        partes.append(
            f'<text x="{rotulo + w + 8}" y="{meio + 5}" font-size="13" fill="{APOIO}">'
            f'{valor} ({pct(valor, total)})</text>'
        )
    partes.append("</svg>")
    (GRAFICOS / arquivo).write_text("\n".join(partes) + "\n", encoding="utf-8")


def main():
    todas, validas = carregar()
    n = len(validas)
    print(f"Respostas: {len(todas)} · fora do público: {len(todas) - n} · válidas: {n}")

    distancia = Counter(r["distancia"] for r in validas)
    frequencia = Counter(r["frequencia"] for r in validas)
    meio = Counter(r["como_foi"] for r in validas)
    dificuldade = Counter(d for r in validas for d in r["dificuldades"])
    gasto = Counter(r["gasto_ida"] for r in validas)

    tabela("Distância", DISTANCIAS, distancia, n)
    tabela("Frequência", FREQUENCIAS, frequencia, n)
    tabela("Como foi da última vez", MEIOS, meio, n, MEIOS_CURTOS)
    tabela("O que deu trabalho (várias por pessoa)", DIFICULDADES, dificuldade, n, DIFICULDADES)
    tabela("Gasto só na ida", GASTOS, gasto, n)

    carona = sum(meio[m] for m in MEIOS[:4] if m != "Ônibus")
    com_dificuldade = sum(r["teve_dificuldade"] for r in validas)
    cortadas = sum(r["dificuldades_cortadas"] == "sim" for r in validas)
    print(f"\nForam de carona (grupo, aplicativo ou amigo): {carona} ({pct(carona, n)})")
    print(f"Tiveram alguma dificuldade: {com_dificuldade} ({pct(com_dificuldade, n)})")
    print(f"Células de dificuldade cortadas na captura: {cortadas}")

    print("\nCruzamento: frequência × dificuldade")
    for freq in FREQUENCIAS:
        grupo = [r for r in validas if r["frequencia"] == freq]
        dif = sum(r["teve_dificuldade"] for r in grupo)
        print(f"  {freq:<18} {dif:>2} de {len(grupo):>2} com dificuldade ({pct(dif, len(grupo))})")
    frequentes = [r for r in validas if r["frequente"]]
    dif_freq = sum(r["teve_dificuldade"] for r in frequentes)
    print(f"  2+ vezes por mês   {dif_freq:>2} de {len(frequentes):>2} ({pct(dif_freq, len(frequentes))})")
    sem_carro = [r for r in frequentes if r["como_foi"] != MEIOS[4]]
    dif_sem = sum(r["teve_dificuldade"] for r in sem_carro)
    print(f"  ... sem os de carro próprio: {dif_sem} de {len(sem_carro)} ({pct(dif_sem, len(sem_carro))})")

    print("\nCruzamento: distância × dificuldade e principal dificuldade")
    for dist in DISTANCIAS:
        grupo = [r for r in validas if r["distancia"] == dist]
        dif = sum(r["teve_dificuldade"] for r in grupo)
        contagem = Counter(d for r in grupo for d in r["dificuldades"] if d != "nada")
        principais = ", ".join(f"{DIFICULDADES[k]} {v}" for k, v in contagem.most_common(2))
        print(f"  {dist:<16} {dif:>2} de {len(grupo):>2} ({pct(dif, len(grupo))}) · {principais}")

    print("\nCruzamento: meio de transporte × gasto e dificuldade")
    for m in MEIOS:
        grupo = [r for r in validas if r["como_foi"] == m]
        if not grupo:
            continue
        gastos = Counter(r["gasto_ida"] for r in grupo).most_common(1)[0]
        dif = Counter(d for r in grupo for d in r["dificuldades"]).most_common(2)
        texto = ", ".join(f"{DIFICULDADES[k]} {v}" for k, v in dif)
        print(f"  {MEIOS_CURTOS[m]:<28} {len(grupo):>2} · gasto mais comum: {gastos[0]} ({gastos[1]}) · {texto}")

    GRAFICOS.mkdir(exist_ok=True)
    grafico("meio.svg", "Como foi para casa da última vez",
            [(MEIOS_CURTOS[m], meio[m]) for m in MEIOS], n)
    grafico("dificuldades.svg", "O que deu trabalho nessa viagem (várias por pessoa)",
            [(DIFICULDADES[k], dificuldade[k]) for k in DIFICULDADES], n)
    grafico("frequencia.svg", "Com que frequência vai para a sua cidade",
            [(f, frequencia[f]) for f in FREQUENCIAS], n)
    grafico("distancia.svg", "Distância de Lavras até a cidade de origem",
            [(d, distancia[d]) for d in DISTANCIAS], n)
    grafico("gasto.svg", "Quanto gastou só na ida",
            [(g, gasto[g]) for g in GASTOS], n)
    print(f"\nGráficos gravados em {GRAFICOS.resolve()}")


if __name__ == "__main__":
    main()
