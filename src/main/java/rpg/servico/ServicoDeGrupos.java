package rpg.servico;

import java.util.ArrayList;
import java.util.List;

import rpg.excecao.JogoException;
import rpg.excecao.NomeDeHeroiInvalidoException;
import rpg.excecao.PersistenciaException;
import rpg.modelo.item.Arma;
import rpg.modelo.item.Item;
import rpg.modelo.item.PocaoDeCura;
import rpg.modelo.item.PocaoDeMana;
import rpg.modelo.item.Raridade;
import rpg.modelo.item.Usavel;
import rpg.modelo.personagem.Arqueiro;
import rpg.modelo.personagem.GrupoDeHerois;
import rpg.modelo.personagem.Guerreiro;
import rpg.modelo.personagem.Heroi;
import rpg.modelo.personagem.Mago;
import rpg.modelo.personagem.Personagem;
import rpg.persistencia.RepositorioDeGrupos;

/**
 * Regras de criação e gestão do grupo de heróis: validação de nomes, criação
 * do trio inicial com o inventário base, equipar/trocar arma, uso de itens e
 * as delegações de persistência ao {@link RepositorioDeGrupos}.
 */
public class ServicoDeGrupos {

    private static final int TAMANHO_MINIMO_DO_NOME = 3;

    private final RepositorioDeGrupos repositorio;

    public ServicoDeGrupos(RepositorioDeGrupos repositorio) {
        this.repositorio = repositorio;
    }

    /**
     * Cria o grupo com um Guerreiro, um Mago e um Arqueiro, entrega o
     * inventário inicial (2 Poções de Cura e 1 Poção de Mana) e salva
     * automaticamente.
     */
    public GrupoDeHerois criar(String nomeGrupo, String nomeGuerreiro, String nomeMago, String nomeArqueiro)
            throws JogoException {
        String nomeGrupoValidado = validarNomeDoGrupo(nomeGrupo);
        String nomeGuerreiroValidado = validarNome("Guerreiro", nomeGuerreiro);
        String nomeMagoValidado = validarNome("Mago", nomeMago);
        String nomeArqueiroValidado = validarNome("Arqueiro", nomeArqueiro);

        if (repositorio.existe(nomeGrupoValidado)) {
            throw new NomeDeHeroiInvalidoException("Já existe um grupo chamado " + nomeGrupoValidado + ".");
        }

        List<Heroi> herois = new ArrayList<>();
        herois.add(new Guerreiro(nomeGuerreiroValidado));
        herois.add(new Mago(nomeMagoValidado));
        herois.add(new Arqueiro(nomeArqueiroValidado));

        GrupoDeHerois grupo = new GrupoDeHerois(nomeGrupoValidado, herois);
        grupo.getInventario().adicionar(new PocaoDeCura("Poção de Cura", Raridade.COMUM, 20));
        grupo.getInventario().adicionar(new PocaoDeCura("Poção de Cura", Raridade.COMUM, 20));
        grupo.getInventario().adicionar(new PocaoDeMana("Poção de Mana", Raridade.COMUM, 10));

        repositorio.salvar(grupo);
        return grupo;
    }

    /**
     * Equipa a arma nova no herói. A arma anterior, se houver, volta ao
     * inventário — o espaço liberado pela arma que acabou de sair garante
     * que sempre há lugar para ela.
     */
    public void equipar(GrupoDeHerois grupo, Heroi heroi, Arma arma) throws JogoException {
        grupo.getInventario().remover(arma);
        Arma anterior = heroi.equipar(arma);
        if (anterior != null) {
            grupo.getInventario().adicionar(anterior);
        }
    }

    /**
     * Usa um consumível no alvo e o remove do inventário do grupo.
     *
     * <p>Premissa da assinatura: no jogo, todo {@link Usavel} também é um
     * {@link Item} — só poções implementam a interface — daí o cast
     * explícito para removê-lo do inventário.</p>
     */
    public String usarItem(GrupoDeHerois grupo, Usavel usavel, Personagem alvo) {
        String narrativa = usavel.usar(alvo);
        grupo.getInventario().remover((Item) usavel);
        return narrativa;
    }

    /** Descarta um item do inventário compartilhado sem usá-lo. */
    public void descartar(GrupoDeHerois grupo, Item item) {
        grupo.getInventario().remover(item);
    }

    public void salvar(GrupoDeHerois grupo) throws PersistenciaException {
        repositorio.salvar(grupo);
    }

    public GrupoDeHerois carregar(String nome) throws PersistenciaException {
        return repositorio.carregar(nome);
    }

    public List<String> listarNomes() throws PersistenciaException {
        return repositorio.listarNomes();
    }

    public void excluir(String nome) throws PersistenciaException {
        repositorio.excluir(nome);
    }

    /**
     * Valida o nome do grupo com as mesmas regras de um nome de herói e
     * ainda exige ao menos uma letra ou dígito — um nome só de símbolos
     * geraria um slug vazio e colidiria com o arquivo de outro grupo.
     */
    private String validarNomeDoGrupo(String nomeGrupo) throws NomeDeHeroiInvalidoException {
        String nomeValidado = validarNome("grupo", nomeGrupo);
        if (nomeValidado.chars().noneMatch(Character::isLetterOrDigit)) {
            throw new NomeDeHeroiInvalidoException("O nome do grupo deve conter ao menos uma letra ou dígito.");
        }
        return nomeValidado;
    }

    /** Nome vazio, com menos de {@value #TAMANHO_MINIMO_DO_NOME} caracteres ou contendo {@code ;} é inválido. */
    private String validarNome(String rotulo, String nome) throws NomeDeHeroiInvalidoException {
        String nomeAparado = nome == null ? "" : nome.trim();
        if (nomeAparado.isEmpty()) {
            throw new NomeDeHeroiInvalidoException("O nome do " + rotulo + " não pode ser vazio.");
        }
        if (nomeAparado.length() < TAMANHO_MINIMO_DO_NOME) {
            throw new NomeDeHeroiInvalidoException(
                    "O nome do " + rotulo + " deve ter ao menos " + TAMANHO_MINIMO_DO_NOME + " caracteres.");
        }
        if (nomeAparado.contains(";")) {
            throw new NomeDeHeroiInvalidoException("O nome do " + rotulo + " não pode conter ';'.");
        }
        return nomeAparado;
    }
}
