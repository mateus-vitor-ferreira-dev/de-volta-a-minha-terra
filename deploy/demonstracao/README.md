# Dados de demonstração para o vídeo do pitch

Pessoas, cursos e viagens **fictícios**, criados em produção só durante a gravação e apagados logo depois. Eles **não** são uso real nem evidência de validação: no vídeo e no relatório, apresente-os como demonstração. As evidências do trabalho são as entrevistas e os testes com pessoas reais (`trabalho-pratico/pesquisa/` e `trabalho-pratico/entrega-04/`).

## Como usar

```bash
deploy/demonstracao/semear.sh   # cria (ou recria) tudo
# ... grava o vídeo ...
deploy/demonstracao/apagar.sh   # apaga tudo; deve terminar com "Contas de demonstração restantes: 0"
```

Precisa de SSH no VPS (`root@49.12.249.23`) e de `python3` com o módulo `bcrypt`. A senha das contas é gerada na primeira vez e fica só em `deploy/demonstracao/.senha-da-demonstracao`, fora do Git.

**Rode o `apagar.sh` assim que a gravação terminar.** Enquanto os dados existem, qualquer pessoa que buscar Lavras → Guapé vê as viagens de demonstração. Os e-mails que o app tenta mandar para as contas `@demo.devolta.invalid` voltam como não entregues para a conta que envia os avisos.

## O que é criado

As datas partem do dia em que o script roda: a "sexta" é a próxima sexta-feira, e as viagens se repetem nas duas semanas seguintes.

| Conta | Papel | De → estuda em | Selo UFLA |
|---|---|---|:-:|
| `ana@demo.devolta.invalid` · Ana Clara Ribeiro | motorista | Guapé → Lavras | ✓ |
| `bruno@…` · Bruno Teixeira | motorista | Campo Belo → Lavras | |
| `carla@…` · Carla Mendes | motorista | Perdões → Lavras | ✓ |
| `diego@…` · Diego Andrade | motorista | Boa Esperança → Lavras | |
| `fernanda@…` · Fernanda Lopes | motorista | Varginha → Lavras | ✓ |
| `gustavo@…` · Gustavo Pereira | motorista | Belo Horizonte → Lavras | ✓ |
| `helena@…` · Helena Souza | passageira | Guapé → Lavras | ✓ |
| `igor@…` · Igor Martins | passageiro | Guapé → Lavras | |
| `julia@…` · Júlia Castro | passageira | Campo Belo → Lavras | ✓ |
| `lucas@…` · Lucas Prado | passageiro | Perdões → Lavras | |
| `marina@…` · Marina Alves | passageira | Varginha → Lavras | |
| `pedro@…` · Pedro Henrique Lima | passageiro | Formiga → Lavras | ✓ |

| Viagem | Quando | Valor | Ocupação |
|---|---|---|---|
| Lavras → Guapé, Ana (**semanal**, vaga cativa do Igor) | sexta 17:30, 4 semanas | R$ 30,00 | 1 de 3 |
| Lavras → Guapé, Diego | sexta 19:00, 3 semanas | R$ 28,00 | 3 de 4 (última vaga) |
| Guapé → Lavras, Ana | domingo 16:00, 3 semanas | R$ 30,00 | 1 de 3 |
| Lavras → Campo Belo, Bruno | sexta 18:00, 3 semanas | R$ 25,00 | 1 de 4 |
| Lavras → Perdões, Carla | sábado 08:00, 3 semanas | gratuita | 1 de 3 |
| Lavras → Varginha, Fernanda | sexta 17:00, 3 semanas | R$ 35,00 | 1 de 3 |
| Lavras ⇄ Belo Horizonte, Gustavo | sexta 14:00 e domingo 18:00, 3 semanas | R$ 60,00 | vazia |
| Lavras → Formiga, Bruno | primeiro sábado 09:00 | R$ 40,00 | 1 de 3, mais uma reserva cancelada |
| Lavras → Nepomuceno, Diego | primeiro sábado 10:00 | gratuita | vazia |

Os WhatsApp ficam na faixa de teste `(35) 90000-00xx` e as chaves Pix são os próprios e-mails de demonstração.

## Roteiro da demonstração (3 a 4 minutos do vídeo)

Grave no celular ou com a janela do navegador estreita (cerca de 400 px), porque o app é pensado para o celular. Use duas janelas: uma com a **Helena** (passageira) e outra, anônima, com a **Ana** (motorista).

1. **Início da Helena.** A "Minha rota" já mostra as caronas Lavras ⇄ Guapé nos dois sentidos, sem precisar buscar.
2. **Busca.** Lavras → Guapé na sexta: as viagens da Ana (17:30) e do Diego (19:00, última vaga), com curso, cidade natal e selo da UFLA de cada motorista.
3. **Datas próximas.** Busque na quinta: o app avisa que não há viagem no dia e mostra as de sexta.
4. **Detalhes.** Abra a viagem da Ana: ponto de encontro, vagas, valor. WhatsApp e Pix ainda escondidos.
5. **Reserva.** Reserve 1 vaga: a confirmação mostra o valor, a chave Pix com botão de copiar e o botão do WhatsApp da Ana.
6. **Lado da motorista.** Na janela da Ana, abra Minhas viagens: a recorrência semanal, as próximas saídas e a viagem com 2 de 3 vagas, a Helena entre os passageiros, com o botão do WhatsApp.
7. **Anunciar.** Ainda como Ana, anuncie uma viagem nova, use a calculadora do valor justo e mostre a mensagem pronta para o grupo do WhatsApp.
8. **Fechamento.** Volte para a Helena e mostre Minhas reservas.

Depois da gravação: `deploy/demonstracao/apagar.sh`.
