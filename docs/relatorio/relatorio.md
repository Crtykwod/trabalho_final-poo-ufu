# A Crônica da Masmorra

**Relatório do Projeto Final — Programação Orientada a Objetos**

---

## Capa

> [INSTITUIÇÃO DE ENSINO]
> [CURSO]
> [DISCIPLINA — Programação Orientada a Objetos]
> [PROFESSOR(A): NOME]

**A Crônica da Masmorra — um RPG por turnos em Java**

Equipe:

1. [NOME DO ALUNO 1 — MATRÍCULA]
2. [NOME DO ALUNO 2 — MATRÍCULA]
3. [NOME DO ALUNO 3 — MATRÍCULA]
4. [NOME DO ALUNO 4 — MATRÍCULA]
5. [NOME DO ALUNO 5 — MATRÍCULA]
6. [NOME DO ALUNO 6 — MATRÍCULA]
7. [NOME DO ALUNO 7 — MATRÍCULA]
8. [NOME DO ALUNO 8 — MATRÍCULA]

> [CIDADE], [ANO]

---

## Sumário

1. **Introdução**
2. **Modelagem Conceitual**
   2.1 Arquitetura em camadas (MVC)
   2.2 Diagrama de classes do modelo
   2.3 Diagrama de pacotes
   2.4 Legenda das notações UML utilizadas
3. **Aplicação dos Conceitos de Programação Orientada a Objetos**
   3.1 Encapsulamento
   3.2 Herança
   3.3 Classe abstrata
   3.4 Polimorfismo
   3.5 Interface
   3.6 Composição
   3.7 Agregação
   3.8 Exceções customizadas
   3.9 Tipos enumerados (enum)
4. **Uso de Bibliotecas**
   4.1 Interface gráfica: Swing e AWT
   4.2 Persistência em arquivo: java.nio
   4.3 Datas e horários: java.time
   4.4 Estruturas de apoio: java.util
5. **Manual do Usuário**
   5.1 Requisitos e execução
   5.2 Tela inicial
   5.3 Criação do grupo
   5.4 Inventário (base entre batalhas)
   5.5 Batalha
   5.6 Histórico de batalhas
   5.7 Salvamento automático
6. **Conclusão e Trabalhos Futuros**

---

## 1 Introdução

Este relatório documenta o projeto **A Crônica da Masmorra**, um jogo eletrônico do
gênero RPG (*role-playing game*) por turnos, desenvolvido em Java como trabalho final da
disciplina de Programação Orientada a Objetos. O objetivo do projeto é aplicar, em um
sistema completo e funcional, os principais conceitos do paradigma orientado a objetos:
encapsulamento, herança, abstração, polimorfismo, interfaces, composição, agregação,
tratamento de exceções e tipos enumerados, além de interface gráfica e persistência de
dados.

No jogo, o usuário monta um **grupo de três heróis** — um Guerreiro, um Mago e um
Arqueiro, todos nomeados por ele — e desce uma masmorra em uma sequência de batalhas
contra monstros de dificuldade crescente: um Goblin, um Golem e, por fim, o chefe, o
Dragão Ancestral. As batalhas ocorrem por turnos: em cada rodada, o jogador escolhe uma
ação para cada herói vivo (atacar, usar a habilidade especial da classe, usar um item ou
fugir) e, em seguida, o monstro age. Cada acontecimento é narrado na **Crônica**, o
registro textual central da tela de batalha, no qual cada personagem descreve seu ataque
com as próprias palavras — o que torna o polimorfismo visível na tela durante a execução.

Entre as batalhas, o jogador administra o **inventário compartilhado** do grupo, com
armas equipáveis e poções consumíveis obtidas como recompensa. O progresso do grupo
(níveis, experiência, vida, arma equipada e itens) é **salvo automaticamente** em um
arquivo de texto legível: ao fechar e reabrir o jogo, a aventura continua exatamente de
onde parou.

O domínio de um RPG foi escolhido por oferecer, de forma natural, hierarquias de classes
(personagens e itens), comportamentos que variam por tipo (cada classe ataca de um modo),
regras que configuram situações excepcionais (mana insuficiente, inventário cheio) e a
necessidade de guardar estado entre execuções — ou seja, exatamente o conjunto de
conceitos que a disciplina exige demonstrar. O escopo foi definido de forma deliberada e
enxuta: funcionalidades como loja, mapa de exploração e efeitos sonoros foram
conscientemente deixadas de fora e são discutidas na Seção 6, como trabalhos futuros.

O sistema foi implementado inteiramente com a biblioteca padrão do Java (JDK 17), sem
dependências externas, e a interface gráfica foi construída com Swing.

---

## 2 Modelagem Conceitual

### 2.1 Arquitetura em camadas (MVC)

O sistema segue o padrão **MVC (Modelo–Visão–Controlador)** organizado em cinco pacotes
principais sob a raiz `rpg`:

- **`rpg.modelo`** — as entidades de domínio puras (personagens, itens, combate), sem
  qualquer referência à interface gráfica ou a arquivos. Concentra duas das três
  hierarquias de herança do projeto.
- **`rpg.servico`** — as regras de negócio: condução da batalha (`ServicoDeBatalha`),
  criação e validação do grupo (`ServicoDeGrupos`) e geração dos monstros
  (`GeradorDeMonstros`).
- **`rpg.persistencia`** — a gravação e leitura dos dados, isolada atrás da interface
  `RepositorioDeGrupos`; o formato adotado é texto próprio no padrão `chave=valor`.
- **`rpg.controlador`** — a classe `ControladorDeJogo`, fachada única entre a interface
  gráfica e as demais camadas, dona do estado da sessão (grupo ativo e batalha corrente).
- **`rpg.gui`** — as telas Swing, organizadas em um `CardLayout` dentro de uma única
  janela. Nenhuma regra de negócio reside nas telas: toda ação delega ao controlador.

Completam a estrutura o pacote **`rpg.excecao`** — a terceira hierarquia do projeto, com
as exceções próprias do jogo — e o pacote utilitário **`rpg.util`**, com a classe
`Sorte`, fonte única de aleatoriedade do sistema.

### 2.2 Diagrama de classes do modelo

> [FIGURA 1 — `docs/uml/diagrama-classes` — Diagrama de classes do modelo de domínio]

O diagrama de classes apresenta as três hierarquias do projeto e suas relações:

- **Hierarquia de personagens:** `Personagem` (abstrata) é a raiz; dela derivam `Heroi`
  (abstrata) — especializada em `Guerreiro`, `Mago` e `Arqueiro` — e `Monstro`
  (abstrata) — especializada em `Goblin`, `Golem` e `DragaoAncestral`.
- **Hierarquia de itens:** `Item` (abstrata) é a raiz; dela derivam `Arma`,
  `PocaoDeCura` e `PocaoDeMana`; as duas poções realizam a interface `Usavel`.
- **Hierarquia de exceções:** `JogoException` (abstrata) é a raiz; dela derivam
  `NomeDeHeroiInvalidoException`, `ManaInsuficienteException`,
  `InventarioCheioException` e `PersistenciaException`, esta última especializada em
  `ArquivoCorrompidoException`.

As principais multiplicidades do modelo são: `GrupoDeHerois 1 — 1..3 Heroi` (um grupo
agrega de um a três heróis), `Inventario 1 — 0..8 Item` (o inventário agrega até oito
itens) e `Heroi 1 — 0..1 Arma` (cada herói pode ter no máximo uma arma equipada).
Destacam-se ainda as composições `GrupoDeHerois ◆ Inventario` e `Batalha ◆ Cronica`,
discutidas em detalhe na Seção 3.6.

### 2.3 Diagrama de pacotes

> [FIGURA 2 — `docs/uml/diagrama-pacotes` — Diagrama de pacotes das camadas do sistema]

O diagrama de pacotes evidencia o sentido das dependências entre as camadas: a interface
gráfica só aciona o controlador (do modelo, ela apenas exibe entidades e enums obtidos
por ele); o controlador depende dos serviços e do histórico de batalhas; os serviços
dependem do modelo e, para salvar e carregar, apenas da interface `RepositorioDeGrupos`;
e o modelo não depende de nenhuma camada acima dele — somente dos pacotes transversais
`rpg.excecao` e `rpg.util`.
A camada de persistência é acessada por meio da interface `RepositorioDeGrupos`, de modo
que a troca do meio de armazenamento (por exemplo, de arquivo texto para banco de dados)
não afetaria as demais camadas.

### 2.4 Legenda das notações UML utilizadas

Para leitura dos diagramas, adota-se a notação UML padrão:

| Notação | Significado | Exemplo no projeto |
|---|---|---|
| Linha contínua com **triângulo vazado** na ponta | **Generalização (herança)** — a seta parte da subclasse e aponta para a superclasse; a subclasse "é um" caso particular da superclasse. | `Guerreiro` → `Heroi` → `Personagem` |
| Linha **tracejada** com triângulo vazado | **Realização (implementação de interface)** — a classe concreta se compromete com o contrato da interface. | `PocaoDeCura` ⇢ `Usavel` |
| Linha com **losango preenchido (◆)** junto ao "todo" | **Composição** — a parte é criada pelo todo e não existe sem ele; ambos têm o mesmo ciclo de vida. | `GrupoDeHerois` ◆ `Inventario` |
| Linha com **losango vazado (◇)** junto ao "todo" | **Agregação** — o todo apenas referencia partes que existem de forma independente dele. | `Inventario` ◇ `Item` |
| Linha **tracejada com seta aberta** | **Dependência** — uma classe usa outra pontualmente (parâmetro, retorno ou variável local). | `ServicoDeBatalha` ⇢ `Usavel` |
| Números nas extremidades (`1`, `0..1`, `1..3`, `0..8`) | **Multiplicidade** — quantas instâncias participam de cada lado da relação. | `Heroi 1 — 0..1 Arma` |
| Nome de classe em *itálico* | **Classe abstrata** — não pode ser instanciada diretamente. | *Personagem*, *Item*, *JogoException* |

A frase-guia usada pela equipe para distinguir as relações todo–parte resume a decisão de
modelagem: **"quem cria e morre junto é composição; quem só referencia é agregação"**.

---

## 3 Aplicação dos Conceitos de Programação Orientada a Objetos

Esta seção é o núcleo do relatório: para cada conceito exigido, apresenta-se um trecho
real do código-fonte do projeto (com caminho do arquivo e linhas) e a justificativa de
por que aquele trecho demonstra o conceito. A tabela abaixo resume a classe canônica
escolhida para cada conceito.

| Conceito | Classe/trecho canônico |
|---|---|
| Encapsulamento | `Personagem` |
| Herança | `Guerreiro` (cadeia `Personagem` → `Heroi` → `Guerreiro`) |
| Classe abstrata | `Personagem.atacar()` e os ganchos abstratos de `Heroi` |
| Polimorfismo | laço de ações do `ServicoDeBatalha` |
| Interface | `Usavel` (domínio) e `RepositorioDeGrupos` (camada) |
| Composição | construtor de `GrupoDeHerois` |
| Agregação | `Inventario.adicionar()` |
| Exceções customizadas | `Mago` (lançamento) + `TelaDeBatalha` (tratamento) |
| Enum | `EstadoBatalha` |

### 3.1 Encapsulamento

**Arquivo:** `src/main/java/rpg/modelo/personagem/Personagem.java`, linhas 16–28 e 36–46.

```java
public abstract class Personagem {

    private final String nome;
    private int pontosDeVida;
    private int pontosDeVidaMax;
    private int forca;

    protected Personagem(String nome, int pontosDeVidaMax, int forca) {
        this.nome = nome;
        this.pontosDeVidaMax = pontosDeVidaMax;
        this.pontosDeVida = pontosDeVidaMax;
        this.forca = forca;
    }

    // ...

    /** Sofre o dano informado, sem deixar a vida ficar negativa. */
    public void receberDano(int dano) {
        pontosDeVida = Math.max(0, pontosDeVida - dano);
    }

    /** Recupera vida limitada ao máximo; devolve quanto foi efetivamente curado. */
    public int curar(int quantidade) {
        int curado = Math.min(quantidade, pontosDeVidaMax - pontosDeVida);
        pontosDeVida += curado;
        return curado;
    }
```

Todos os atributos de `Personagem` são `private`: nenhuma classe externa consegue
escrever diretamente na vida de um personagem. O estado só muda por operações do próprio
objeto — `receberDano` e `curar` — e são essas operações que garantem as invariantes do
domínio: a vida nunca fica negativa nem ultrapassa o máximo. Se os atributos fossem
públicos, qualquer classe poderia atribuir uma vida inválida e a regra estaria espalhada
pelo sistema; encapsulada, a regra existe em um único lugar e é impossível de burlar.
Não há sequer método `setPontosDeVida`: expor um *setter* genérico anularia a proteção.

### 3.2 Herança

**Arquivo:** `src/main/java/rpg/modelo/personagem/Guerreiro.java`, linhas 11–27.

```java
public class Guerreiro extends Heroi {

    private int vigor;
    private int vigorMax;

    public Guerreiro(String nome) {
        super(nome, 50, 8);
        this.vigorMax = 3;
        this.vigor = vigorMax;
    }

    @Override
    public String atacar(Personagem alvo) {
        int dano = danoBase() + Sorte.rolar(4);
        alvo.receberDano(dano);
        return getNome() + " desfere um golpe de espada em " + alvo.getNome() + " — " + dano + " de dano!";
    }
```

O `Guerreiro` participa de uma cadeia de herança de três níveis: `Personagem` → `Heroi`
→ `Guerreiro`. Da raiz ele herda nome, vida e força; de `Heroi` herda nível,
experiência, arma equipada e o cálculo `danoBase()` — e acrescenta apenas o que é seu:
o recurso `vigor` e a forma própria de atacar. A chamada `super(nome, 50, 8)` mostra a
subclasse reutilizando a construção da superclasse em vez de repetir código. Assim, o
que é comum a todo personagem está escrito uma única vez, e cada classe concreta contém
somente a sua diferença — que é exatamente o propósito da herança.

### 3.3 Classe abstrata

**Arquivo:** `src/main/java/rpg/modelo/personagem/Personagem.java`, linhas 30–34.

```java
    /**
     * Executa um ataque no alvo, aplicando o dano, e devolve a linha
     * narrativa do que aconteceu — cada subclasse conta a própria história.
     */
    public abstract String atacar(Personagem alvo);
```

**Arquivo:** `src/main/java/rpg/modelo/personagem/Heroi.java`, linhas 81–84.

```java
    protected abstract void aoSubirDeNivel();

    /** Executa a habilidade especial da classe, aplicando o efeito e narrando. */
    public abstract String usarHabilidadeEspecial(Personagem alvo) throws JogoException;
```

`Personagem` é abstrata porque "um personagem genérico" não existe no jogo — só existem
guerreiros, magos, goblins, dragões — e, portanto, não faz sentido instanciá-la. O método
`atacar()` é declarado sem corpo: a superclasse define **o que** todo personagem sabe
fazer, mas obriga cada subclasse a definir **como**. O mesmo ocorre em `Heroi`, também
abstrata, com o método-gancho `aoSubirDeNivel()`: a lógica de subir de nível é comum
(fica em `ganharExperiencia`, na superclasse), mas o efeito da subida — quanto de vida,
força ou mana cresce — é delegado a cada classe concreta. A classe abstrata funciona,
assim, como um contrato parcial: parte do comportamento pronta, parte obrigatória de
preencher.

### 3.4 Polimorfismo

**Arquivo:** `src/main/java/rpg/servico/ServicoDeBatalha.java`, linhas 43–52.

```java
        Heroi heroi = batalha.heroiDaVez();
        switch (acao) {
            case ATACAR ->
                batalha.getCronica().adicionar(heroi.atacar(batalha.getMonstro()), TipoDeEvento.ATAQUE);
            case HABILIDADE -> {
                Personagem alvo = heroi.habilidadeMiraAliado()
                        ? batalha.getGrupo().heroiMaisFerido()
                        : batalha.getMonstro();
                batalha.getCronica().adicionar(heroi.usarHabilidadeEspecial(alvo), TipoDeEvento.HABILIDADE);
            }
```

Este é o trecho central do projeto: o serviço de batalha chama `heroi.atacar(...)` sem
saber — e sem precisar saber — se o herói da vez é um Guerreiro, um Mago ou um Arqueiro.
A decisão de qual implementação executar acontece em tempo de execução, pela ligação
dinâmica: o mesmo comando produz um golpe de espada, uma Bola de Fogo ou um disparo de
flecha. No total, `atacar()` possui **seis implementações** (três heróis e três
monstros), e o efeito é visível na tela: numa mesma rodada, a Crônica exibe três
narrativas diferentes nascidas da mesma chamada. Se um novo herói for criado, este
trecho não muda uma linha — é o polimorfismo eliminando condicionais por tipo.

### 3.5 Interface

**Arquivo:** `src/main/java/rpg/modelo/item/Usavel.java`, linhas 10–14.

```java
public interface Usavel {

    /** Aplica o efeito no alvo e devolve a linha narrativa do que aconteceu. */
    String usar(Personagem alvo);
}
```

**Arquivo:** `src/main/java/rpg/modelo/item/PocaoDeCura.java`, linhas 6 e 19–27.

```java
public class PocaoDeCura extends Item implements Usavel {
    // ...
    @Override
    public String usar(Personagem alvo) {
        int curado = alvo.curar(potencia);
        if (curado == 0) {
            return alvo.getNome() + " bebe " + getNome() + ", mas já está com a vida cheia.";
        }
        return alvo.getNome() + " bebe " + getNome() + " e recupera "
                + curado + " pontos de vida.";
    }
```

A interface `Usavel` define um contrato puro de comportamento: todo consumível sabe ser
usado em um personagem e narrar o resultado. `PocaoDeCura` e `PocaoDeMana` a
implementam, cada uma com seu efeito, e quem consome um `Usavel` — o serviço de batalha,
na ação `USAR_ITEM` — não conhece o tipo concreto da poção. Note-se que `PocaoDeCura`
**herda** de `Item` e, ao mesmo tempo, **implementa** `Usavel`: a herança diz o que a
poção *é* (um item), a interface diz o que ela *sabe fazer* (ser usada). O projeto ainda
possui uma segunda interface com papel distinto, `RepositorioDeGrupos`
(`src/main/java/rpg/persistencia/RepositorioDeGrupos.java`, linhas 15–31), que
desacopla as camadas superiores do meio de armazenamento: trocar o arquivo texto por um
banco de dados exigiria apenas uma nova classe implementando a mesma interface.

### 3.6 Composição

**Arquivo:** `src/main/java/rpg/modelo/personagem/GrupoDeHerois.java`, linhas 17–30.

```java
public class GrupoDeHerois {

    private final String nome;
    private final List<Heroi> herois;
    private final Inventario inventario = new Inventario();
    private int batalhasVencidas = 0;

    public GrupoDeHerois(String nome, List<Heroi> herois) {
        if (herois.isEmpty() || herois.size() > 3) {
            throw new IllegalArgumentException("O grupo deve ter entre 1 e 3 heróis.");
        }
        this.nome = nome;
        this.herois = new ArrayList<>(herois);
    }
```

O `Inventario` é **criado pelo próprio grupo**, na declaração do atributo, e o campo é
`final`: não existe inventário antes do grupo, não existe fora dele e nenhuma outra
classe pode fornecê-lo ou substituí-lo. Quando o grupo deixa de existir, o inventário
deixa de existir junto — todo e parte compartilham o mesmo ciclo de vida, que é a
definição de composição. O mesmo padrão se repete em `Batalha`, que cria sua `Cronica`
na declaração do campo (`src/main/java/rpg/modelo/combate/Batalha.java`, linha 26). O
contraste com a lista de heróis, recebida **pronta** pelo construtor, é proposital: os
heróis são agregados, o inventário é composto — no mesmo construtor, as duas relações
lado a lado.

### 3.7 Agregação

**Arquivo:** `src/main/java/rpg/modelo/item/Inventario.java`, linhas 20 e 27–32.

```java
    private final List<Item> itens = new ArrayList<>();

    public void adicionar(Item item) throws InventarioCheioException {
        if (estaCheio()) {
            throw new InventarioCheioException(item.getNome(), CAPACIDADE);
        }
        itens.add(item);
    }
```

O inventário **não cria** item nenhum: ele apenas guarda referências a objetos que
nasceram fora dele. No fluxo real do jogo, o item de recompensa é criado junto com o
monstro (pelo `GeradorDeMonstros`), vive no campo `itemDeRecompensa` do monstro e, após
a vitória, **migra** para o inventário do grupo — o mesmo objeto, mudando de dono, sem
ser destruído nem recriado. Isso caracteriza agregação: as partes existem
independentemente do todo. Outra agregação clara é a relação `Heroi` ◇ `Arma` (0..1): o
método `equipar` de `Heroi` (`src/main/java/rpg/modelo/personagem/Heroi.java`, linhas
49–53) recebe uma arma vinda do inventário e devolve a anterior, que retorna ao
inventário — a arma circula entre donos, provando que não pertence ao ciclo de vida de
nenhum deles.

### 3.8 Exceções customizadas

O projeto define uma hierarquia própria de exceções, com raiz abstrata e *checked*:

**Arquivo:** `src/main/java/rpg/excecao/JogoException.java`, linhas 10–14.

```java
public abstract class JogoException extends Exception {

    protected JogoException(String mensagem) {
        super(mensagem);
    }
```

A exceção é **criada** no modelo, no ponto exato em que a regra é violada — o Mago que
tenta canalizar a Cura Arcana sem mana suficiente:

**Arquivo:** `src/main/java/rpg/modelo/personagem/Mago.java`, linhas 44–52.

```java
    @Override
    public String usarHabilidadeEspecial(Personagem alvo) throws JogoException {
        if (mana < 6) {
            throw new ManaInsuficienteException(mana, 6);
        }
        mana -= 6;
        int curado = alvo.curar(15 + Sorte.rolar(6));
        return getNome() + " canaliza Cura Arcana em " + alvo.getNome() + " — recupera " + curado + " pontos de vida.";
    }
```

E é **tratada** na camada de apresentação, que a converte em um diálogo amigável ao
usuário — nunca em um erro na tela:

**Arquivo:** `src/main/java/rpg/gui/TelaDeBatalha.java`, linhas 177–189.

```java
    private void executar(AcaoDeTurno acao, Usavel item) {
        try {
            controlador.executarAcao(acao, item);
        } catch (ManaInsuficienteException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Mana insuficiente", JOptionPane.WARNING_MESSAGE);
            return;
        } catch (JogoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        atualizar();
        tratarFimDeBatalha();
    }
```

O trecho demonstra o ciclo completo: a exceção nasce onde a regra mora (no modelo),
atravessa serviço e controlador — que a propagam sem tratá-la, pois não saberiam o que
fazer com ela — e é capturada na tela, única camada capaz de decidir como avisar o
usuário. Como o `return` ocorre antes de qualquer avanço de estado, o turno do Mago é
preservado e o jogador escolhe outra ação. A raiz `JogoException` é *checked* de
propósito: o compilador obriga cada camada a decidir entre tratar e propagar. Vale
registrar o contraste deliberado com a `PocaoDeMana` usada em quem não canaliza mana,
que devolve apenas uma mensagem de "sem efeito": regra normal do jogo é resposta comum;
exceção fica reservada à situação de fato excepcional. As demais exceções da hierarquia
(`NomeDeHeroiInvalidoException`, `InventarioCheioException`, `PersistenciaException` e
`ArquivoCorrompidoException`) seguem o mesmo ciclo, cada uma com seu ponto de
lançamento e de tratamento.

### 3.9 Tipos enumerados (enum)

**Arquivo:** `src/main/java/rpg/modelo/combate/EstadoBatalha.java`, linhas 7–12.

```java
public enum EstadoBatalha {
    EM_ANDAMENTO,
    VITORIA,
    DERROTA,
    FUGA
}
```

**Arquivo:** `src/main/java/rpg/gui/TelaDeBatalha.java`, linhas 191–205 (uso).

```java
    private void tratarFimDeBatalha() {
        Batalha batalha = controlador.getBatalhaCorrente();
        switch (batalha.getEstado()) {
            case VITORIA -> tratarVitoria();
            case DERROTA -> {
                JOptionPane.showMessageDialog(this,
                        "O grupo foi derrotado, mas um andarilho os resgata e os leva de volta ao acampamento.",
                        "Derrota", JOptionPane.INFORMATION_MESSAGE);
                navegador.mostrarTela(Tela.INVENTARIO);
            }
            case FUGA -> navegador.mostrarTela(Tela.INVENTARIO);
            case EM_ANDAMENTO -> {
            }
        }
    }
```

O estado de uma batalha só pode assumir quatro valores, e o enum torna isso um fato
garantido pelo compilador — impossível existir um quinto estado, ao contrário do que
ocorreria com `String`s soltas ou com pares de flags booleanas como "acabou" e "venceu",
que admitem combinações sem sentido. No `switch` da tela, o compilador ainda verifica
que todos os casos foram cobertos. O projeto usa enums também em `TipoDeHeroi` (elimina
texto mágico entre a tela de criação, o serviço e o arquivo de save), `AcaoDeTurno`
(mapeia um para um os botões da batalha), `Raridade` (classifica e colore os itens),
`TipoDeEvento` (categoriza as linhas da Crônica) e `Tela` (identifica os cartões de
navegação da janela).

---

## 4 Uso de Bibliotecas

O projeto utiliza **exclusivamente a biblioteca padrão do Java (JDK 17)** — nenhuma
dependência externa foi adicionada. Três grupos de pacotes merecem destaque.

### 4.1 Interface gráfica: Swing e AWT (`javax.swing`, `java.awt`)

Toda a interface gráfica foi construída com Swing. Os principais recursos empregados:

- **`CardLayout`** em uma janela única: as cinco telas do jogo (inicial, criação de
  grupo, inventário, batalha e histórico) são cartões alternados pelo navegador de telas.
- **Componentes de formulário e listagem:** `JTextField` na criação do grupo
  (`rpg/gui/TelaCriacaoDeGrupo.java`), `JList` com modelo (`DefaultListModel`) e
  renderização própria no inventário (`rpg/gui/TelaDeInventario.java`), `JTable` no
  histórico (`rpg/gui/TelaDeHistorico.java`) e `JComboBox` na escolha de grupo salvo e
  de item a usar.
- **`JOptionPane`** como canal padrão de diálogo com o usuário: confirmações, avisos e
  todas as mensagens de exceção chegam por diálogos — nunca por erros no console.
- **`JTextPane` com `StyledDocument`** no painel da Crônica
  (`rpg/gui/PainelCronica.java`): permite colorir cada linha narrativa conforme o tipo
  de evento (ataque, habilidade, item, recompensa, sistema).
- **Pintura customizada:** a classe `BarraDeRecurso` (`rpg/gui/BarraDeRecurso.java`)
  estende `JPanel` e sobrescreve `paintComponent(Graphics)` para desenhar as barras de
  vida e de recurso com `Graphics2D` — um caso de herança e polimorfismo aplicado dentro
  da própria interface gráfica.

### 4.2 Persistência em arquivo: `java.nio`

A gravação e leitura dos saves usa a API moderna de arquivos do Java
(`java.nio.file`), em `rpg/persistencia/RepositorioDeGruposEmArquivoTexto.java`:

- **`Path` e `Files`**: `Files.createDirectories` garante a existência do diretório de
  saves; `Files.writeString` grava o arquivo completo (linha 52); `Files.readAllLines`
  lê o save linha a linha para o analisador (linha 67); `Files.deleteIfExists` exclui
  um grupo.
- **`DirectoryStream`** (linha 79) percorre o diretório `dados/grupos` filtrando por
  `*.txt` para montar a lista de grupos salvos exibida no botão "Continuar".
- **`StandardCharsets.UTF_8`** (`java.nio.charset`) fixa a codificação de todos os
  arquivos, evitando problemas de acentuação entre máquinas diferentes.
- No histórico (`rpg/persistencia/HistoricoDeBatalhas.java`, linhas 38–39),
  `Files.writeString` é usado com **`StandardOpenOption.CREATE` e
  `StandardOpenOption.APPEND`** para anexar uma linha por batalha sem reescrever o
  arquivo.

### 4.3 Datas e horários: `java.time`

O registro de cada batalha no histórico é datado com a API de tempo do Java
(`rpg/persistencia/HistoricoDeBatalhas.java`, linhas 21 e 31): **`LocalDateTime.now()`**
captura o momento da batalha e um **`DateTimeFormatter`** com o padrão
`yyyy-MM-dd HH:mm` o formata de maneira uniforme e legível na linha
`data;grupo;monstro;resultado;turnos`.

### 4.4 Estruturas de apoio: `java.util`

As coleções do Java sustentam o modelo: `List`/`ArrayList` guardam heróis, itens e
linhas da Crônica; `Map`/`LinkedHashMap` e `Set`/`HashSet` estruturam o analisador do
arquivo de save (pares chave–valor e controle de chaves consumidas). A classe
**`Random`** é usada em um único ponto do sistema, a utilitária `Sorte`
(`rpg/util/Sorte.java`), o que centraliza a aleatoriedade e permite fixar a semente das
rolagens no modo de demonstração (argumento `--demo`), tornando as partidas
reprodutíveis.

---

## 5 Manual do Usuário

### 5.1 Requisitos e execução

- **Requisito:** Java 17 ou superior instalado.
- **Compilar:** executar o script `scripts/compilar.sh` (Linux/macOS) ou
  `scripts/compilar.bat` (Windows).
- **Executar:** executar o script `scripts/executar.sh` ou `scripts/executar.bat`.
- O argumento opcional `--demo` inicia o jogo com rolagens de dado reprodutíveis, útil
  para apresentações.
- Os dados do jogo ficam na pasta `dados/`: um arquivo de texto por grupo salvo em
  `dados/grupos/` e o histórico de batalhas em `dados/historico.txt`.

### 5.2 Tela inicial

![Tela inicial](img/tela-inicial.png)

*Figura 3 — Tela inicial: título do jogo e menu com os quatro botões.*

A tela de abertura apresenta o título do jogo e quatro botões:

- **Nova aventura** — abre a tela de criação do grupo.
- **Continuar** — exibe a lista de grupos salvos; ao escolher um, o jogo carrega o
  progresso e abre o inventário. Se ainda não houver grupo salvo, um aviso é exibido.
- **Crônicas passadas** — abre o histórico de batalhas já disputadas.
- **Sair** — encerra o jogo.

### 5.3 Criação do grupo

![Tela de criação de grupo](img/tela-criacao.png)

*Figura 4 — Tela de criação de grupo: três cards de classe com os campos de nome.*

Nesta tela o jogador define o **nome do grupo** e o nome de cada um dos três heróis. Os
três cartões — Guerreiro, Mago e Arqueiro — mostram lado a lado os atributos e a
habilidade especial de cada classe, permitindo compará-las.

- **Forjar o grupo** — valida os nomes e cria o grupo. Nomes vazios, muito curtos ou de
  grupo já existente geram um aviso em diálogo, e nada é criado até a correção.
- **Voltar** — retorna à tela inicial sem criar nada.

> [SCREENSHOT: diálogo de nome inválido na criação do grupo]

Criado o grupo, ele é salvo automaticamente e o jogo segue para o inventário.

### 5.4 Inventário (base entre batalhas)

![Tela de inventário](img/tela-inventario.png)

*Figura 5 — Tela de inventário: status dos heróis, lista de itens e botões de ação.*

O inventário é a base do grupo entre as batalhas. À esquerda, a lista dos itens
compartilhados (até **8 espaços**), com a raridade indicada por cor; à direita, a
descrição do item selecionado. Os painéis superiores mostram o estado de cada herói:
nível, vida, recurso da classe e arma equipada.

- **Equipar** — disponível quando o item selecionado é uma arma; pergunta em qual herói
  equipar. A arma anterior, se houver, volta ao inventário.
- **Usar** — disponível para poções; pergunta o alvo e aplica o efeito (a Poção de Mana
  só surte efeito em magos — nos demais, "nada acontece").
- **Descartar** — remove o item selecionado definitivamente.
- **Descer à masmorra** — inicia a próxima batalha.
- **Voltar ao menu** — retorna à tela inicial (o progresso já está salvo).

### 5.5 Batalha

![Tela de batalha](img/tela-batalha.png)

*Figura 6 — Tela de batalha: heróis à esquerda, monstro à direita, Crônica ao centro e barra de ações.*

A batalha é disputada por rodadas. O painel central é a **Crônica**, que narra cada
acontecimento. A faixa "VEZ DE" indica qual herói age no momento; para cada herói vivo,
o jogador escolhe uma das quatro ações:

- **Atacar** — o ataque básico da classe do herói.
- **Habilidade** — o botão assume o nome da habilidade do herói da vez (Golpe Furioso,
  Cura Arcana ou Flecha Certeira). A Cura Arcana exige mana: sem mana suficiente, um
  aviso é exibido e o turno **não** é consumido.
- **Usar item** — abre a escolha de um consumível do inventário para usar no herói da vez.
- **Fugir** — após confirmação, encerra a batalha e retorna ao inventário.

Fechada a rodada dos heróis, o monstro age. Na vitória, o grupo recebe experiência e o
item deixado pelo monstro; se o inventário estiver cheio, o jogo oferece descartar um
item para abrir espaço ou abandonar a recompensa.

> [SCREENSHOT: diálogo de inventário cheio ao coletar a recompensa]

Em caso de derrota, o grupo é resgatado e desperta no acampamento com metade da vida —
a batalha pode ser tentada novamente. A vitória contra o **Dragão Ancestral** conclui o
jogo, com o diálogo de vitória final.

> [SCREENSHOT: diálogo de vitória final contra o Dragão Ancestral]

### 5.6 Histórico de batalhas

![Tela de histórico](img/tela-historico.png)

*Figura 7 — Tela de histórico: tabela com data, grupo, monstro, resultado e turnos.*

A tela lista todas as batalhas já disputadas por qualquer grupo, em uma tabela com as
colunas Data, Grupo, Monstro, Resultado e Turnos. O botão **Voltar** retorna à tela
inicial.

### 5.7 Salvamento automático

O jogador **não precisa salvar manualmente**: o jogo grava o progresso na criação do
grupo, ao final de cada batalha e a cada alteração de inventário (equipar, usar,
descartar, coletar recompensa). A linha "Progresso salvo." aparece na Crônica ao final
de cada batalha. Para retomar a aventura, basta abrir o jogo e usar **Continuar**. O
arquivo de save é texto simples, legível em qualquer editor; caso seja editado
manualmente e corrompido, o jogo informa o arquivo e o motivo exato do problema ao
tentar carregá-lo.

---

## 6 Conclusão e Trabalhos Futuros

O projeto atingiu o objetivo de construir um jogo completo — criação de grupo, batalhas
por turnos, inventário, persistência e histórico — que serve de demonstração viva dos
conceitos de orientação a objetos. As três hierarquias de herança (personagens, itens e
exceções), o polimorfismo observável na Crônica a cada rodada, o par
composição/agregação materializado no grupo e no inventário, as duas interfaces com
papéis distintos e o ciclo completo das exceções customizadas (criadas no modelo,
propagadas pelas camadas e tratadas na interface gráfica) mostram os conceitos não como
exemplos isolados, mas como decisões de projeto que sustentam um sistema real.

A arquitetura em camadas provou seu valor durante o desenvolvimento: o modelo pôde ser
construído e testado antes da interface gráfica existir, e a persistência atrás de
interface permite evoluir o armazenamento sem tocar no restante do sistema.

Durante o projeto, diversas ideias surgiram e foram **conscientemente deixadas fora do
escopo**, para preservar a qualidade do que foi entregue. Elas ficam registradas como
trabalhos futuros:

- **Loja** — um mercador entre batalhas, com moedas obtidas como recompensa, permitindo
  comprar e vender itens. A hierarquia de `Item` e o `Inventario` já comportam a
  extensão sem alteração estrutural.
- **Mapa de exploração** — substituir a sequência linear de batalhas por um mapa com
  caminhos alternativos, salas de tesouro e encontros opcionais.
- **Efeitos sonoros e música** — ambientação sonora para os ataques, as vitórias e a
  narrativa da Crônica.
- **Novos monstros** — ampliar o bestiário com novas subclasses de `Monstro`; graças ao
  polimorfismo, cada novo monstro exige apenas uma nova classe com seu próprio
  `atacar()`, sem alterar o serviço de batalha.
- **Novos meios de persistência** — uma implementação de `RepositorioDeGrupos` sobre
  banco de dados, demonstrando na prática o desacoplamento obtido com a interface.

O grupo conclui que a restrição deliberada de escopo — poucas funcionalidades, todas
completas e explicáveis — foi a decisão que mais contribuiu para a qualidade final do
trabalho.
