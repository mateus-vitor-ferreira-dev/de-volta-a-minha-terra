"""Monta a simulação financeira da Entrega 5 (#50) a partir da decisão da ADR 0007 (taxa de 10% com mínimo de R$ 2,00).

Uso: python fontes/montar-simulacao.py simulacao-financeira.xlsx   (precisa do openpyxl)

Para mudar uma suposição, prefira editar a planilha direto (células azuis da aba Suposições).
Rodar este script de novo apaga o que foi editado nela.
"""

import sys

from openpyxl import Workbook
from openpyxl.comments import Comment
from openpyxl.styles import Alignment, Border, Font, PatternFill, Side
from openpyxl.utils import get_column_letter
from openpyxl.workbook.properties import CalcProperties

SAIDA = sys.argv[1]

FONTE = "Arial"
AZUL = Font(name=FONTE, color="0000FF")
AZUL_NEGRITO = Font(name=FONTE, color="0000FF", bold=True)
PRETO = Font(name=FONTE)
NEGRITO = Font(name=FONTE, bold=True)
VERDE = Font(name=FONTE, color="008000")
TITULO = Font(name=FONTE, bold=True, size=14)
SUBTITULO = Font(name=FONTE, bold=True, size=11, color="FFFFFF")
CINZA = Font(name=FONTE, color="595959", italic=True)
AMARELO = PatternFill("solid", fgColor="FFFF00")
CABECALHO = PatternFill("solid", fgColor="0A5C3C")
LINHA_FINA = Border(bottom=Side(style="thin", color="BFBFBF"))
QUEBRA = Alignment(wrap_text=True, vertical="top")

REAIS = '"R$" #,##0.00;("R$" #,##0.00);"-"'
REAIS_INTEIRO = '"R$" #,##0;("R$" #,##0);"-"'
DOLAR = '"US$" #,##0.00;("US$" #,##0.00);"-"'
PCT = '0.0%;(0.0%);"-"'
NUM = '#,##0;(#,##0);"-"'
NUM_DEC = '#,##0.00;(#,##0.00);"-"'

wb = Workbook()


def larguras(ws, valores):
    for i, w in enumerate(valores, start=1):
        ws.column_dimensions[get_column_letter(i)].width = w


def cabecalho(ws, linha, textos):
    for i, t in enumerate(textos, start=1):
        c = ws.cell(row=linha, column=i, value=t)
        c.font = SUBTITULO
        c.fill = CABECALHO
        c.alignment = Alignment(wrap_text=True, vertical="center")


# ---------------------------------------------------------------- Leia-me
ws = wb.active
ws.title = "Leia-me"
larguras(ws, [110])
linhas = [
    ("Simulação financeira — De volta à minha terra", TITULO),
    ("Entrega 5 (issue #50). Modelo de receita atualizado pela ADR 0007 (10% com mínimo de R$ 2,00).", CINZA),
    ("", PRETO),
    ("O que é", NEGRITO),
    ("A empresa cobra do passageiro uma taxa de reserva de 10% do valor da vaga (mínimo de R$ 2,00), só quando a reserva é confirmada. "
     "Buscar, ver detalhes, anunciar e compartilhar continuam grátis, e o valor integral da viagem vai direto ao motorista pelo Pix (RN01). "
     "Esta planilha estima receita, custos, impostos, três cenários e o ponto de equilíbrio da primeira operação (12 meses na UFLA).", PRETO),
    ("", PRETO),
    ("Como usar", NEGRITO),
    ("1. Edite só as células em AZUL da aba Suposições. As de fundo AMARELO são as que mais mudam o resultado ou são variáveis-chave do negócio.", PRETO),
    ("2. Escolha o cenário (1 = pessimista, 2 = base, 3 = otimista) na célula amarela 'Cenário escolhido'.", PRETO),
    ("3. As outras abas são só fórmulas: Cenários compara os três; Primeira operação mostra mês a mês o cenário escolhido; Tributação detalha o enquadramento fiscal.", PRETO),
    ("", PRETO),
    ("Cores", NEGRITO),
    ("Azul: valor digitado (suposição ou dado de pesquisa). Preto: fórmula. Verde: valor puxado de outra aba. Fundo amarelo: suposição-chave ou resultado principal.", PRETO),
    ("", PRETO),
    ("Pesquisa e fundamentação", NEGRITO),
    ("Preço: trecho médio de R$ 35,00 (entrevistas E2: 54% entre R$ 30 e R$ 60). A 10%, a taxa média é R$ 3,50 por reserva (mínimo R$ 2,00 garantido pela ADR 0007).", PRETO),
    ("Mercado: ~4.000 estudantes da UFLA que residem a até 300 km de Lavras com frequência de viagem quinzenal.", PRETO),
    ("Tributação: Simples Nacional, Anexo III (alíquota efetiva de 6% sobre receita de intermediação até R$ 180 mil/ano). O CNAE 6319-4/00 não permite MEI.", PRETO),
    ("Custos pesquisados: JUCEMG (R$ 414) + e-CNPJ (R$ 180), assessoria jurídica inicial (R$ 1.200), contabilidade digital (R$ 189/mês) e servidor Hetzner/AWS (US$ 26/mês).", PRETO),
]
for i, (t, f) in enumerate(linhas, start=1):
    c = ws.cell(row=i, column=1, value=t)
    c.font = f
    c.alignment = QUEBRA

# ---------------------------------------------------------------- Suposições
su = wb.create_sheet("Suposições")
larguras(su, [46, 16, 16, 16, 70])
su["A1"] = "Suposições"
su["A1"].font = TITULO
su["A2"] = "Edite só as células azuis. Cada valor tem a fonte ou o motivo na coluna E."
su["A2"].font = CINZA

cabecalho(su, 4, ["Item", "Valor", "", "", "Fonte ou motivo"])
nomes = {}


def entrada(linha, rotulo, valor, formato, fonte, chave, destaque=False, nome=None):
    su.cell(row=linha, column=1, value=rotulo).font = PRETO
    c = su.cell(row=linha, column=2, value=valor)
    c.font = AZUL
    c.number_format = formato
    if destaque:
        c.fill = AMARELO
    f = su.cell(row=linha, column=5, value=fonte)
    f.font = PRETO
    f.alignment = QUEBRA
    nomes[chave] = f"Suposições!$B${linha}"
    for col in range(1, 6):
        su.cell(row=linha, column=col).border = LINHA_FINA


linha = 5
su.cell(row=linha, column=1, value="Receita (ADR 0007: 10% com mínimo de R$ 2,00)").font = NEGRITO
linha += 1
entrada(linha, "Valor médio da vaga na rota (R$)", 35.00, REAIS, "Média dos trechos mais frequentes nas entrevistas (R$ 30 a R$ 60). Base para o cálculo da taxa percentual.", "valor_vaga", True); linha += 1
entrada(linha, "Percentual da taxa de reserva (% da vaga)", 0.10, PCT, "ADR 0007: 10% do valor da vaga, somada ao valor e paga pelo passageiro.", "aliquota_taxa"); linha += 1
entrada(linha, "Piso mínimo da taxa de reserva (R$)", 2.00, REAIS, "ADR 0007: mínimo de R$ 2,00 por vaga reservada para cobrir o serviço em caronas baratas ou sem divisão.", "piso_taxa"); linha += 1

su.cell(row=linha, column=1, value="Taxa calculada por vaga reservada (R$)").font = PRETO
c = su.cell(row=linha, column=2, value=f"=MAX({nomes['piso_taxa']},{nomes['valor_vaga']}*{nomes['aliquota_taxa']})")
c.font = NEGRITO
c.number_format = REAIS
c.fill = AMARELO
su.cell(row=linha, column=5, value="Fórmula da ADR 0007: 10% do valor da vaga com piso mínimo de R$ 2,00.").alignment = QUEBRA
nomes["taxa"] = f"Suposições!$B${linha}"
for col in range(1, 6):
    su.cell(row=linha, column=col).border = LINHA_FINA
linha += 1

entrada(linha, "Reservas por passageiro ativo por mês", 4, NUM, "Quem volta a cada 15 dias faz ida e volta: cerca de 4 trechos por mês. Entrega 2: 38% viajam a cada 15 dias.", "reservas_mes", True); linha += 1
entrada(linha, "Taxas devolvidas (motorista cancelou ou removeu)", 0.05, PCT, "Suposição. A taxa volta quando o motorista cancela (Entrega 3, seção 3.3). Medir depois do lançamento.", "devolucao"); linha += 1

linha += 1
su.cell(row=linha, column=1, value="Custos variáveis").font = NEGRITO
linha += 1
entrada(linha, "Tarifa do intermediador de Pix (% da taxa)", 0.0099, PCT, "Mercado Pago, Pix em vendas online: 0,99% (tabela de tarifas em conta PJ, 2026). Comparável a Asaas e Efí.", "intermediador"); linha += 1
entrada(linha, "Imposto sobre a receita (alíquota efetiva)", 0.06, PCT, "Simples Nacional, Anexo III, 1ª faixa (até R$ 180 mil em 12 meses): 6%. Se cair no Anexo V (Fator R abaixo de 28%), 15,5%. Veja a aba Tributação.", "imposto", True); linha += 1

linha += 1
su.cell(row=linha, column=1, value="Custos fixos mensais").font = NEGRITO
linha += 1
entrada(linha, "Servidor (US$ por mês)", 26, DOLAR, "EC2 t4g.small + disco de 20 GB + IP público em São Paulo, cerca de US$ 26/mês (deploy/README.md, preços de out/2026). VPS Hetzner é plano equivalente.", "servidor_usd"); linha += 1
entrada(linha, "Cotação do dólar (R$)", 5.20, NUM_DEC, "Boletim Focus: mediana de R$ 5,20 para o fim de 2026. Conferir a PTAX do Banco Central.", "dolar"); linha += 1
entrada(linha, "Domínio próprio (R$ por ano)", 40, REAIS, "Registro.br para domínio .com.br próprio (cerca de R$ 40/ano = R$ 3,33/mês).", "dominio_ano"); linha += 1
entrada(linha, "Contabilidade (R$ por mês)", 189, REAIS, "Contabilidade digital (Contabilizei/Senhor Contábil) para Simples Nacional sem folha de funcionários (#50).", "contador", True); linha += 1
entrada(linha, "Pró-labore da equipe (R$ por mês)", 0, REAIS, "Suposição: a equipe não se remunera na primeira operação (bootstrap acadêmico). Com pró-labore, a folha conta para o Fator R (aba Tributação).", "prolabore"); linha += 1

linha += 1
su.cell(row=linha, column=1, value="Investimento inicial (uma vez)").font = NEGRITO
linha += 1
entrada(linha, "Abertura da empresa (R$)", 594, REAIS, "Junta Comercial de MG (JUCEMG DAE digital R$ 414) + Certificado Digital e-CNPJ A1 (R$ 180) (#47/#50).", "abertura", True); linha += 1
entrada(linha, "Consulta jurídica sobre a taxa e a fiscalização (R$)", 1200, REAIS, "Orçamento estimado de assessoria jurídica inicial em startups (termos de uso, carona solidária vs transporte e contrato social) (#50).", "juridico", True); linha += 1

linha += 1
su.cell(row=linha, column=1, value="Mercado").font = NEGRITO
linha += 1
entrada(linha, "Estudantes da UFLA de fora de Lavras, até 300 km", 4000, NUM, "Público potencial estimado: UFLA com ~12 mil estudantes, ~65% de fora de Lavras e ~50% no raio de 300 km com retorno quinzenal à cidade natal.", "publico", True); linha += 1

linha += 1
su.cell(row=linha, column=1, value="Cenários (passageiros que reservam ao menos uma vez no mês)").font = NEGRITO
linha += 1
cabecalho(su, linha, ["", "Pessimista", "Base", "Otimista", "Motivo"])
linha += 1
cen_inicio = linha
su.cell(row=linha, column=1, value="Passageiros ativos no mês 1")
for col, v in zip((2, 3, 4), (20, 40, 80)):
    c = su.cell(row=linha, column=col, value=v)
    c.font = AZUL
    c.number_format = NUM
    c.fill = AMARELO
su.cell(row=linha, column=5, value="Suposição. Mês 1 é focado na rota piloto Lavras ⇄ Guapé e primeiras conexões ativadas pelo grupo.").alignment = QUEBRA
linha += 1
su.cell(row=linha, column=1, value="Crescimento mensal de passageiros ativos")
for col, v in zip((2, 3, 4), (0.05, 0.15, 0.25)):
    c = su.cell(row=linha, column=col, value=v)
    c.font = AZUL
    c.number_format = PCT
    c.fill = AMARELO
su.cell(row=linha, column=5, value="Suposição. Cresce com novas rotas do Sul de Minas (Varginha, Três Pontas, Campo Belo, Alfenas) e com boca a boca.").alignment = QUEBRA
linha += 1
cen_fim = linha - 1
linha += 1
su.cell(row=linha, column=1, value="Cenário escolhido (1, 2 ou 3)").font = NEGRITO
c = su.cell(row=linha, column=2, value=2)
c.font = AZUL_NEGRITO
c.fill = AMARELO
su.cell(row=linha, column=5, value="1 = pessimista, 2 = base, 3 = otimista. Muda a aba Primeira operação.")
nomes["cenario"] = f"Suposições!$B${linha}"
linha += 1
su.cell(row=linha, column=1, value="Passageiros no mês 1 (cenário escolhido)")
su.cell(row=linha, column=2, value=f"=INDEX($B${cen_inicio}:$D${cen_inicio},1,{nomes['cenario']})").number_format = NUM
nomes["inicio"] = f"Suposições!$B${linha}"
linha += 1
su.cell(row=linha, column=1, value="Crescimento mensal (cenário escolhido)")
su.cell(row=linha, column=2, value=f"=INDEX($B${cen_inicio + 1}:$D${cen_inicio + 1},1,{nomes['cenario']})").number_format = PCT
nomes["crescimento"] = f"Suposições!$B${linha}"
linha += 2

su.cell(row=linha, column=1, value="Contas derivadas").font = NEGRITO
linha += 1
derivadas = [
    ("Custos fixos por mês (R$)", f"={nomes['servidor_usd']}*{nomes['dolar']}+{nomes['dominio_ano']}/12+{nomes['contador']}+{nomes['prolabore']}", REAIS, "fixos_mes"),
    ("Receita líquida por reserva (R$)", f"={nomes['taxa']}*(1-{nomes['devolucao']})*(1-{nomes['intermediador']}-{nomes['imposto']})", REAIS, "liquida_reserva"),
    ("Receita líquida por passageiro ativo por mês (R$)", f"=B{{prev}}*{nomes['reservas_mes']}", REAIS, "liquida_passageiro"),
    ("Passageiros ativos para empatar os custos fixos", f"=IF(B{{prev}}>0,ROUNDUP(B{{fixos}}/B{{prev}},0),0)", NUM, "equilibrio"),
]
linhas_derivadas = {}
for rotulo, formula, formato, chave in derivadas:
    su.cell(row=linha, column=1, value=rotulo)
    formula = formula.replace("{prev}", str(linha - 1)).replace("{fixos}", str(linhas_derivadas.get("fixos_mes", 0)))
    c = su.cell(row=linha, column=2, value=formula)
    c.number_format = formato
    c.font = NEGRITO if chave == "equilibrio" else PRETO
    linhas_derivadas[chave] = linha
    nomes[chave] = f"Suposições!$B${linha}"
    linha += 1
su.cell(row=linhas_derivadas["equilibrio"], column=5,
        value="Quantos passageiros ativos pagam os custos fixos do mês, sem contar o investimento inicial.").alignment = QUEBRA

# ---------------------------------------------------------------- Cenários
ce = wb.create_sheet("Cenários")
larguras(ce, [46, 16, 16, 16, 50])
ce["A1"] = "Cenários no mês 12"
ce["A1"].font = TITULO
ce["A2"] = "Só fórmulas. Os três cenários lado a lado, com as suposições da aba Suposições."
ce["A2"].font = CINZA
cabecalho(ce, 4, ["", "Pessimista", "Base", "Otimista", "Como é calculado"])
itens = [
    ("Passageiros ativos no mês 1", "=Suposições!{c}{l1}", NUM, "Aba Suposições", True),
    ("Crescimento mensal", "=Suposições!{c}{l2}", PCT, "Aba Suposições", True),
    ("Passageiros ativos no mês 12", "=ROUND({c}5*(1+{c}6)^11,0)", NUM, "Mês 1 × (1 + crescimento)^11", False),
    ("Reservas no mês 12", "={c}7*" + nomes["reservas_mes"], NUM, "Passageiros × reservas por mês", False),
    ("Receita bruta no mês 12 (R$)", "={c}8*" + nomes["taxa"], REAIS, "Reservas × taxa", False),
    ("Taxas devolvidas (R$)", "=-{c}9*" + nomes["devolucao"], REAIS, "Receita × % devolvido", False),
    ("Tarifa do intermediador (R$)", "=-({c}9+{c}10)*" + nomes["intermediador"], REAIS, "Sobre o que foi recebido", False),
    ("Imposto (R$)", "=-({c}9+{c}10)*" + nomes["imposto"], REAIS, "Alíquota efetiva sobre a receita", False),
    ("Custos fixos (R$)", "=-" + nomes["fixos_mes"], REAIS, "Servidor, domínio, contador, pró-labore", False),
    ("Resultado no mês 12 (R$)", "=SUM({c}9:{c}13)", REAIS, "", False),
    ("Receita bruta em 12 meses (R$)", "={c}5*IF({c}6=0,12,((1+{c}6)^12-1)/{c}6)*" + nomes["reservas_mes"] + "*" + nomes["taxa"], REAIS, "Soma aproximada dos 12 meses, sem arredondar passageiros", False),
    ("Fatia do público no mês 12", "=IF(" + nomes["publico"] + ">0,{c}7/" + nomes["publico"] + ",0)", PCT, "Precisa do tamanho do público (Suposições)", False),
]
for i, (rotulo, formula, formato, nota, verde) in enumerate(itens, start=5):
    ce.cell(row=i, column=1, value=rotulo).font = NEGRITO if rotulo.startswith("Resultado") else PRETO
    for col, letra in zip((2, 3, 4), ("B", "C", "D")):
        f = formula.replace("{c}", letra).replace("{l1}", str(cen_inicio)).replace("{l2}", str(cen_inicio + 1))
        c = ce.cell(row=i, column=col, value=f)
        c.number_format = formato
        c.font = VERDE if verde else (NEGRITO if rotulo.startswith("Resultado") else PRETO)
        c.border = LINHA_FINA
    ce.cell(row=i, column=5, value=nota).font = CINZA
ce.cell(row=18, column=1, value="Passageiros ativos para empatar (todos os cenários)").font = NEGRITO
c = ce.cell(row=18, column=2, value="=" + nomes["equilibrio"])
c.font = VERDE
c.number_format = NUM

# ---------------------------------------------------------------- Primeira operação
po = wb.create_sheet("Primeira operação")
larguras(po, [8, 14, 12, 16, 16, 16, 14, 16, 16, 18])
po["A1"] = "Primeira operação: 12 meses na UFLA (cenário escolhido)"
po["A1"].font = TITULO
po["A2"] = '="Cenário: "&CHOOSE(' + nomes["cenario"] + ',"Pessimista","Base","Otimista")&". Mude em Suposições."'
po["A2"].font = CINZA
cabecalho(po, 4, ["Mês", "Passageiros ativos", "Reservas", "Receita bruta (R$)", "Devoluções e intermediador (R$)",
                  "Imposto (R$)", "Custos fixos (R$)", "Resultado do mês (R$)", "Acumulado (R$)", "Empatou os fixos?"])
for m in range(1, 13):
    r = 4 + m
    po.cell(row=r, column=1, value=m).number_format = "0"
    po.cell(row=r, column=2, value=f"=ROUND({nomes['inicio']}*(1+{nomes['crescimento']})^(A{r}-1),0)").number_format = NUM
    po.cell(row=r, column=3, value=f"=B{r}*{nomes['reservas_mes']}").number_format = NUM
    po.cell(row=r, column=4, value=f"=C{r}*{nomes['taxa']}").number_format = REAIS
    po.cell(row=r, column=5, value=f"=-(D{r}*{nomes['devolucao']}+D{r}*(1-{nomes['devolucao']})*{nomes['intermediador']})").number_format = REAIS
    po.cell(row=r, column=6, value=f"=-D{r}*(1-{nomes['devolucao']})*{nomes['imposto']}").number_format = REAIS
    po.cell(row=r, column=7, value=f"=-{nomes['fixos_mes']}").number_format = REAIS
    po.cell(row=r, column=8, value=f"=SUM(D{r}:G{r})").number_format = REAIS
    anterior = f"I{r - 1}" if m > 1 else f"-({nomes['abertura']}+{nomes['juridico']})"
    po.cell(row=r, column=9, value=f"={anterior}+H{r}").number_format = REAIS
    po.cell(row=r, column=10, value=f'=IF(H{r}>=0,"sim","não")')
    for col in range(1, 11):
        po.cell(row=r, column=col).border = LINHA_FINA
        if po.cell(row=r, column=col).font != NEGRITO:
            po.cell(row=r, column=col).font = PRETO
tot = 17
po.cell(row=tot, column=1, value="Total").font = NEGRITO
for col, letra in ((3, "C"), (4, "D"), (5, "E"), (6, "F"), (7, "G"), (8, "H")):
    c = po.cell(row=tot, column=col, value=f"=SUM({letra}5:{letra}16)")
    c.font = NEGRITO
    c.number_format = NUM if letra == "C" else REAIS
po.cell(row=19, column=1, value="Primeiro mês com resultado positivo:").font = NEGRITO
po.cell(row=19, column=5, value='=IFERROR(INDEX(A5:A16,MATCH("sim",J5:J16,0)),"não empata em 12 meses")').font = NEGRITO
po.cell(row=20, column=1, value="O acumulado começa negativo pelo investimento inicial (abertura e consulta jurídica), se ele for preenchido em Suposições.").font = CINZA

# ---------------------------------------------------------------- Tributação
tr = wb.create_sheet("Tributação")
larguras(tr, [34, 18, 18, 18, 60])
tr["A1"] = "Tributação: regimes possíveis"
tr["A1"].font = TITULO
tr["A2"] = "Ponto de partida para a pesquisa tributária da #50. Confirmar tudo com contador e na Receita Federal."
tr["A2"].font = CINZA
cabecalho(tr, 4, ["Regime", "Limite de receita por ano (R$)", "Alíquota usada", "Imposto no 1º ano (R$)", "Observação"])
receita_ano = "'Primeira operação'!$D$17"
regimes = [
    ("MEI", 81000, None, "Limite de R$ 81 mil/ano em 2026. A atividade da plataforma (CNAE 6319-4/00, portais e provedores de conteúdo na internet) é VEDADA ao MEI pela Resolução CGSN nº 140/2018. Não se aplica."),
    ("Simples Nacional, Anexo III", 4800000, 0.06, "1ª faixa (até R$ 180 mil em 12 meses): 6%. Regime recomendado. Vale para serviços de tecnologia/intermediação quando a folha com pró-labore atinge o Fator R de 28% ou conforme classificação contábil."),
    ("Simples Nacional, Anexo V", 4800000, 0.155, "1ª faixa: 15,5%. Aplicável caso a atividade caia no Fator R e a empresa não tenha folha/pró-labore correspondente a pelo menos 28% da receita."),
]
for i, (nome, limite, aliquota, obs) in enumerate(regimes, start=5):
    tr.cell(row=i, column=1, value=nome).font = PRETO
    c = tr.cell(row=i, column=2, value=limite)
    c.font = AZUL
    c.number_format = REAIS_INTEIRO
    c = tr.cell(row=i, column=3, value=aliquota if aliquota is not None else "valor fixo mensal (DAS)")
    c.font = AZUL
    if aliquota is not None:
        c.number_format = PCT
        tr.cell(row=i, column=4, value=f"={receita_ano}*(1-{nomes['devolucao']})*C{i}").number_format = REAIS
    else:
        tr.cell(row=i, column=4, value="não se aplica (vedado)")
    o = tr.cell(row=i, column=5, value=obs)
    o.alignment = QUEBRA
    for col in range(1, 6):
        tr.cell(row=i, column=col).border = LINHA_FINA
    tr.row_dimensions[i].height = 75

tr.cell(row=9, column=1, value="Receita bruta no 1º ano (cenário escolhido)").font = NEGRITO
c = tr.cell(row=9, column=2, value=f"={receita_ano}")
c.font = VERDE
c.number_format = REAIS
tr.cell(row=10, column=1, value="Fator R no 1º ano (folha ÷ receita)").font = NEGRITO
c = tr.cell(row=10, column=2, value=f"=IF(B9>0,{nomes['prolabore']}*12/B9,0)")
c.number_format = PCT
tr.cell(row=10, column=5, value="Com 28% ou mais, a atividade sujeita ao Fator R vai para o Anexo III (6%); abaixo, para o Anexo V (15,5%).").alignment = QUEBRA

tr.cell(row=12, column=1, value="Fontes").font = NEGRITO
fontes = [
    "Limite do MEI em 2026 (R$ 81 mil) e CNAE 6319-4/00 vedado ao MEI: Resolução CGSN nº 140/2018 e Portal do Empreendedor.",
    "Simples Nacional: Lei Complementar 123/2006 (atualizada pelas LCs 147/2014 e 155/2016), Anexos III (6%) e V (15,5%) na 1ª faixa até R$ 180 mil/ano.",
    "Tarifas de Pix PJ e gateway de pagamento: Mercado Pago, Asaas e Efí (0,99% em vendas online no Pix).",
    "Pesquisa de mercado contábil: Contabilizei e Senhor Contábil (planos para empresas de tecnologia/serviços no Simples Nacional sem funcionários a R$ 189/mês).",
    "JUCEMG e Certificado Digital: Tabela de Emolumentos JUCEMG 2026 (DAE digital LTDA R$ 414,00) e Serasa/Certisign (e-CNPJ A1 R$ 180,00).",
]
for i, t in enumerate(fontes, start=13):
    c = tr.cell(row=i, column=1, value=t)
    c.font = CINZA
    tr.merge_cells(start_row=i, start_column=1, end_row=i, end_column=5)

for planilha in wb.worksheets:
    planilha.sheet_view.showGridLines = False
    for row in planilha.iter_rows():
        for c in row:
            if c.font is not None and c.font.name != FONTE:
                c.font = Font(name=FONTE, bold=c.font.bold, italic=c.font.italic, color=c.font.color, size=c.font.size)

wb.calculation = CalcProperties(fullCalcOnLoad=True)
su["B6"].comment = Comment("Valor médio da vaga apurado nas entrevistas da E2. Mude para testar outros trechos.", "Simulação")
wb.save(SAIDA)
print("salvo com sucesso:", SAIDA)
