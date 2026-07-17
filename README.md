# Jogo de RPG — Projeto Final de POO

Jogo de RPG por turnos desenvolvido como projeto final da disciplina de Programação
Orientada a Objetos, em Java 17 com interface gráfica Swing e sem dependências externas.

O jogador cria um herói (Guerreiro, Mago ou Arqueiro), gerencia inventário e itens,
enfrenta monstros em batalhas por turnos e pode salvar e carregar o progresso.

## Requisitos

- JDK 17 ou superior

## Como executar

```bash
./scripts/executar.sh
```

Ou manualmente:

```bash
javac -d out $(find src -name "*.java")
java -cp out rpg.Principal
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
| Herança | hierarquia de personagens e de itens |
| Classe abstrata e polimorfismo | ações de combate e uso de itens |
| Interface | contratos de combate e persistência |
| Composição | herói é composto pelo seu inventário |
| Agregação | batalha agrega herói e monstro |
| Exceções customizadas | regras de jogo violadas (ex.: mana insuficiente) |
| Persistência | salvar/carregar heróis em arquivo |

*(Tabela detalhada com classes e linhas no relatório em `docs/`.)*
