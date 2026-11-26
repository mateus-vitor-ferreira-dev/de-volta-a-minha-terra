"""Gera os wireframes de baixa fidelidade do fluxo principal (Entrega 3, seção 8).

Uso: python3 gerar-wireframes.py   (só usa a biblioteca padrão)

Grava uma tela por arquivo (01-anunciar.svg … 07-perfil.svg) e a visão geral
fluxo-principal.svg, com as sete telas lado a lado. Os valores nas telas são
marcadores (XX, "Nome do motorista"), não dados reais.
"""

from pathlib import Path
from xml.sax.saxutils import escape

AQUI = Path(__file__).parent

LARGURA, ALTURA = 320, 640
TINTA, APOIO, LINHA, FUNDO, CAMPO, DESTAQUE = "#231a15", "#6b7280", "#c7ccd1", "#ffffff", "#f1f3f5", "#0a5c3c"
FONTE = 'font-family="Inter, Segoe UI, Arial, sans-serif"'

# Marcadores que se repetem em várias telas
VALOR = "R$ XX"
MOTORISTA_E_VAGAS = "Nome do motorista · X vagas"


def texto(x, y, conteudo, tamanho=13, cor=TINTA, peso="normal", ancora="start"):
    return (f'<text x="{x}" y="{y}" {FONTE} font-size="{tamanho}" fill="{cor}" '
            f'font-weight="{peso}" text-anchor="{ancora}">{escape(conteudo)}</text>')


def caixa(x, y, largura, altura, preenchimento=FUNDO, borda=LINHA, raio=6, tracejado=False):
    traco = ' stroke-dasharray="4 3"' if tracejado else ""
    return (f'<rect x="{x}" y="{y}" width="{largura}" height="{altura}" rx="{raio}" '
            f'fill="{preenchimento}" stroke="{borda}"{traco}/>')


def campo(y, rotulo, valor, largura=280, x=20):
    return [texto(x, y, rotulo, 11, APOIO),
            caixa(x, y + 8, largura, 34, CAMPO),
            texto(x + 10, y + 30, valor, 13, APOIO)]


def botao(y, rotulo, primario=True, x=20, largura=280):
    cor_fundo, cor_texto = (DESTAQUE, FUNDO) if primario else (FUNDO, DESTAQUE)
    return [caixa(x, y, largura, 42, cor_fundo, DESTAQUE, 8),
            texto(x + largura / 2, y + 26, rotulo, 14, cor_texto, "bold", "middle")]


def aviso(y, linhas, altura=None):
    altura = altura or 16 + 16 * len(linhas)
    partes = [caixa(20, y, 280, altura, "#fff8e6", "#e0b54a")]
    partes += [texto(32, y + 22 + 16 * i, linha, 11, TINTA) for i, linha in enumerate(linhas)]
    return partes


def cartao_viagem(y, hora, detalhe, destaque_data=None):
    altura = 84 if destaque_data else 62
    partes = [caixa(20, y, 280, altura)]
    if destaque_data:
        partes += [caixa(32, y + 10, 112, 18, "#e6f0eb", DESTAQUE, 9),
                   texto(88, y + 23, destaque_data, 10, DESTAQUE, "bold", "middle")]
        y += 22
    partes += [texto(32, y + 26, hora, 16, TINTA, "bold"),
               texto(288, y + 26, VALOR, 14, TINTA, "bold", "end"),
               texto(32, y + 46, detalhe, 11, APOIO)]
    return partes


def avatar(x, y, raio=22):
    return [f'<circle cx="{x}" cy="{y}" r="{raio}" fill="{CAMPO}" stroke="{LINHA}"/>',
            f'<circle cx="{x}" cy="{y - raio / 4}" r="{raio / 3}" fill="{LINHA}"/>']


def tela(titulo, corpo, voltar=True):
    cabecalho = [caixa(0, 0, LARGURA, 56, FUNDO, LINHA, 0),
                 texto(LARGURA / 2, 34, titulo, 15, TINTA, "bold", "middle")]
    if voltar:
        cabecalho.append(texto(18, 35, "‹", 22, APOIO))
    moldura = [caixa(0.5, 0.5, LARGURA - 1, ALTURA - 1, FUNDO, TINTA, 18)]
    return moldura + cabecalho + corpo


def svg(partes, largura=LARGURA, altura=ALTURA):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{largura}" height="{altura}" '
            f'viewBox="0 0 {largura} {altura}">\n' + "\n".join(partes) + "\n</svg>\n")


TELAS = {
    "01-anunciar": ("1. Anunciar viagem", "RF03", tela("Anunciar viagem", [
        *campo(80, "Saindo de", "Lavras (MG)"),
        *campo(138, "Indo para", "Cidade de destino"),
        *campo(196, "Data", "dd/mm", 132), *campo(196, "Hora", "hh:mm", 132, 168),
        *campo(254, "Vagas", "X", 132),
        texto(20, 322, "Divisão de custos?", 11, APOIO),
        caixa(20, 330, 132, 34, CAMPO), caixa(22, 332, 64, 30, DESTAQUE, DESTAQUE, 5),
        texto(54, 352, "Sim", 12, FUNDO, "bold", "middle"), texto(119, 352, "Não", 12, APOIO, "normal", "middle"),
        *campo(386, "Valor por passageiro", VALOR),
        *aviso(446, ["A carona serve só para dividir custos", "(combustível e pedágio), sem lucro."]),
        *botao(560, "Publicar viagem"),
    ])),
    "02-publicada": ("2. Viagem publicada", "RF18", tela("Viagem publicada", [
        f'<circle cx="160" cy="118" r="28" fill="#e6f0eb" stroke="{DESTAQUE}"/>',
        texto(160, 127, "✓", 26, DESTAQUE, "bold", "middle"),
        texto(160, 178, "Sua viagem está no ar", 16, TINTA, "bold", "middle"),
        caixa(20, 200, 280, 96),
        texto(32, 226, "Lavras → Cidade de destino", 14, TINTA, "bold"),
        texto(32, 248, "Sexta, dd/mm · hh:mm", 12, APOIO),
        texto(32, 268, "X vagas · R$ XX por pessoa", 12, APOIO),
        texto(20, 330, "Mande no grupo de carona:", 12, APOIO),
        caixa(20, 340, 280, 112, CAMPO, LINHA, 6, tracejado=True),
        texto(32, 364, "Prévia da mensagem", 11, APOIO, "bold"),
        texto(32, 386, "Vou para [destino] na sexta, hh:mm.", 11, APOIO),
        texto(32, 404, "X vagas, R$ XX. Reserve pelo link:", 11, APOIO),
        texto(32, 422, "devolta.../viagens/123", 11, DESTAQUE),
        *botao(480, "Compartilhar no WhatsApp"),
        *botao(534, "Ver minhas viagens", primario=False),
    ], voltar=False)),
    "03-buscar": ("3. Buscar", "RF05", tela("Buscar carona", [
        texto(20, 92, "Para onde você vai?", 18, TINTA, "bold"),
        *campo(116, "Saindo de", "Lavras (MG)"),
        texto(160, 182, "⇅", 16, APOIO, "normal", "middle"),
        *campo(194, "Indo para", "Cidade de destino"),
        *campo(256, "Quando", "Sexta, dd/mm"),
        *botao(324, "Buscar"),
        texto(20, 410, "Buscas recentes", 11, APOIO),
        caixa(20, 420, 280, 40), texto(32, 445, "Lavras → Cidade · sexta", 12, APOIO),
    ], voltar=False)),
    "04-resultados": ("4. Resultados", "RF05", tela("Lavras → Destino", [
        texto(20, 84, "Sexta, dd/mm", 12, APOIO),
        *aviso(96, ["Nenhuma viagem na sexta.", "Veja as datas próximas na mesma rota:"]),
        *cartao_viagem(160, "hh:mm", MOTORISTA_E_VAGAS, "QUINTA, dd/mm"),
        *cartao_viagem(256, "hh:mm", MOTORISTA_E_VAGAS, "SÁBADO, dd/mm"),
        *cartao_viagem(352, "hh:mm", MOTORISTA_E_VAGAS, "DOMINGO, dd/mm"),
        texto(160, 470, "Com viagem no dia, a lista aparece", 11, APOIO, "normal", "middle"),
        texto(160, 486, "direto, ordenada por horário.", 11, APOIO, "normal", "middle"),
        *botao(560, "Mudar a busca", primario=False),
    ])),
    "05-detalhes": ("5. Detalhes da viagem", "RF06", tela("Detalhes", [
        texto(20, 92, "Lavras → Cidade de destino", 17, TINTA, "bold"),
        texto(20, 114, "Sexta, dd/mm · saída hh:mm", 13, APOIO),
        caixa(20, 132, 280, 84),
        *avatar(56, 174),
        texto(90, 164, "Nome do motorista", 14, TINTA, "bold"),
        texto(90, 184, "Curso", 12, APOIO),
        texto(90, 202, "De: cidade natal", 12, APOIO),
        caixa(20, 232, 134, 64, CAMPO), texto(87, 258, "Vagas livres", 11, APOIO, "normal", "middle"),
        texto(87, 282, "X de Y", 16, TINTA, "bold", "middle"),
        caixa(166, 232, 134, 64, CAMPO), texto(233, 258, "Por pessoa", 11, APOIO, "normal", "middle"),
        texto(233, 282, VALOR, 16, TINTA, "bold", "middle"),
        *campo(318, "Quantas vagas?", "1", 132),
        texto(20, 400, "WhatsApp e Pix do motorista aparecem", 11, APOIO),
        texto(20, 416, "depois da reserva.", 11, APOIO),
        *botao(560, "Reservar vaga"),
    ])),
    "06-reserva": ("6. Reserva confirmada", "RF07 · RF08", tela("Reserva confirmada", [
        f'<circle cx="160" cy="110" r="28" fill="#e6f0eb" stroke="{DESTAQUE}"/>',
        texto(160, 119, "✓", 26, DESTAQUE, "bold", "middle"),
        texto(160, 168, "Sua vaga está garantida", 16, TINTA, "bold", "middle"),
        texto(160, 188, "Lavras → Destino · sexta, hh:mm", 12, APOIO, "normal", "middle"),
        caixa(20, 210, 280, 70, CAMPO),
        texto(32, 236, "Valor a pagar ao motorista", 11, APOIO),
        texto(32, 264, VALOR, 22, TINTA, "bold"),
        texto(20, 310, "Chave Pix", 11, APOIO),
        caixa(20, 316, 196, 38, CAMPO), texto(30, 340, "chave-pix-do-motorista", 12, APOIO),
        caixa(224, 316, 76, 38, FUNDO, DESTAQUE), texto(262, 340, "Copiar", 12, DESTAQUE, "bold", "middle"),
        *aviso(376, ["Combine o ponto de encontro e o", "pagamento direto com o motorista."]),
        *botao(500, "Chamar no WhatsApp"),
        *botao(554, "Voltar para o início", primario=False),
    ], voltar=False)),
    "07-perfil": ("7. Perfil", "RF02", tela("Meu perfil", [
        *avatar(160, 104, 32),
        texto(160, 158, "Trocar foto", 11, DESTAQUE, "normal", "middle"),
        *campo(176, "Nome", "Seu nome"),
        *campo(234, "WhatsApp", "(DD) 9XXXX-XXXX"),
        *campo(292, "Curso", "Ex.: Engenharia Ambiental"),
        *campo(350, "Cidade natal", "Sua cidade"),
        texto(20, 420, "Para quem dá carona", 12, TINTA, "bold"),
        *campo(442, "Chave Pix", "CPF, e-mail, telefone ou aleatória"),
        texto(20, 510, "Curso e cidade aparecem para quem vê", 11, APOIO),
        texto(20, 526, "as suas viagens.", 11, APOIO),
        *botao(560, "Salvar"),
    ])),
}


def visao_geral():
    escala, espaco, margem = 0.5, 40, 24
    largura_tela, altura_tela = LARGURA * escala, ALTURA * escala
    colunas = 4
    largura = margem * 2 + colunas * largura_tela + (colunas - 1) * espaco
    altura = margem * 2 + 2 * (altura_tela + 44) + 30
    partes = [f'<rect width="{largura}" height="{altura}" fill="{FUNDO}"/>']
    for indice, (nome, (titulo, requisito, conteudo)) in enumerate(TELAS.items()):
        linha, coluna = divmod(indice, colunas)
        x = margem + coluna * (largura_tela + espaco)
        y = margem + linha * (altura_tela + 74)
        partes.extend([
            texto(x, y + 12, titulo, 13, TINTA, "bold"),
            texto(x, y + 28, requisito, 11, APOIO),
            f'<g transform="translate({x},{y + 38}) scale({escala})">' + "".join(conteudo) + "</g>",
        ])
        if indice < len(TELAS) - 1 and coluna < colunas - 1:
            seta_x, seta_y = x + largura_tela + 8, y + 38 + altura_tela / 2
            partes.append(f'<path d="M{seta_x} {seta_y} h{espaco - 16}" stroke="{APOIO}" stroke-width="1.5" '
                          f'marker-end="url(#seta)"/>')
    partes.insert(0, '<defs><marker id="seta" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" '
                     f'markerHeight="7" orient="auto"><path d="M0 0L10 5L0 10z" fill="{APOIO}"/></marker></defs>')
    return svg(partes, largura, altura)


for nome, (_, _, conteudo) in TELAS.items():
    (AQUI / f"{nome}.svg").write_text(svg(conteudo), encoding="utf-8")
(AQUI / "fluxo-principal.svg").write_text(visao_geral(), encoding="utf-8")
print(f"{len(TELAS)} telas e a visão geral gravadas em {AQUI}")
