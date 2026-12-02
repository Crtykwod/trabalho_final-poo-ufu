# A Crônica da Masmorra

RPG por turnos para desktop, em Java 17 com interface Swing e sem dependências externas.

O jogo nasceu no **projeto final de Programação Orientada a Objetos (POO)** e foi evoluído no
**trabalho final de Processo de Desenvolvimento de Software (PDS)**, com Scrum em 4 sprints e
gestão no Jira.

## Trabalho de PDS · Grupo 5

- **Relatório:** [Wiki do projeto](https://github.com/Crtykwod/trabalho_final-poo-ufu/wiki)
- **Resumo do processo:** [docs/pds](docs/pds/README.md) (equipe, sprints, histórias e requisitos do enunciado)
- **Gestão:** Jira, projeto *Grupo 5* (chave `SCRUM`)

## O jogo

O jogador monta um grupo de três heróis (Guerreiro, Mago e Arqueiro), gerencia o
inventário compartilhado e desce a masmorra numa sequência de batalhas por turnos —
Goblin, Esqueleto, Golem e o chefe Dragão Ancestral. O progresso é salvo automaticamente em
arquivo texto legível e pode ser carregado a qualquer momento.

Documentos do jogo: [arquitetura](docs/arquitetura.md) ·
[direção visual](docs/design-visual.md) · [índice de docs](docs/README.md)

## Requisitos

- JDK 17 ou superior

## Como executar

```bash
./scripts/compilar.sh
./scripts/executar.sh
```

O `executar` só compila sozinho quando a pasta `out/` não existe. Depois de um `git pull`,
rode o `compilar` de novo.

Adicione `--demo` para fixar a semente de aleatoriedade (rolagens reprodutíveis, útil em
apresentação): `./scripts/executar.sh --demo`. No Windows, use `scripts\compilar.bat` e `scripts\executar.bat`.

Ou manualmente:

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out rpg.app.Principal
```

## Estrutura do projeto

```
src/        código-fonte Java (pacote raiz: rpg)
docs/       documentação (índice em docs/README.md)
  pds/      trabalho de PDS: resumo do processo e enunciado
  poo/      projeto de POO: enunciado, barema, relatório e apresentação
scripts/    scripts de compilação e execução
```

## Conceitos de POO aplicados (projeto de POO)

| Conceito | Onde aparece |
|---|---|
| Herança | três hierarquias: personagens, itens e exceções |
| Classe abstrata e polimorfismo | `atacar()` com 6 implementações distintas, narradas na Crônica |
| Interface | `Usavel` (consumíveis) e `RepositorioDeGrupos` (persistência) |
| Composição | o grupo cria seu inventário; a batalha cria sua crônica |
| Agregação | inventário agrega itens (loot); batalha agrega grupo e monstro |
| Exceções customizadas | hierarquia própria com base `JogoException` (6 exceções) |
| Persistência | save em texto legível `chave=valor` com parser próprio |

*(Tabela detalhada com classes e linhas no [relatório de POO](docs/poo/relatorio/relatorio.md).)*
