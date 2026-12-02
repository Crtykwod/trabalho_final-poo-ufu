# Arquitetura — A Crônica da Masmorra

> Contrato de arquitetura do projeto final de POO, atualizado no PDS junto com o código
> (SCRUM-10, 11 e 13). Java 17 + Swing, sem dependências
> externas (só o JDK). Código de domínio em português, **sem acentos em identificadores**
> (acentos apenas em Strings exibidas na GUI e nos documentos). Este documento foi
> produzido por um painel de design (3 propostas independentes julgadas contra o barema)
> e revisado por um conselho de decisão; as escolhas abaixo estão **congeladas** — toda
> ideia extra vai para "trabalhos futuros" no relatório.

---

## 1. Visão geral do jogo

**A Crônica da Masmorra** é um RPG por turnos em que o jogador monta um **grupo de três
heróis** — um **Guerreiro**, um **Mago** e um **Arqueiro**, nomeados por ele — e desce a
masmorra numa sequência linear de batalhas contra monstros de dificuldade crescente
(**Goblin** → **Esqueleto** → **Golem** → **Dragão Ancestral**, o chefe). Entre batalhas, o jogador
gerencia o inventário compartilhado do grupo (armas equipáveis e poções consumíveis).
O progresso é **salvo automaticamente** em arquivo texto legível: fechando e reabrindo o
jogo, o grupo volta com níveis, experiência e inventário intactos. Não há mapa, loja nem
exploração — decisão de escopo deliberada: nada disso vale ponto no barema.

A batalha é narrada na **Crônica**, o log narrativo central da tela de batalha (ver
`docs/design-visual.md`): é ali que o polimorfismo aparece ao vivo — numa mesma rodada, a
mesma chamada `atacar()` produz um golpe de espada, uma bola de fogo e uma flecha certeira.

### Arquitetura MVC em camadas

- **Modelo** (`rpg.modelo.*`) — entidades de domínio puras, sem Swing e sem I/O. Duas
  hierarquias de herança (personagens e itens) + a hierarquia de exceções.
- **Serviço** (`rpg.servico`) — regras de batalha, criação do grupo, geração de monstros.
  Não conhece Swing nem arquivos.
- **Persistência** (`rpg.persistencia`) — atrás da interface `RepositorioDeGrupos`;
  formato texto próprio `chave=valor` + histórico de batalhas em texto.
- **Controlador** (`rpg.controlador`) — fachada única entre GUI e serviços, dona do
  estado da sessão. Pacote próprio: o C do MVC não mora na view. Não importa Swing e não
  trata exceções — **propaga** `JogoException` às telas.
- **GUI** (`rpg.gui`) — telas Swing em `CardLayout`. Nenhuma regra de negócio em
  listener; toda chamada ao controlador é envolvida em `try/catch` com `JOptionPane`.

### Decisões congeladas (com justificativa de arguição)

1. **Persistência em texto próprio `chave=valor`, não serialização binária** *(veredito
   unânime do conselho)*. Um parser escrito à mão é 100% explicável na arguição, rende
   `ArquivoCorrompidoException` de graça e vira momento de demo: abrir o save no editor.
   `Serializable`/`serialVersionUID` é caixa-preta que o grupo não escreveu.
2. **Grupo de 3 heróis, um de cada classe** *(conselho, 4×1)*. É o polimorfismo visível
   na tela: três `atacar()` diferentes na mesma rodada. Degradação pré-acordada: se o
   motor de jogo não estiver rodando em console até o marco da manhã, vira herói único
   sem cerimônia (a `Batalha` usa lista de heróis — grupo de 1 é o mesmo código).
3. **Inventário compartilhado do grupo** (composição `GrupoDeHerois` ◆ `Inventario`,
   criado no construtor), 8 slots. Uma única tela de inventário; sem ambiguidade de UML.
4. **Semântica de equipar:** equipar uma `Arma` remove-a do inventário e a coloca no
   campo `armaEquipada` do herói (0..1, fora dos slots). Trocar de arma devolve a antiga
   ao inventário — como a nova sai primeiro, o espaço liberado garante a troca sem falha.
   O gatilho demonstrável de `InventarioCheioException` é o loot de batalha com o
   inventário lotado.
5. **Bônus de arma lido no momento do ataque** (`forca + arma.getBonusDeDano()`), nunca
   "aplicado/removido" em atributo — elimina o bug clássico de bônus duplicado.
6. **Turnos 100% síncronos no EDT.** Sem `Thread.sleep`, sem threads de jogo. O único
   `javax.swing.Timer` permitido é o efeito visual de texto da Crônica (camada 2 do
   visual, desligável por uma linha).
7. **Exceção não é controle de fluxo:** Poção de Mana em quem não tem mana devolve
   "sem efeito" (mensagem); Guerreiro sem vigor dá golpe normal com aviso na Crônica;
   já Cura Arcana sem mana **lança** `ManaInsuficienteException` (situação excepcional,
   turno preservado). O contraste é deliberado e será explicado no relatório.
8. **Ponto de entrada explícito:** `rpg.app.Principal` monta as dependências e abre a
   janela via `SwingUtilities.invokeLater`. Argumento `--demo` fixa a semente de `Sorte`
   — demo sem azar de rolagens.
9. **Salvamento automático** na criação do grupo e ao fim de cada batalha, com a linha
   "Progresso salvo" na Crônica — a demo nunca depende de alguém clicar em Salvar.
10. **Build por scripts** (`scripts/compilar.sh|.bat`, `scripts/executar.sh|.bat`), sem
    Maven — roda em qualquer máquina de laboratório com JDK 17+.
11. **Visual em duas camadas degradáveis** (`docs/design-visual.md`): o jogo inteiro
    funciona com Swing default; o "pincel" entra depois, nesta ordem de valor —
    (a) Crônica em pergaminho (`JTextPane`/`StyledDocument`), (b) barras de vida/mana
    pintadas em `paintComponent`, (c) hover invertido nos botões. Máximo 3 componentes
    custom, cada um reversível. Bônus de arguição: `paintComponent` sobrescrito é herança
    e polimorfismo na própria GUI.

---

## 2. Árvore de pacotes

```
rpg
├── app                    Ponto de entrada
│   └── Principal
├── util
│   └── Sorte              Fonte única de aleatoriedade (semente fixável p/ demo)
├── modelo
│   ├── personagem         1ª hierarquia (polimorfismo principal)
│   │   ├── Personagem*, Heroi*, Guerreiro, Mago, Arqueiro
│   │   ├── Monstro*, Goblin, Esqueleto, Golem, DragaoAncestral
│   │   ├── GrupoDeHerois
│   │   └── TipoDeHeroi (enum)
│   ├── item               2ª hierarquia + inventário
│   │   ├── Item*, Arma, PocaoDeCura, PocaoDeMana
│   │   ├── Usavel (interface), Raridade (enum)
│   │   └── Inventario
│   └── combate
│       ├── Batalha, Cronica, LinhaDaCronica
│       └── AcaoDeTurno (enum), EstadoBatalha (enum), TipoDeEvento (enum)
├── servico                Regras de negócio (sem Swing, sem arquivos)
│   ├── ServicoDeGrupos, ServicoDeBatalha, GeradorDeMonstros
├── persistencia
│   ├── RepositorioDeGrupos (interface)
│   ├── RepositorioDeGruposEmArquivoTexto, HistoricoDeBatalhas
├── excecao                3ª hierarquia (exceções customizadas)
│   ├── JogoException* (base)
│   ├── NomeDeHeroiInvalidoException, ManaInsuficienteException
│   ├── InventarioCheioException
│   └── PersistenciaException ── ArquivoCorrompidoException
├── controlador
│   └── ControladorDeJogo
└── gui
    ├── Navegador (interface), Tela (enum)
    ├── JanelaPrincipal, Tema
    ├── TelaInicial, TelaCriacaoDeGrupo, TelaDeBatalha
    ├── TelaDeInventario, TelaDeHistorico        [corte 1]
    └── PainelStatusPersonagem, BarraDeRecurso, PainelCronica
```

`*` = classe abstrata. Dados em tempo de execução (gitignorados): `dados/grupos/*.txt`
e `dados/historico.txt`.

---

## 3. Tabela de classes

| Classe | Tipo | Responsabilidade | Relações |
|---|---|---|---|
| `Principal` | classe | `main()`: monta repositório, serviços, controlador e janela no EDT; `--demo` fixa a semente de `Sorte`. | cria e conecta as camadas |
| `Sorte` | utilitária | `rolar(int)`, `chance(double)`, `indice(int)`, `fixarSemente(long)`. | usada por heróis e monstros; `GeradorDeMonstros` é 100% determinístico e não a usa |
| `Personagem` | **abstrata** | `nome`, `pontosVida(Max)`, `forca`; `receberDano`, `curar`, `estaVivo`; **abstrato** `String atacar(Personagem alvo)` — aplica o dano e devolve a linha narrativa da Crônica. | raiz da 1ª hierarquia |
| `Heroi` | **abstrata** | `nivel`, `experiencia`, `armaEquipada`; `ganharExperiencia()` com subida de nível chamando o gancho **abstrato** `aoSubirDeNivel()`; **abstrato** `String usarHabilidadeEspecial(Personagem alvo) throws JogoException`; `danoBase()` = força + bônus da arma. | herda `Personagem`; **agrega** `Arma` 0..1 |
| `Guerreiro` | classe | recurso `vigor`; `atacar()` = golpe físico; especial **Golpe Furioso** (dano dobrado consumindo vigor; sem vigor → golpe normal + aviso). | herda `Heroi` |
| `Mago` | classe | recurso `mana`; `atacar()` = Bola de Fogo gastando mana (sem mana → golpe fraco de cajado); especial **Cura Arcana** lança `ManaInsuficienteException`. | herda `Heroi` |
| `Arqueiro` | classe | recurso `flechasEncantadas`; `atacar()` = disparo com chance de crítico via `Sorte`; especial **Flecha Certeira** (crítico garantido consumindo flecha encantada; sem flechas → tiro normal + aviso). | herda `Heroi` |
| `TipoDeHeroi` | enum | `GUERREIRO`, `MAGO`, `ARQUEIRO` — elimina String mágica entre GUI, serviço e save. | usado por serviço/persistência/GUI |
| `GrupoDeHerois` | classe | `nome`, lista de `Heroi`, `batalhasVencidas`; cria seu `Inventario` no construtor — o construtor valida 1..3 heróis e lança `IllegalArgumentException` (unchecked: erro de programação, não regra de jogo) se violado; `heroisVivos()`, `estaDerrotado()`, `distribuirExperiencia()`. | **compõe** `Inventario`; **agrega** `Heroi` 1..3 |
| `Monstro` | **abstrata** | `recompensaXp`, `itensDeRecompensa` (lista de loot entregue ao vencedor; 0 ou mais itens); mantém `atacar()` abstrato; `agir(List<Heroi>)` sorteia o alvo via `Sorte` e ataca (o Dragão sobrescreve). | herda `Personagem`; **agrega** `Item` |
| `Goblin` | classe | nível 1: dano baixo com pequena variação. Implementação curta e didática. | herda `Monstro` |
| `Esqueleto` | classe | nível 2: dano médio, 25% de chance de golpear de novo no mesmo turno. Incluído na Sprint 2 de PDS (SCRUM-10). | herda `Monstro` |
| `Golem` | classe | nível 3: dano alto, 30% de chance de errar. **[corte 2]** | herda `Monstro` |
| `DragaoAncestral` | classe | chefe: a cada 3º turno, a Baforada Flamejante atinge **todos** os heróis vivos (dano individual normal). | herda `Monstro` |
| `Item` | **abstrata** | `nome`, `raridade`; **abstrato** `String descricao()`. | raiz da 2ª hierarquia |
| `Raridade` | enum | `COMUM`, `RARO`, `LENDARIO` — colore a listagem do inventário. | usado por `Item` |
| `Arma` | classe | `bonusDeDano` somado no cálculo do ataque do herói. | herda `Item`; agregada por `Heroi` |
| `Usavel` | interface | contrato dos consumíveis: `String usar(Personagem alvo)`. | `PocaoDeCura`, `PocaoDeMana` |
| `PocaoDeCura` | classe | restaura vida limitada ao máximo. | herda `Item`, implementa `Usavel` |
| `PocaoDeMana` | classe | restaura mana se o alvo for `Mago`; senão "sem efeito" (mensagem, não exceção). | herda `Item`, implementa `Usavel` |
| `Inventario` | classe | 8 slots: `adicionar()` lança `InventarioCheioException`; `remover`, `listar`. | composto por `GrupoDeHerois`; **agrega** `Item` 0..8 |
| `Batalha` | classe | estado do combate: grupo, monstro, turno, herói da vez, `EstadoBatalha`, `lootPendente` (fila dos itens da recompensa ainda não guardados); cria sua `Cronica` no construtor. | **agrega** `GrupoDeHerois` e `Monstro`; **compõe** `Cronica` |
| `Cronica` | classe | acumula as `LinhaDaCronica` narradas no combate (alimenta o `PainelCronica` e o histórico). | parte da composição de `Batalha` |
| `LinhaDaCronica` | classe | linha imutável da `Cronica`: texto narrado + `TipoDeEvento`. | usada por `Cronica`; consumida pelo `PainelCronica` |
| `AcaoDeTurno` | enum | `ATACAR`, `HABILIDADE`, `USAR_ITEM`, `FUGIR` — mapeia 1:1 os botões. | serviço e GUI |
| `EstadoBatalha` | enum | `EM_ANDAMENTO`, `VITORIA`, `DERROTA`, `FUGA` — substitui flags booleanas. | `Batalha`, serviço, GUI |
| `TipoDeEvento` | enum | `ATAQUE`, `HABILIDADE`, `ITEM`, `RECOMPENSA`, `SISTEMA` — categoriza cada linha da `Cronica` para a GUI colorir a narração. | usado por `LinhaDaCronica`, `PainelCronica` |
| `ServicoDeBatalha` | classe | `executarAcaoDoHeroi(batalha, acao, itemOpcional)`: aplica a ação via chamadas **polimórficas**, avança para o próximo herói vivo; fechada a rodada, executa o turno do monstro; na vitória distribui XP e define o `lootPendente` na `Batalha`. `coletarLoot(batalha)` guarda o próximo item do loot pendente no inventário do grupo (lança `InventarioCheioException` se cheio); `abandonarLoot(batalha)` descarta esse item sem guardar. A tela repete até a fila esvaziar. | propaga exceções do jogo |
| `ServicoDeGrupos` | classe | cria o grupo (`criar(nomeGrupo, nomeGuerreiro, nomeMago, nomeArqueiro)`), valida nomes e duplicata de grupo (via `repositorio.existe`) → `NomeDeHeroiInvalidoException`; regra de equipar/trocar arma; delega salvar/carregar/listar/excluir ao repositório. | depende da **interface** `RepositorioDeGrupos` |
| `GeradorDeMonstros` | classe | `gerarParaBatalha(int batalhasVencidas)`: percorre a lista `SEQUENCIA` de receitas (`Supplier<Monstro>`) — 0→Goblin, 1→Esqueleto, 2→Golem, 3+→Dragão. `totalDeBatalhas()` é o tamanho dessa lista e define o fim de jogo no controlador (fonte única da sequência). O loot é fixo e **determinístico** (Espada Curta / Arco de Osso / Cajado Rúnico / Lâmina Dracônica) — não usa `Sorte`. | cria `Monstro`s e itens |
| `RepositorioDeGrupos` | interface | `salvar(grupo)`, `carregar(nome)`, `listarNomes()`, `existe(nome)`, `excluir(nome)`. `existe()` checa duplicata de nome (por slug) na criação do grupo. Justificativa didática: trocar arquivo por banco = escrever uma classe nova. | implementada em arquivo texto |
| `RepositorioDeGruposEmArquivoTexto` | classe | grava/lê `dados/grupos/<nome>.txt` no formato `chave=valor` (seção 6); parser manual lança `ArquivoCorrompidoException` (linha e motivo); valida a contagem de heróis (1..3) **antes** de construir o `GrupoDeHerois`, convertendo a violação em `ArquivoCorrompidoException` em vez da `IllegalArgumentException` do construtor; demais falhas de I/O viram `PersistenciaException` com causa encadeada. | implementa a interface |
| `HistoricoDeBatalhas` | classe | anexa `data;grupo;monstro;resultado;turnos` em `dados/historico.txt` e lê para a tela. | usada pelo controlador |
| `JogoException` | **abstrata**, checked | base de todas as exceções do jogo; permite catch genérico de segurança nas telas. | raiz da 3ª hierarquia |
| `NomeDeHeroiInvalidoException` | exceção | nome vazio, < 3 caracteres, contendo `;` ou grupo duplicado. | lançada por `ServicoDeGrupos` |
| `ManaInsuficienteException` | exceção | Cura Arcana sem mana; o turno não é consumido. | lançada por `Mago` |
| `InventarioCheioException` | exceção | 8 slots ocupados (loot ou troca de arma). | lançada por `Inventario` |
| `PersistenciaException` | exceção | falha de I/O com causa encadeada. | lançada pela persistência |
| `ArquivoCorrompidoException` | exceção | linha inválida, campo faltante ou valor ilegível no save. | herda de `PersistenciaException` |
| `ControladorDeJogo` | classe | fachada única GUI→serviços: sessão (grupo ativo, batalha corrente), orquestra criação, carga, batalha, itens, histórico e auto-save. Sem Swing, sem `try/catch`. | usa serviços + persistência |
| `Navegador` | interface | contrato de navegação entre telas: `mostrarTela(Tela)`. As telas conhecem só a interface e o enum `Tela`, nunca `JanelaPrincipal`. | implementada por `JanelaPrincipal`; usada por todas as telas |
| `Tela` | enum | `INICIAL`, `CRIACAO`, `INVENTARIO`, `BATALHA`, `HISTORICO` — um valor por card do `CardLayout`. | usado por `Navegador`/GUI |
| `JanelaPrincipal` | classe | `JFrame` único 1100×720 com `CardLayout`; implementa `Navegador`; `mostrarTela(Tela)`. | compõe as telas |
| `Tema` | classe | constantes visuais (paleta, fontes, dimensões) de `docs/design-visual.md`. | usada por toda a GUI |
| `TelaInicial` | classe | menu: Nova Aventura, Continuar (`JComboBox` de grupos salvos), Histórico, Ajuda (diálogo "Como jogar" com as regras), Sair. | trata `PersistenciaException` |
| `TelaCriacaoDeGrupo` | classe | nome do grupo + 3 cards de classe (um nome por herói, atributos e habilidade à vista — herança visível); trata `NomeDeHeroiInvalidoException`. | usa `TipoDeHeroi` |
| `TelaDeBatalha` | classe | painéis de status dos 3 heróis × painel do monstro; "vez de" destacado; botões dos `AcaoDeTurno` habilitados por estado; `PainelCronica` central; trata `ManaInsuficienteException` (turno preservado) e `InventarioCheioException` (oferece descartar). | usa enums de combate |
| `TelaDeInventario` | classe | hub entre batalhas: `JList` com raridade colorida e `descricao()` polimórfica; Equipar/Usar/Descartar/**Descer à próxima batalha**. | delega ao controlador |
| `TelaDeHistorico` | classe | `JTable` (Data, Grupo, Monstro, Resultado, Rodadas). **[corte 1 — substituível por abrir o .txt]** | via controlador |
| `PainelStatusPersonagem` | classe | painel reutilizável: nome, classe, nível, barras, arma. Reuso = composição na GUI. | usado em batalha e inventário |
| `BarraDeRecurso` | classe | `JPanel` com `paintComponent` sobrescrito: barra chanfrada de vida/mana/recurso (camada 2 do visual). | herança na GUI |
| `PainelCronica` | classe | `JTextPane` estilo pergaminho com `StyledDocument` (cores por tipo de evento). | assinatura visual |

---

## 4. Mapeamento barema → elemento do design

| Critério (pts) | Elemento canônico, demonstrável ao vivo |
|---|---|
| **Modelagem OO (5)** | 3 eixos de herança (`Personagem`, `Item`, `JogoException`). Composição inequívoca: `GrupoDeHerois` cria seu `Inventario` no construtor; `Batalha` cria sua `Cronica`. Agregação inequívoca: `Inventario` guarda `Item`s criados fora (loot migra do monstro para o grupo); `Batalha` referencia grupo e monstro preexistentes; `Heroi` ◇ `Arma` 0..1. Frase-guia: *"quem cria e morre junto é composição; quem só referencia é agregação"*. |
| **Polimorfismo/interfaces/abstratas (4)** | 5 abstratas; `atacar()` com **6 implementações** visíveis na Crônica (3 heróis + 3 monstros); `usarHabilidadeEspecial()` com 3; `usar()` da interface `Usavel` com 2. Três interfaces com papéis distintos: `Usavel` (comportamento de domínio), `RepositorioDeGrupos` (desacoplamento de persistência) e `Navegador` (desacoplamento de navegação na GUI). Trecho canônico: o laço do `ServicoDeBatalha` chama `atacar()` sem conhecer a classe concreta. |
| **Persistência (3)** | Formato texto próprio `chave=valor` com parser manual (seção 6), atrás de interface. Prova ao vivo: fechar o app, reabrir, carregar — e **abrir o save no editor**. Auto-save elimina risco de demo. |
| **Exceções (3)** | Hierarquia própria (`JogoException` + 5), **criadas** no modelo/serviço/persistência e **tratadas** nas telas com `JOptionPane`; cada uma com gatilho reproduzível em 5 s. Contraste didático: `InventarioCheioException` (excepcional → exceção) vs. Poção de Mana "sem efeito" (regra → mensagem). |
| **GUI (5)** | 5 telas em `CardLayout`, identidade visual própria (`docs/design-visual.md`), componentes variados (`JList` colorida, `JTable`, `JComboBox`, barras custom, `JTextPane`), botões habilitados por estado, erro sempre em diálogo amigável — nunca stack trace. |
| **Estrutura do relatório (2)** | Sumário espelha os pacotes; cada dupla de alunos escreve a seção do módulo que domina. |
| **Diagrama UML (5)** | Dois diagramas: classes do modelo (setas de herança, ◆ composição, ◇ agregação, tracejado de interface, multiplicidades `Grupo 1—1..3 Heroi`, `Inventario 1—0..8 Item`, `Heroi 1—0..1 Arma`) + pacotes das camadas MVC. O UML nasce deste documento, **antes** do código. |
| **Conceitos POO com código (2)** | Uma classe canônica por conceito: encapsulamento=`Personagem`; herança=`Guerreiro`; abstração=`Personagem.atacar`; polimorfismo=laço do `ServicoDeBatalha`; interface=`Usavel`; composição=construtor de `GrupoDeHerois`; agregação=`Inventario.adicionar`; exceções=`Mago`+catch da `TelaDeBatalha`; enum=`EstadoBatalha`. |
| **Manual (1)** | 1 screenshot por tela + instruções curtas por botão. |
| **Clareza (3)** | Roteiro cronometrado (seção 8), cada aluno defende o módulo que domina, banco de respostas ensaiadas. |
| **Demo (5)** | `--demo` com semente fixa, loot determinístico, auto-save, grupo avançado pré-salvo (plano B), vídeo gravado (plano C), 2 ensaios. |
| **Equipe/tempo (2)** | 4 duplas espelhando módulos; roteiro de 30 min com falas nominais. |

---

## 5. Formato do arquivo de save (`dados/grupos/<nome-slug>.txt`)

Formato `chave=valor`, uma entrada por linha; linhas vazias e iniciadas por `#` são
ignoradas; a primeira linha é a versão. Parser: divide na **primeira** `=`; chave
desconhecida, campo obrigatório ausente ou número inválido → `ArquivoCorrompidoException`
com número da linha e motivo.

```
# A Crônica da Masmorra — save v1
versao=1
grupo.nome=Os Intrépidos
grupo.batalhasVencidas=1
heroi.1.classe=GUERREIRO
heroi.1.nome=Brutus
heroi.1.nivel=2
heroi.1.experiencia=50
heroi.1.vida=52
heroi.1.vidaMax=60
heroi.1.forca=10
heroi.1.recurso=3
heroi.1.arma.nome=Espada Curta
heroi.1.arma.bonus=3
heroi.1.arma.raridade=COMUM
heroi.2.classe=MAGO
...
item.1.tipo=POCAO_DE_CURA
item.1.nome=Poção de Cura
item.1.raridade=COMUM
item.1.potencia=20
```

`recurso` é o recurso da classe (vigor/mana/flechas); `arma.*` é opcional (0..1);
`item.N.tipo` ∈ {`ARMA`, `POCAO_DE_CURA`, `POCAO_DE_MANA`} — a reconstrução do tipo
concreto vive no repositório (fábrica local), o modelo não conhece persistência.

Histórico (`dados/historico.txt`): uma linha `data;grupo;monstro;resultado;turnos` por
batalha — legível a olho nu, aberto no editor durante a demo.

---

## 6. Fluxo de telas

```
TelaInicial ── Nova Aventura ──> TelaCriacaoDeGrupo ──criar──┐
     │ Continuar (JComboBox) ────────────────────────────────┤
     │ Histórico ──> TelaDeHistorico ──voltar──> TelaInicial │
     v                                                       v
TelaDeInventario (hub) ── Descer à próxima batalha ──> TelaDeBatalha
     ^                                                       │
     └── fim da batalha (vitória, fuga ou derrota-resgate) ──┘
                     vitória final → diálogo épico → TelaInicial
(derrota: o grupo desperta no acampamento com metade da vida — a batalha pode ser refeita)
```

Rodada de batalha: para cada herói vivo (ordem fixa Guerreiro→Mago→Arqueiro), o jogador
escolhe uma ação ("VEZ DE: Brutus" destacado); fechada a rodada, o monstro age
(`escolherAlvo` aleatório; baforada do Dragão a cada 3º turno atinge todos). Vitória
contra o Dragão Ancestral = jogo zerado (diálogo de vitória + histórico).

---

## 7. Roteiro da demo (30 min)

3 min abertura (UML: 3 tipos de seta + camadas MVC) · 15 min demo ao vivo · 7 min tour de
código · 5 min perguntas.

| Min | Cena | Conceito |
|---|---|---|
| 3–5 | Abrir com `--demo`; tentar criar grupo com nome de herói vazio → `JOptionPane`. | exceção criada E tratada |
| 5–8 | Criar "Os Intrépidos" (Brutus/Merlin/Sylvan); cards mostram atributos por classe. | herança visível + enum |
| 8–12 | Batalha vs. Goblin: **uma rodada = 3 narrativas diferentes da mesma chamada `atacar()`** — ler a Crônica em voz alta; Golpe Furioso; vitória → XP + Espada Curta (loot determinístico); "Progresso salvo". | polimorfismo + agregação + auto-save |
| 12–14 | Inventário: equipar a Espada Curta em Brutus (dano sobe na próxima rodada); usar Poção de Cura. | agregação ◇ + interface `Usavel` |
| 14–16 | **Fechar o app, reabrir, Continuar** — tudo intacto. **Abrir o save no editor de texto.** | persistência ponta a ponta |
| 16–19 | Batalha vs. Golem: Bola de Fogo esvazia a mana (barra desce); Cura Arcana sem mana → `ManaInsuficienteException`, turno preservado; Flecha Certeira do Arqueiro. | polimorfismo + 2ª exceção |
| 19–21 | Lotar o inventário → diálogo de descarte (`InventarioCheioException`); TelaDeHistorico. | 3ª exceção + persistência legível |
| 21–27 | Tour de código, ~90 s por aluno, cada um no módulo que "adotou". | conceitos com código |
| 27–30 | Volta ao UML amarrando o que apareceu na tela; perguntas. | clareza |

**Respostas ensaiadas:** por que texto e não serialização/banco (legível, escrito por nós,
interface permite trocar por banco com uma classe); composição vs agregação (frase-guia);
por que o `instanceof` da `PocaoDeMana` devolve mensagem e não exceção; onde o programa
começa; por que exceções checked. **Planos B:** grupo avançado pré-salvo em `dados/`;
vídeo da demo gravado na véspera. Testar no projetor real (subir fonte/contraste se preciso).

---

## 8. Ordem de implementação e papéis

**Fatia vertical primeiro** (marco da manhã: motor jogável em console — criar grupo →
vencer o Goblin → salvar → carregar; se o marco falhar, degrada para herói único):

1. `excecao` (hierarquia completa) → `util.Sorte`
2. `modelo.item` (Item, Arma, poções, Usavel, Raridade, Inventario)
3. `modelo.personagem` (Personagem → Heroi → 3 classes; Monstro → 3 monstros; Grupo)
4. `modelo.combate` (Batalha, Cronica, enums)
5. `servico` (gerador, batalha, grupos)
6. `persistencia` (formato texto + parser + histórico)
7. `controlador`
8. `gui` camada 1 (Swing default, 5 telas) → **jogo completo jogável**
9. `gui` camada 2 (Tema, PainelCronica, BarraDeRecurso, hover) — o pincel
10. Balanceamento (demo vence o Goblin em ~4 rodadas no pior caso), varredura de
    `try/catch` em todo listener, dados de demo, ensaio.

**Papéis dos 8 alunos na defesa** (cada dupla "adota" e ensaia seu módulo):
D1 `modelo.personagem` · D2 `modelo.item`+`combate` · D3 `excecao`+`persistencia`+
`servico` · D4 `controlador`+`gui`+`app`. Relatório: cada dupla escreve a seção do seu
módulo; UML sai deste documento e é só retocado no fim.

## 9. Plano de corte (aplicar nesta ordem, sem discussão)

1. `TelaDeHistorico` → histórico continua gravado; demo abre o `.txt` no editor.
2. `Golem` → restam 5 implementações de `atacar()`, ainda acima do exigido.
3. Camada 2 do visual (pergaminho/barras/hover) → o jogo fica Swing default, funcional.

**Nunca cortar:** fatia vertical (criar → batalhar → salvar → carregar), as 3 hierarquias,
`Usavel`, um gatilho por exceção, auto-save.

## 10. Riscos e mitigações

| Risco | Mitigação |
|---|---|
| Parser do save com bug de última hora | formato v1 congelado neste documento; `ArquivoCorrompidoException` com linha/motivo; testes de ida-e-volta (salvar→carregar→comparar) desde a fatia vertical |
| Demo ao vivo falhar | `--demo` semente fixa; loot determinístico; auto-save; grupo pré-salvo; vídeo; 2 ensaios |
| Congelamento do EDT | turnos síncronos; proibido `Thread.sleep`/threads; único `Timer` é o efeito de texto, desligável |
| `ControladorDeJogo` virar God class | sem Swing, sem catch, sem regra de negócio — só orquestração e sessão |
| Stack trace na frente da banca | todo listener com `try/catch` + `JOptionPane`; proibido catch vazio; catch de segurança de `JogoException` |
| Scope creep (loja, mapa, sons) | escopo congelado; ideias extras → "trabalhos futuros" no relatório (também rende pontos) |
| Encoding entre máquinas | identificadores sem acento; acentos só em Strings; arquivos UTF-8 |
| Aluno não dominar sua parte na arguição | cada dupla apresenta só o módulo que adotou, com trechos canônicos em slides e respostas ensaiadas |
