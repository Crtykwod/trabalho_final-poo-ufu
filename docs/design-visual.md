# Direção visual — "A Crônica da Masmorra"

Conceito: o jogo é apresentado como uma **crônica de aventura escrita por um escriba à luz
de tochas**. A interface é uma masmorra escura e quente (marrom-negro, não preto puro), e o
elemento assinatura é a **Crônica** — uma laje de pedra cinza-chumbo gravada que atravessa a
tela de batalha, onde cada turno é narrado em texto claro corrido. É nela que o polimorfismo
aparece ao vivo na demonstração: cada classe de herói narra seu ataque de um jeito diferente.

A tela precisa ser legível do fundo de uma sala de aula, num projetor: contraste alto,
tipos grandes, uma única área de atenção por momento.

## Paleta

| Token | Hex | Uso |
|---|---|---|
| `breu` | `#191310` | fundo geral (marrom-negro quente) |
| `pedra` | `#2B2119` | painéis e superfícies elevadas |
| `chumbo` | `#3F4145` | fundo da Crônica ("pedra"): cinza mais frio que `pedra`, gravado com texto claro |
| `tocha` | `#D98E32` | acento primário: botões de ação, foco, títulos |
| `pergaminho` | `#EADFC4` | texto principal sobre fundo escuro (não é mais fundo da Crônica) |
| `tinta` | `#33241B` | texto sobre pergaminho |
| `sangue` | `#A63D33` | HP, dano — e cor de classe do Guerreiro |
| `arcano` | `#4C6FA5` | MP, magia — e cor de classe do Mago |
| `mata` | `#667B44` | cura/XP — e cor de classe do Arqueiro |

Regras: nada de gradientes; nada de cinza-Swing default (todo painel recebe `breu`, `pedra`
ou `chumbo`); a cor de classe aparece no card de criação, na moldura do retrato e no nome do
herói — nunca em áreas grandes.

## Tipografia (somente fontes lógicas do Java — sem arquivos externos)

| Papel | Fonte | Uso |
|---|---|---|
| Display | `Serif` bold (→ DejaVu Serif) | títulos de tela em CAIXA-ALTA com tracking largo; nomes de personagens |
| Corpo/UI | `SansSerif` (→ DejaVu Sans) | botões, labels, formulários |
| Crônica | `Serif` itálico | narração dos turnos |
| Números | `Monospaced` bold | dano, HP/MP, atributos — sempre monoespaçado, para alinhar e "pesar" |

Escala: título de tela 42 pt · nome de personagem 26 pt · corpo 18 pt · crônica 19 pt ·
números de barra 17 pt.

## Componentes com pintura própria

- **Barra de vida/mana**: pintada em `paintComponent` — retângulo chanfrado (cantos
  cortados, não arredondados), preenchimento sólido `sangue`/`arcano`, entalhes verticais a
  cada 25% e valor numérico `Monospaced` à direita. Nunca usar `JProgressBar` default.
- **Botão de ação**: fundo `pedra`, borda 1 px `tocha`, texto `pergaminho`; hover inverte
  (fundo `tocha`, texto `breu`). Foco de teclado: borda dupla — acessível e visível no projetor.
- **Retrato**: sem sprites — um sigilo por classe (⚔ 🜂 ➶ desenhados como formas simples)
  dentro de moldura na cor da classe.
- **Diálogos** (`rpg.gui.Dialogos`): substituem todo `JOptionPane` do look-and-feel padrão.
  `JDialog` modal com fundo `pedra`, borda 2px `tocha` (`sangue` nos de erro), título em
  `SUBTITULO` `tocha`, mensagem em `CORPO` `pergaminho` com quebra de linha automática;
  centralizados sobre a janela-pai, ESC cancela/fecha, Enter aciona o botão padrão, sem
  ícones do L&F.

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
│            A CRÔNICA DA MASMORRA             │  ← Serif 42, tocha, tracking largo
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

Três colunas (`BorderLayout`: NORTH/WEST/CENTER/EAST/SOUTH), como dois flancos
"space-around" ladeando a Crônica: heróis à esquerda e o slot de inimigos à direita têm
largura fixa (~300px) e distribuem seus painéis com espaço igual acima, entre e abaixo de
cada um; a Crônica no centro herda toda a largura e altura que sobra — de longe a maior
área da tela, como convém ao elemento assinatura.

```
┌──────────────────────────────────────────────┐
│             VEZ DE: ALDRIC (Guerreiro)        │  ← faixa "vez de" no topo
│ ┌────────┐ ┌─────────────────────┐ ┌────────┐ │
│ │⚔ Aldric│ │                     │ │ Goblin │ │  ← heróis (esq.) e slot
│ │HP▐███░▌│ │      A CRÔNICA      │ │ Chefe  │ │    de inimigos (dir.):
│ │        │ │       (chumbo)      │ │HP▐███▌│ │    ~300px cada, cola
│ │🜂 Merlin│ │                     │ │        │ │    vertical acima/
│ │HP▐██░░▌│ │ Aldric desfere um   │ │        │ │    entre/abaixo dos
│ │        │ │ golpe — 12 de dano! │ │        │ │    painéis; a Crônica
│ │➶ Sylvan│ │ O goblin cambaleia… │ │        │ │    no centro domina
│ │HP▐████▌│ │                     │ │        │ │    largura e altura
│ └────────┘ └─────────────────────┘ └────────┘ │
│ [ Atacar ] [ Habilidade ] [ Item ] [ Fugir ]  │  ← barra de ações fixa, 4 botões
└──────────────────────────────────────────────┘
```

O slot de inimigos (`PainelDeInimigos`) é o "slot de interação" da tela: hoje mostra o
único monstro da rodada centralizado verticalmente, mas o desenho já comporta N inimigos —
hordas de níveis futuros da masmorra dividiriam o mesmo espaço em partes iguais — e o slot
pode, no futuro, hospedar outros tipos de painel além de status de inimigo.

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

Fazer da Crônica uma pedra distinta no coração da tela: cinza-chumbo, mais fria que o
marrom-negro ao redor, com o contraste sustentado pelo texto pergaminho gravado nela — não
mais uma faixa clara invertendo o fundo. Se a Crônica funcionar, ela é o que a banca vai
lembrar; todo o resto fica quieto e disciplinado para não competir com ela.
