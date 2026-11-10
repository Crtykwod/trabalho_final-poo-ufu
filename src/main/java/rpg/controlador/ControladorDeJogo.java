package rpg.controlador;

import java.util.List;

import rpg.excecao.JogoException;
import rpg.excecao.PersistenciaException;
import rpg.modelo.combate.AcaoDeTurno;
import rpg.modelo.combate.Batalha;
import rpg.modelo.combate.EstadoBatalha;
import rpg.modelo.combate.TipoDeEvento;
import rpg.modelo.item.Arma;
import rpg.modelo.item.Item;
import rpg.modelo.item.Usavel;
import rpg.modelo.personagem.GrupoDeHerois;
import rpg.modelo.personagem.Heroi;
import rpg.modelo.personagem.Monstro;
import rpg.modelo.personagem.Personagem;
import rpg.persistencia.HistoricoDeBatalhas;
import rpg.servico.GeradorDeMonstros;
import rpg.servico.ServicoDeBatalha;
import rpg.servico.ServicoDeGrupos;

/**
 * Fachada única entre a GUI e as camadas de serviço/persistência: dona do
 * estado da sessão — grupo ativo e batalha corrente — e responsável por
 * orquestrar criação, carga, batalha, itens, histórico e o auto-save.
 *
 * <p>Não conhece Swing e não trata exceções: toda {@link JogoException}
 * propaga para as telas, que decidem como exibi-la.</p>
 */
public class ControladorDeJogo {

    private final ServicoDeGrupos servicoDeGrupos;
    private final ServicoDeBatalha servicoDeBatalha;
    private final GeradorDeMonstros geradorDeMonstros;
    private final HistoricoDeBatalhas historico;

    private GrupoDeHerois grupoAtivo;
    private Batalha batalhaCorrente;

    public ControladorDeJogo(ServicoDeGrupos servicoDeGrupos, ServicoDeBatalha servicoDeBatalha,
            GeradorDeMonstros geradorDeMonstros, HistoricoDeBatalhas historico) {
        this.servicoDeGrupos = servicoDeGrupos;
        this.servicoDeBatalha = servicoDeBatalha;
        this.geradorDeMonstros = geradorDeMonstros;
        this.historico = historico;
    }

    /** Cria o grupo pelo serviço e o torna o grupo ativo da sessão. */
    public void criarGrupo(String nomeGrupo, String nomeGuerreiro, String nomeMago, String nomeArqueiro)
            throws JogoException {
        grupoAtivo = servicoDeGrupos.criar(nomeGrupo, nomeGuerreiro, nomeMago, nomeArqueiro);
    }

    public List<String> listarGruposSalvos() throws PersistenciaException {
        return servicoDeGrupos.listarNomes();
    }

    /** Carrega o grupo salvo e o torna o grupo ativo da sessão. */
    public void carregarGrupo(String nome) throws PersistenciaException {
        grupoAtivo = servicoDeGrupos.carregar(nome);
    }

    public GrupoDeHerois getGrupoAtivo() {
        return grupoAtivo;
    }

    public Batalha getBatalhaCorrente() {
        return batalhaCorrente;
    }

    public boolean temGrupoAtivo() {
        return grupoAtivo != null;
    }

    /** Gera o próximo monstro a partir das batalhas vencidas e abre a batalha. */
    public Batalha iniciarProximaBatalha() {
        Monstro monstro = geradorDeMonstros.gerarParaBatalha(grupoAtivo.getBatalhasVencidas());
        batalhaCorrente = servicoDeBatalha.iniciar(grupoAtivo, monstro);
        return batalhaCorrente;
    }

    /**
     * Delega a ação ao serviço de batalha. Se a transição para um estado
     * terminal ocorrer nesta chamada, finaliza a batalha (histórico e
     * auto-save); se a batalha já estava terminada antes da chamada, não
     * repete a finalização.
     */
    public void executarAcao(AcaoDeTurno acao, Usavel item) throws JogoException {
        EstadoBatalha estadoAntes = batalhaCorrente.getEstado();
        servicoDeBatalha.executarAcaoDoHeroi(batalhaCorrente, acao, item);
        EstadoBatalha estadoDepois = batalhaCorrente.getEstado();
        if (estadoAntes == EstadoBatalha.EM_ANDAMENTO && estadoDepois != EstadoBatalha.EM_ANDAMENTO) {
            finalizarBatalha(estadoDepois);
        }
    }

    private void finalizarBatalha(EstadoBatalha estadoFinal) throws JogoException {
        String resultado = switch (estadoFinal) {
            case VITORIA -> "Vitória";
            case DERROTA -> "Derrota";
            case FUGA -> "Fuga";
            default -> throw new IllegalStateException("Estado de batalha inesperado: " + estadoFinal);
        };
        historico.registrar(grupoAtivo.getNome(), batalhaCorrente.getMonstro().getNome(), resultado,
                batalhaCorrente.getRodada());

        if (estadoFinal == EstadoBatalha.DERROTA) {
            grupoAtivo.despertarNoAcampamento();
            batalhaCorrente.getCronica().adicionar(
                    "O grupo desperta no acampamento, resgatado por um andarilho.", TipoDeEvento.SISTEMA);
        }

        servicoDeGrupos.salvar(grupoAtivo);
        batalhaCorrente.getCronica().adicionar("Progresso salvo.", TipoDeEvento.SISTEMA);
    }

    /** Coleta o loot pendente da batalha corrente e salva de novo — o loot muda o inventário. */
    public String coletarLoot() throws JogoException {
        String narrativa = servicoDeBatalha.coletarLoot(batalhaCorrente);
        servicoDeGrupos.salvar(grupoAtivo);
        return narrativa;
    }

    public void abandonarLoot() {
        servicoDeBatalha.abandonarLoot(batalhaCorrente);
    }

    /**
     * {@code true} quando o grupo venceu o último monstro da masmorra (o
     * Dragão Ancestral). O total vem do gerador, a única fonte da sequência.
     */
    public boolean venceuOJogo() {
        return grupoAtivo != null && grupoAtivo.getBatalhasVencidas() >= geradorDeMonstros.totalDeBatalhas();
    }

    public String usarItemForaDeBatalha(Usavel usavel, Personagem alvo) throws JogoException {
        String narrativa = servicoDeGrupos.usarItem(grupoAtivo, usavel, alvo);
        servicoDeGrupos.salvar(grupoAtivo);
        return narrativa;
    }

    public void equiparArma(Heroi heroi, Arma arma) throws JogoException {
        servicoDeGrupos.equipar(grupoAtivo, heroi, arma);
        servicoDeGrupos.salvar(grupoAtivo);
    }

    public void descartarItem(Item item) throws JogoException {
        servicoDeGrupos.descartar(grupoAtivo, item);
        servicoDeGrupos.salvar(grupoAtivo);
    }

    public List<String> lerHistorico() throws PersistenciaException {
        return historico.lerLinhas();
    }
}
