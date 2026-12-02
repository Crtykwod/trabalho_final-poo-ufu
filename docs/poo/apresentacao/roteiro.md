# Roteiro operacional da apresentação — A Crônica da Masmorra

> Documento de uso interno da equipe (8 alunos), para o dia da defesa. Não é o relatório
> nem o contrato de arquitetura — é o **script de palco**: quem fala, o que aparece na
> tela e o que dizer. Baseado em `docs/arquitetura.md` (§4 e §7) e `docs/poo/relatorio/relatorio.md`
> (§3), ajustado ao jogo **como ele foi construído** (não como foi planejado — as duas
> versões colidem em um ponto, marcado abaixo). Tempo total: **30 minutos**.

Substitua "Aluno 1".."Aluno 8" pelos nomes reais assim que a equipe fechar quem fica em
cada posição. A divisão por dupla já reflete o módulo que cada um implementou — mantenha
essa correspondência, é o que faz cada resposta soar segura na arguição.

---

## 1. Equipe e módulos

| Dupla | Alunos | Módulo (pacotes) | Domina na arguição |
|---|---|---|---|
| D1 | Aluno 1, Aluno 2 | `modelo.personagem` | as 2 hierarquias de `Personagem`/`Heroi`, `GrupoDeHerois`, o enum `TipoDeHeroi` |
| D2 | Aluno 3, Aluno 4 | `modelo.item` + `modelo.combate` | `Item`/`Arma`/poções, `Inventario`, `Usavel`, `Batalha`/`Cronica`, enums de combate |
| D3 | Aluno 5, Aluno 6 | `excecao` + `persistencia` + `servico` | a hierarquia de `JogoException`, o parser do save, `ServicoDeBatalha`/`ServicoDeGrupos` |
| D4 | Aluno 7, Aluno 8 | `controlador` + `gui` + `app` | `ControladorDeJogo`, as 5 telas, `Navegador`, `Principal` |

**Operador único de teclado/mouse: Aluno 8.** Do primeiro slide ao último, é Aluno 8 quem
clica — ninguém troca de lugar no meio da fala. Quem está falando aponta ("abre o
`Guerreiro.java`"), Aluno 8 abre. Isso é o que evita os 20 segundos mortos de "deixa eu
sentar" que sobram do tempo de resposta a perguntas. Exceção: nos 6 minutos de tour de
código (minuto 21–27), cada dupla pode se aproximar rapidamente para apontar a própria
tela, mas Aluno 8 continua controlando o que está aberto.

---

## 2. Checklist do dia

Fazer **nessa ordem**, com pelo menos 1 hora de folga antes do horário marcado:

1. **Testar no projetor real** da sala, não só no notebook. Abrir o jogo já projetado e
   olhar da última fileira: se a Crônica ou os números das barras não derem para ler,
   subir a fonte/contraste ali mesmo (não deixar para depois).
2. **Fonte mínima 14** em qualquer slide de código ou de UML mostrado à parte (o "tour de
   código" projeta arquivo `.java` inteiro — se o editor usado no dia tiver zoom, deixar
   pré-ajustado antes de começar, não durante a fala).
3. **Rodar `scripts/executar.sh --demo`** (ou `executar.bat --demo` no Windows) uma vez
   antes de todo mundo entrar na sala, para confirmar que compila e abre limpo na máquina
   e no JDK que serão usados na hora H. O `--demo` fixa a semente de `Sorte`: as rolagens
   ficam reprodutíveis, sem depender de sorte na apresentação.
4. **Ter um grupo avançado pré-salvo** (plano B — ver seção 6): jogar uma partida completa
   até vencer o Goblin e o Golem antes do dia, deixando o arquivo em `dados/grupos/`.
   Confirmar que ele aparece em "Continuar" antes de fechar o notebook.
5. **Gravar o vídeo da demo completa na véspera** (plano C — ver seção 6), com áudio da
   narração de quem apresentaria ao vivo. Guardar o arquivo em local que abra sem
   internet.
6. Conferir que a pasta `dados/` existe e tem o grupo do passo 4 — ela não vem no
   repositório (é gerada em tempo de execução), então em notebook "limpo" ela pode não
   existir ainda.
7. Fechar qualquer outra janela/aba antes de começar: a tela do jogo deve ser a única
   coisa visível.
8. Cada dupla revisa **em voz alta**, uma vez, a fala da própria seção 5 (tour de código)
   e as respostas da seção 7 que lhe cabem — não precisa decorar, precisa não travar.

---

## 3. Roteiro minuto a minuto

Tempos somam os 30 minutos corridos: **abertura 3 min · demo ao vivo 18 min · tour de
código 6 min · perguntas 3 min** (o parágrafo-resumo do contrato de arquitetura arredonda
esses blocos de forma um pouco diferente — a tabela abaixo é a versão que realmente fecha
em 30 minutos e é a que vale). As falas são **apoio**, não script decorado — dizer com as
próprias palavras, mantendo a ideia.

| Min | Quem fala | O que faz na tela | O que diz (apoio) |
|---|---|---|---|
| 0:00–1:30 | Aluno 1 | Abre no diagrama de classes (`docs/uml/diagrama-classes.png`) | "Somos 8, dividimos o jogo em 4 módulos. Esse diagrama tem 3 tipos de seta: triângulo vazado é herança, losango cheio é composição, losango vazado é agregação — vão aparecer nas próximas telas." |
| 1:30–3:00 | Aluno 8 | Troca para o diagrama de pacotes (`docs/uml/diagrama-pacotes.png`) | "Modelo não conhece Swing nem arquivo. Controlador é a única porta de entrada da GUI pros serviços. Quem trata exceção é sempre a tela, nunca o modelo." |
| 3:00–5:00 | Opera: Aluno 8. Fala: Aluno 6 (D3) | Roda `scripts/executar.sh --demo`; na Criação de Grupo, envia o formulário com o nome de um herói vazio | "Isso dispara `NomeDeHeroiInvalidoException`, lançada lá no `ServicoDeGrupos`. Ela é tratada aqui na tela com um diálogo — o jogador nunca vê stack trace." |
| 5:00–8:00 | Opera: Aluno 8. Fala: Aluno 2 (D1) | Preenche "Os Intrépidos" / Brutus (Guerreiro) / Merlin (Mago) / Sylvan (Arqueiro); aponta os 3 cards lado a lado | "Os três cards mostram atributos e habilidade diferentes porque são 3 classes que herdam de `Heroi`. `TipoDeHeroi` é enum — não tem como criar uma classe inválida por engano de string." |
| 8:00–12:00 | Opera: Aluno 8. Fala: Aluno 3 e Aluno 4 (D2) | Batalha contra o Goblin: uma rodada completa (Guerreiro ataca, Mago ataca, Arqueiro ataca), depois um Golpe Furioso, depois a vitória | Aluno 3: "Reparem na Crônica: os três heróis chamaram o mesmo `atacar()` e cada um narrou diferente — golpe de espada, bola de fogo, flechada. É a mesma chamada, três comportamentos." Aluno 4: "A recompensa nasce dentro do Goblin e migra pro inventário do grupo na vitória — o mesmo objeto Item, sem recriar. E vejam o rodapé: 'Progresso salvo', ninguém precisou clicar em nada." |
| 12:00–14:00 | Opera: Aluno 8. Fala: Aluno 3 (D2) | Na tela de Inventário: equipa a Espada Curta em Brutus; usa a Poção de Cura em alguém | "Equipar tira a arma do inventário e bota no herói — trocar devolve a antiga pro inventário. Usar poção chama `usar()` da interface `Usavel`; cura e mana implementam cada uma do seu jeito." |
| 14:00–16:00 | Opera: Aluno 8. Fala: Aluno 5 (D3) | Fecha o jogo, reabre, clica em Continuar, carrega "Os Intrépidos"; abre o arquivo `dados/grupos/os-intrepidos.txt` num editor de texto simples | "Tudo voltou — nível, vida, arma, inventário. O save é `chave=valor`, escrito por nós, dá pra ler e até editar à mão. Isso existe atrás de uma interface, `RepositorioDeGrupos` — trocar por banco de dados é escrever uma classe nova, não mexe em mais nada." |
| 16:00–19:00 | Opera: Aluno 8. Fala: Aluno 2 (D1) depois Aluno 6 (D3) | Desce para a batalha contra o Golem: Mago ataca com Bola de Fogo até a mana esvaziar, tenta Cura Arcana sem mana, depois o Arqueiro usa Flecha Certeira | Aluno 2: "Sem mana, o Mago ainda ataca — golpe fraco de cajado, com aviso na Crônica. Isso é regra normal, não é erro." Aluno 6: "Mas Cura Arcana sem mana **lança** `ManaInsuficienteException` — vejam o diálogo. O turno não foi consumido, dá pra escolher outra ação. A diferença é de propósito: regra do jogo vira mensagem, situação de fato excepcional vira exceção." |
| 19:00–21:00 | Opera: Aluno 8. Fala: Aluno 6 (D3) depois Aluno 7 (D4) | Lota os 8 espaços do inventário e tenta coletar mais um item; depois abre a tela de Histórico | Aluno 6: "Inventário cheio lança `InventarioCheioException` — o jogo oferece descartar um item ou abandonar a recompensa, nunca trava." Aluno 7: "O histórico é outro card do mesmo `CardLayout`; toda tela aqui só enxerga a interface `Navegador` e o enum `Tela`, nunca a janela de verdade." |
| 21:00–22:30 | D1 (Aluno 1 / Aluno 2) | Abre `Personagem.java` e `Guerreiro.java` | ver seção 5 |
| 22:30–24:00 | D2 (Aluno 3 / Aluno 4) | Abre `Usavel.java` + `PocaoDeCura.java` e `Inventario.java` | ver seção 5 |
| 24:00–25:30 | D3 (Aluno 5 / Aluno 6) | Abre `ServicoDeBatalha.java` e `JogoException.java` + `Mago.java` | ver seção 5 |
| 25:30–27:00 | D4 (Aluno 7 / Aluno 8) | Abre `Navegador.java` e `TelaDeBatalha.java` | ver seção 5 |
| 27:00–30:00 | Todos (quem a pergunta apontar responde primeiro; qualquer um pode complementar) | Volta ao diagrama de classes; abre para perguntas | "Voltando aqui: tudo que apareceu na tela — o `atacar()`, o inventário, o save, as exceções — está nesse diagrama. Perguntas?" |

---

## 4. Divisão por dupla e trecho canônico do tour de código

Cada aluno tem **~45 segundos** (90 s por dupla) para: abrir o arquivo, ler 2–3 linhas em
voz alta e dizer 1 frase de por quê aquilo é o conceito. Não ler o arquivo inteiro.

### D1 — `modelo.personagem` (Aluno 1, Aluno 2)

**Aluno 1 — Encapsulamento.** `src/main/java/rpg/modelo/personagem/Personagem.java`,
linhas 16–28 e 36–46.

```java
private final String nome;
private int pontosDeVida;
private int pontosDeVidaMax;
private int forca;
...
public void receberDano(int dano) {
    pontosDeVida = Math.max(0, pontosDeVida - dano);
}
```

Fala: "Tudo privado. Vida só muda por `receberDano`/`curar`, que garantem que nunca fica
negativa nem passa do máximo. Não existe `setPontosDeVida` — de propósito."

**Aluno 2 — Herança.** `src/main/java/rpg/modelo/personagem/Guerreiro.java`, linhas 11–27.

```java
public class Guerreiro extends Heroi {
    private int vigor;
    private int vigorMax;

    public Guerreiro(String nome) {
        super(nome, 50, 8);
        ...
    }
    @Override
    public String atacar(Personagem alvo) { ... }
```

Fala: "`Personagem` → `Heroi` → `Guerreiro`, três níveis. O `super(...)` reaproveita a
construção da superclasse; o `Guerreiro` só acrescenta o `vigor` e o jeito próprio de
atacar."

### D2 — `modelo.item` + `modelo.combate` (Aluno 3, Aluno 4)

**Aluno 3 — Interface.** `src/main/java/rpg/modelo/item/Usavel.java`, linhas 10–14, e
`src/main/java/rpg/modelo/item/PocaoDeCura.java`, linhas 6 e 19–27.

```java
public interface Usavel {
    String usar(Personagem alvo);
}
...
public class PocaoDeCura extends Item implements Usavel {
    @Override
    public String usar(Personagem alvo) { ... }
```

Fala: "`PocaoDeCura` herda de `Item` — o que ela **é** — e implementa `Usavel` — o que ela
**sabe fazer**. `PocaoDeMana` implementa a mesma interface de outro jeito. Quem consome um
`Usavel` no serviço de batalha não sabe qual poção é."

**Aluno 4 — Agregação.** `src/main/java/rpg/modelo/item/Inventario.java`, linhas 20 e
27–32.

```java
private final List<Item> itens = new ArrayList<>();

public void adicionar(Item item) throws InventarioCheioException {
    if (estaCheio()) {
        throw new InventarioCheioException(item.getNome(), CAPACIDADE);
    }
    itens.add(item);
}
```

Fala: "O inventário não cria item nenhum, só guarda referência. O item de recompensa
nasce no monstro e migra pra cá — mesmo objeto, dono novo. Isso é agregação: a parte
existe independente do todo."

### D3 — `excecao` + `persistencia` + `servico` (Aluno 5, Aluno 6)

**Aluno 5 — Polimorfismo.** `src/main/java/rpg/servico/ServicoDeBatalha.java`, linhas
43–52.

```java
Heroi heroi = batalha.heroiDaVez();
switch (acao) {
    case ATACAR ->
        batalha.getCronica().adicionar(heroi.atacar(batalha.getMonstro()), TipoDeEvento.ATAQUE);
    ...
```

Fala: "Esse `heroi.atacar(...)` é chamado sem saber se é Guerreiro, Mago ou Arqueiro — a
decisão de qual código roda é em tempo de execução. `atacar()` tem 6 implementações no
projeto todo: 3 heróis, 3 monstros. Criar um herói novo não muda essa linha."

**Aluno 6 — Exceções (onde nascem).** `src/main/java/rpg/excecao/JogoException.java`,
linhas 10–14, e `src/main/java/rpg/modelo/personagem/Mago.java`, linhas 44–52.

```java
public abstract class JogoException extends Exception {
    protected JogoException(String mensagem) { super(mensagem); }
...
public String usarHabilidadeEspecial(Personagem alvo) throws JogoException {
    if (mana < 6) {
        throw new ManaInsuficienteException(mana, 6);
    }
```

Fala: "`JogoException` é a raiz, abstrata e *checked* — o compilador obriga cada camada a
decidir entre tratar e propagar. A exceção nasce aqui, no Mago, no exato ponto onde a
regra é violada. Ela viaja por serviço e controlador sem ser tratada — só a tela decide o
que fazer com ela." *(gancho para a fala de Aluno 8, que mostra onde ela é tratada)*

### D4 — `controlador` + `gui` + `app` (Aluno 7, Aluno 8)

**Aluno 7 — a terceira interface.** `src/main/java/rpg/gui/Navegador.java`, arquivo
inteiro (14 linhas).

```java
public interface Navegador {
    void mostrarTela(Tela tela);
}
```

Fala: "Essa é a terceira interface do projeto — `Usavel`, `RepositorioDeGrupos` e essa
aqui, `Navegador`. Cada tela conhece só isso e o enum `Tela`, nunca a `JanelaPrincipal`
de verdade. Trocar o jeito de navegar não obriga a mexer em nenhuma tela."

**Aluno 8 — Exceções (onde são tratadas) + enum.**
`src/main/java/rpg/gui/TelaDeBatalha.java`, linhas 177–189.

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
```

Fala: "Fechando o ciclo que Aluno 6 começou: nasce no Mago, atravessa serviço e
controlador sem tratamento, e é pega exatamente aqui — a única camada que decide como
avisar o jogador. Nunca aparece stack trace na tela. E o `switch` de estado da batalha
logo abaixo usa o enum `EstadoBatalha`: só 4 valores possíveis, o compilador cobra que
todos os casos estejam cobertos."

---

## 5. Banco de respostas ensaiadas

Perguntas que a banca costuma fazer — ensaiar em voz alta pelo menos uma vez cada. Dono
sugerido é quem responde primeiro; qualquer outro aluno pode complementar.

| Pergunta provável | Resposta curta | Dono |
|---|---|---|
| Por que salvar em texto e não em banco de dados ou serialização (`Serializable`)? | Texto é 100% explicável — nós escrevemos o parser, sabemos exatamente o que cada linha significa. Serialização é caixa-preta. E como o salvamento está atrás da interface `RepositorioDeGrupos`, trocar por banco depois é só escrever uma classe nova. | D3 (Aluno 5) |
| Qual a diferença entre composição e agregação no projeto? | Frase-guia: quem cria e morre junto é composição; quem só referencia é agregação. `GrupoDeHerois` cria seu `Inventario` no próprio construtor (composição); o inventário só guarda itens criados fora dele, como o loot do monstro (agregação). | D1 (Aluno 1/2), reforçado por D2 (Aluno 4) |
| Por que a Poção de Mana usada num herói que não é Mago não lança exceção? | Porque não é uma situação excepcional, é uma regra normal do jogo: "sem efeito" é resposta esperada. Exceção fica reservada para o que é de fato anômalo, como a Cura Arcana sem mana. | D2 (Aluno 3) |
| Onde o programa começa? | `rpg.app.Principal`, método `main`. Ele monta repositório, serviços e controlador, e abre a janela dentro de `SwingUtilities.invokeLater` — tudo roda no EDT. O `--demo` fixa a semente de `Sorte` ali mesmo. | D4 (Aluno 7/8) |
| Por que as exceções do jogo são *checked* e não *unchecked*? | Porque queremos que o compilador force cada camada a decidir: tratar ali ou declarar `throws` e propagar. Isso impede alguém esquecer de lidar com "mana insuficiente" ou "inventário cheio" sem perceber. | D3 (Aluno 6) |
| Quantas interfaces o projeto tem e para que serve cada uma? | **Três.** `Usavel` é regra de domínio — como um consumível se comporta ao ser usado. `RepositorioDeGrupos` desacopla a camada de persistência do resto. `Navegador` desacopla a navegação: as telas só conhecem essa interface e o enum `Tela`, nunca a `JanelaPrincipal`. | D2 (Usavel) → D3 (RepositorioDeGrupos) → D4 (Navegador) |
| Por que o grupo é sempre 1 Guerreiro + 1 Mago + 1 Arqueiro, e não escolhido livremente? | Decisão de escopo: com um de cada classe garantimos que toda rodada de batalha mostra as 3 implementações de `atacar()` ao mesmo tempo — é o polimorfismo visível ao vivo, sem depender de o jogador escolher "certo". | D1 (Aluno 1/2) |
| O que acontece se o grupo perder uma batalha? | Não é fim de jogo: o grupo é resgatado e acorda no acampamento com metade da vida, podendo repetir a batalha. `EstadoBatalha.DERROTA` manda a tela de volta pro inventário, igual a uma fuga. | D4 (Aluno 7/8) |
| Por que não usar `Thread.sleep` ou uma thread própria pro jogo? | Os turnos são 100% síncronos, resolvidos no clique do jogador, dentro do EDT. O único `javax.swing.Timer` do projeto é cosmético (efeito de texto da Crônica) e pode ser desligado sem afetar a lógica. Isso evita travar a interface e evita bug de concorrência, que não é o foco da disciplina aqui. | D4 (Aluno 7/8) |

---

## 6. Plano B e Plano C

**Quando acionar:** se algo quebrar durante a demo ao vivo (erro inesperado, projetor sem
refletir a tela, rede do laboratório interferindo em algo, etc.), **não tentar debugar na
frente da banca**. Trocar de plano imediatamente e seguir narrando.

- **Plano B — grupo avançado pré-salvo.** Um grupo "Os Intrépidos" já vencedor do Goblin
  e do Golem, salvo em `dados/grupos/` antes da apresentação (checklist, item 4). Se a
  criação do grupo ou a primeira batalha falhar ao vivo, pular direto para **Continuar**
  com esse grupo e seguir o roteiro a partir do minuto 14 (persistência) ou 16 (batalha
  contra o Golem) — o restante da história ainda apresenta polimorfismo, a 2ª exceção e o
  inventário cheio.
- **Plano C — vídeo gravado.** Gravação completa da demo, feita na véspera, com a mesma
  narração que seria dita ao vivo (checklist, item 5). Se o ambiente falhar de vez
  (notebook não liga, projetor não reconhece nada), o vídeo substitui os 18 minutos de
  demo ao vivo — o tour de código e as respostas continuam normalmente, porque não
  dependem do jogo rodando.
- **Se só uma parte falhar** (por exemplo, uma tela trava mas o resto funciona): seguir em
  frente, dizer em uma frase o que deveria ter acontecido, e continuar no próximo ponto do
  roteiro. Nunca reiniciar o app do zero em busca de sorte — isso consome os minutos do
  grupo seguinte na frente da banca.

---

## 7. Regras de palco (não escritas no contrato, mas valem)

- Ninguém lê a Crônica em silêncio — sempre em voz alta, é o momento em que o polimorfismo
  vira som na sala.
- Quando alguém não estiver falando, olha pra tela, não pro celular.
- Se a banca perguntar algo fora do módulo de quem está com a palavra, quem sabe responde
  — não empurrar a pergunta esperando o "dono" certo.
- Cronometrar os dois ensaios prévios com um relógio visível; se o tour de código estourar
  os 6 minutos, é sinal de cortar frase, não de falar mais rápido.
