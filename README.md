# A Crônica da Masmorra — Projeto Final de POO

Jogo de RPG por turnos desenvolvido como projeto final da disciplina de Programação
Orientada a Objetos, em Java 17 com interface gráfica Swing e sem dependências externas.

O jogador monta um grupo de três heróis (Guerreiro, Mago e Arqueiro), gerencia o
inventário compartilhado e desce a masmorra numa sequência de batalhas por turnos —
Goblin, Esqueleto, Golem e o chefe Dragão Ancestral. O progresso é salvo automaticamente em
arquivo texto legível e pode ser carregado a qualquer momento.

Documentos de projeto: [arquitetura](docs/arquitetura.md) ·
[direção visual](docs/design-visual.md)

## Requisitos

- JDK 17 ou superior

## Como executar

```bash
./scripts/executar.sh
```

Adicione `--demo` para fixar a semente de aleatoriedade (rolagens reprodutíveis, útil em
apresentação): `./scripts/executar.sh --demo`. No Windows, use `scripts\executar.bat`.

Ou manualmente:

```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out rpg.app.Principal
```

## Estrutura do projeto

```
src/        código-fonte Java (pacote raiz: rpg)
docs/       enunciado, barema, diagrama UML e relatório
scripts/    scripts de compilação e execução
```

## Conceitos de POO aplicados

| Conceito | Onde aparece |
|---|---|
| Herança | três hierarquias: personagens, itens e exceções |
| Classe abstrata e polimorfismo | `atacar()` com 6 implementações distintas, narradas na Crônica |
| Interface | `Usavel` (consumíveis) e `RepositorioDeGrupos` (persistência) |
| Composição | o grupo cria seu inventário; a batalha cria sua crônica |
| Agregação | inventário agrega itens (loot); batalha agrega grupo e monstro |
| Exceções customizadas | hierarquia própria com base `JogoException` (6 exceções) |
| Persistência | save em texto legível `chave=valor` com parser próprio |

*(Tabela detalhada com classes e linhas no relatório em `docs/`.)*
