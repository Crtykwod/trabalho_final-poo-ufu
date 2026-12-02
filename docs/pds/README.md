# Trabalho final de PDS · Grupo 5

Processo de Desenvolvimento de Software · Profa. Fabíola S. F. Pereira · Bacharelado em Sistemas de Informação

Este é o resumo do trabalho. O relatório completo está na **[Wiki do projeto](https://github.com/Crtykwod/trabalho_final-poo-ufu/wiki)**, que segue o roteiro do [enunciado](enunciado/%5BPDS%5D-Trabalho-Final.pdf):
[Home](https://github.com/Crtykwod/trabalho_final-poo-ufu/wiki) ·
[Requisitos](https://github.com/Crtykwod/trabalho_final-poo-ufu/wiki/Requisitos) ·
[Gestão do Projeto](https://github.com/Crtykwod/trabalho_final-poo-ufu/wiki/Gest%C3%A3o-do-Projeto) ·
[Análise e Projeto](https://github.com/Crtykwod/trabalho_final-poo-ufu/wiki/An%C3%A1lise-e-Projeto) ·
[Conclusão](https://github.com/Crtykwod/trabalho_final-poo-ufu/wiki/Conclus%C3%A3o)

## O que foi feito

Aplicamos Scrum sobre A Crônica da Masmorra, o jogo que fizemos no projeto final de POO ([docs/poo](../poo/)). Em 4 sprints, o jogo ganhou 8 funcionalidades novas. Todas foram planejadas, estimadas e acompanhadas no Jira, no projeto *Grupo 5* (chave `SCRUM`).

## Equipe

| Integrante | Papel |
|---|---|
| Victor Valle | Product Owner |
| Carlos Samuel | Desenvolvedor e Scrum Master |
| João Lucas | Tech lead |

## Sprints e histórias

| Sprint | Planejada | Histórias | Pontos |
|:-:|---|---|:-:|
| 1 | 28/10 – 02/11 | SCRUM-5 · Preparação do projeto: repositório, tecnologias e backlog | 13 |
| 2 | 04/11 – 11/11 | SCRUM-10 · Novo monstro, o Esqueleto<br>SCRUM-14 · Confirmação antes de sair | 8 |
| 3 | 14/11 – 22/11 | SCRUM-11 · Poção de Cura Maior<br>SCRUM-12 · Espada de Fogo<br>SCRUM-13 · Botão Ajuda | 17 |
| 4 | 25/11 – 29/11 | SCRUM-15 · Ordenar crônicas por rodadas<br>SCRUM-16 · Totais nas crônicas passadas<br>SCRUM-17 · Resumo no fim da batalha | 16 |
| **Total** | | **9 histórias, 9 entregues** | **54** |

As histórias foram quebradas em 32 tarefas, todas concluídas. Cada tarefa tem pontos e tempo estimado, na convenção 1 ponto = 1 hora. As datas reais, o burndown e os transbordos estão em [Gestão do Projeto](https://github.com/Crtykwod/trabalho_final-poo-ufu/wiki/Gest%C3%A3o-do-Projeto).

## Do Jira ao código

Cada história de produto teve um branch próprio, que entrou na `main` com um merge `--no-ff`. Assim o histórico mostra uma entrega por história (`git log --merges`):

| História | Merge na `main` |
|---|---|
| SCRUM-14 · Confirmação antes de sair | [8fb372b](https://github.com/Crtykwod/trabalho_final-poo-ufu/commit/8fb372b) |
| SCRUM-10 · Esqueleto | [2910190](https://github.com/Crtykwod/trabalho_final-poo-ufu/commit/2910190) |
| SCRUM-11 · Poção de Cura Maior | [77b4d12](https://github.com/Crtykwod/trabalho_final-poo-ufu/commit/77b4d12) |
| SCRUM-12 · Espada de Fogo | [15c4601](https://github.com/Crtykwod/trabalho_final-poo-ufu/commit/15c4601) |
| SCRUM-13 · Botão Ajuda | [6f2c37e](https://github.com/Crtykwod/trabalho_final-poo-ufu/commit/6f2c37e) |
| SCRUM-15 · Ordenar por rodadas | [5f7939b](https://github.com/Crtykwod/trabalho_final-poo-ufu/commit/5f7939b) |
| SCRUM-16 · Totais | [0d8de5b](https://github.com/Crtykwod/trabalho_final-poo-ufu/commit/0d8de5b) |
| SCRUM-17 · Resumo da batalha | [f278ed1](https://github.com/Crtykwod/trabalho_final-poo-ufu/commit/f278ed1), com a correção [7286419](https://github.com/Crtykwod/trabalho_final-poo-ufu/commit/7286419) |

A SCRUM-5 foi de preparação (repositório, tecnologias e backlog), por isso não tem merge de código.

## Requisitos obrigatórios do enunciado

| Requisito | Onde está |
|---|---|
| Interface gráfica | Swing, no pacote `rpg.gui` |
| Backend orientado a objetos | pacotes `rpg.modelo`, `rpg.servico`, `rpg.persistencia` e `rpg.controlador` |
| Tema fora da lista proibida | RPG por turnos |
| Um único repositório no GitHub | este: código, documentos e Wiki |
| Gestão no Jira | projeto *Grupo 5*, chave `SCRUM` |
| No mínimo 8 histórias no backlog | 9 histórias (SCRUM-5 e SCRUM-10 a 17) |
| Toda história quebrada em tarefas | 32 tarefas |
| 4 sprints cadastradas e atualizadas | Sprints 1 a 4, todas fechadas no Jira |
| Scrum board atualizado | todas as histórias e tarefas em "Concluído" |
| Relatório na Wiki | [Wiki do projeto](https://github.com/Crtykwod/trabalho_final-poo-ufu/wiki) |

## Como rodar

```bash
./scripts/compilar.sh
./scripts/executar.sh --demo
```

No Windows: `scripts\compilar.bat` e depois `scripts\executar.bat --demo`. O `--demo` fixa a semente das rolagens, então as batalhas se repetem iguais.
