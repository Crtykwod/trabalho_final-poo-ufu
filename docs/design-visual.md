# Direção visual — "A Crônica da Masmorra"

Conceito: o jogo é apresentado como uma **crônica de aventura escrita por um escriba à luz
de tochas**. A interface é uma masmorra escura e quente (marrom-negro, não preto puro), e o
elemento assinatura é a **Crônica** — uma faixa de pergaminho claro que atravessa a tela de
batalha, onde cada turno é narrado em texto corrido. É nela que o polimorfismo aparece ao
vivo na demonstração: cada classe de herói narra seu ataque de um jeito diferente.

A tela precisa ser legível do fundo de uma sala de aula, num projetor: contraste alto,
tipos grandes, uma única área de atenção por momento.

## Paleta

| Token | Hex | Uso |
|---|---|---|
| `breu` | `#191310` | fundo geral (marrom-negro quente) |
| `pedra` | `#2B2119` | painéis e superfícies elevadas |
| `tocha` | `#D98E32` | acento primário: botões de ação, foco, títulos |
| `pergaminho` | `#EADFC4` | fundo da Crônica; texto principal sobre escuro |
| `tinta` | `#33241B` | texto sobre pergaminho |
| `sangue` | `#A63D33` | HP, dano — e cor de classe do Guerreiro |
| `arcano` | `#4C6FA5` | MP, magia — e cor de classe do Mago |
| `mata` | `#667B44` | cura/XP — e cor de classe do Arqueiro |

Regras: nada de gradientes; nada de cinza-Swing default (todo painel recebe `breu` ou
`pedra`); a cor de classe aparece no card de criação, na moldura do retrato e no nome do
herói — nunca em áreas grandes.

## Tipografia (somente fontes lógicas do Java — sem arquivos externos)

| Papel | Fonte | Uso |
|---|---|---|
| Display | `Serif` bold (→ DejaVu Serif) | títulos de tela em CAIXA-ALTA com tracking largo; nomes de personagens |
| Corpo/UI | `SansSerif` (→ DejaVu Sans) | botões, labels, formulários |
| Crônica | `Serif` itálico | narração dos turnos |
| Números | `Monospaced` bold | dano, HP/MP, atributos — sempre monoespaçado, para alinhar e "pesar" |

Escala: título de tela 36 pt · nome de personagem 22 pt · corpo 15 pt · crônica 16 pt ·
números de barra 14 pt.

## Componentes com pintura própria

- **Barra de vida/mana**: pintada em `paintComponent` — retângulo chanfrado (cantos
  cortados, não arredondados), preenchimento sólido `sangue`/`arcano`, entalhes verticais a
  cada 25% e valor numérico `Monospaced` à direita. Nunca usar `JProgressBar` default.
- **Botão de ação**: fundo `pedra`, borda 1 px `tocha`, texto `pergaminho`; hover inverte
  (fundo `tocha`, texto `breu`). Foco de teclado: borda dupla — acessível e visível no projetor.
- **Retrato**: sem sprites — um sigilo por classe (⚔ 🜂 ➶ desenhados como formas simples)
  dentro de moldura na cor da classe.

## Movimento (contido)

Um único efeito orquestrado: cada entrada da Crônica surge por vez (`javax.swing.Timer`,
~40 ms por caractere na linha do turno) e o número de dano pisca uma vez na barra atingida.
Nada mais se move.

## Telas e navegação (CardLayout em `JFrame` único, 1100×720)

```
MenuPrincipal ─→ CriacaoDePersonagem ─→ Batalha ⇄ Inventario
      │                                    │
      └────────── Continuar (carregar) ────┴─→ FimDeJogo (vitória/derrota) ─→ Menu
```

### 1. Menu principal
```
┌──────────────────────────────────────────────┐
│                                              │
│            A CRÔNICA DA MASMORRA             │  ← Serif 36, tocha, tracking largo
│         um RPG por turnos em Java            │  ← SansSerif 14, pergaminho 60%
│                                              │
│              [ Nova aventura ]               │  ← botões 320×52, empilhados,
│              [ Continuar     ]               │    centro vertical
│              [ Sair          ]               │
│                                              │
└──────────────────────────────────────────────┘
```

### 2. Criação de personagem
```
┌──────────────────────────────────────────────┐
│  ESCOLHA SEU HERÓI                           │
│ ┌─────────┐ ┌─────────┐ ┌─────────┐          │  ← 3 cards de classe, borda na
│ │ ⚔       │ │ 🜂       │ │ ➶       │          │    cor da classe; selecionado
│ │GUERREIRO│ │  MAGO   │ │ARQUEIRO │          │    preenche o cabeçalho
│ │ HP ███  │ │ HP █    │ │ HP ██   │          │  ← atributos comparáveis entre
│ │ MP █    │ │ MP ███  │ │ MP ██   │          │    cards (mostra polimorfismo)
│ │ golpe...│ │ bola de.│ │ flecha..│          │  ← habilidade típica da classe
│ └─────────┘ └─────────┘ └─────────┘          │
│  Nome: [____________]      [ Começar ]       │
└──────────────────────────────────────────────┘
```

### 3. Batalha (tela principal)
```
┌──────────────────────────────────────────────┐
│ ⚔ ALDRIC  nv 3          GOBLIN CHEFE  nv 4   │  ← herói à esq., monstro à dir.
│ HP ▐████████░░▌ 34/40   HP ▐██████████▌ 55   │  ← barras pintadas à mão
│ MP ▐███░░░░░░░▌  6/20                        │
│ ┌──────────────────────────────────────────┐ │
│ │ A CRÔNICA                    (pergaminho)│ │  ← ASSINATURA: faixa clara no
│ │ Aldric desfere um golpe de espada —      │ │    escuro; narração Serif itálico,
│ │ 12 de dano!  O goblin cambaleia…         │ │    dano em `sangue`, magia em
│ │ O Goblin Chefe contra-ataca — 7 de dano. │ │    `arcano`, cura em `mata`
│ └──────────────────────────────────────────┘ │
│ [ Atacar ] [ Habilidade ] [ Item ] [ Fugir ] │  ← barra de ações fixa, 4 botões
└──────────────────────────────────────────────┘
```

### 4. Inventário
```
┌──────────────────────────────────────────────┐
│  INVENTÁRIO DE ALDRIC              🜚 120 de ouro
│ ┌────────────────┐ ┌───────────────────────┐ │
│ │ Espada curta ⚔ │ │  POÇÃO DE VIDA        │ │  ← lista à esq. (JList custom),
│ │ Poção de vida ×3│ │  Restaura 20 HP      │ │    detalhe à dir. com descrição
│ │ Armadura couro │ │                       │ │    e efeito
│ │ …              │ │  [ Usar ] [Descartar] │ │
│ └────────────────┘ └───────────────────────┘ │
│                              [ ← Voltar ]    │
└──────────────────────────────────────────────┘
```

## O risco assumido

Inverter o contraste no coração da tela: uma UI escura com uma faixa de pergaminho clara
no centro. Se a Crônica funcionar, ela é o que a banca vai lembrar; todo o resto fica
quieto e disciplinado para não competir com ela.
