package rpg.app;

import java.nio.file.Path;
import java.util.Arrays;

import javax.swing.SwingUtilities;

import rpg.controlador.ControladorDeJogo;
import rpg.gui.JanelaPrincipal;
import rpg.persistencia.HistoricoDeBatalhas;
import rpg.persistencia.RepositorioDeGrupos;
import rpg.persistencia.RepositorioDeGruposEmArquivoTexto;
import rpg.servico.GeradorDeMonstros;
import rpg.servico.ServicoDeBatalha;
import rpg.servico.ServicoDeGrupos;
import rpg.util.Sorte;

/**
 * Ponto de entrada do jogo: monta o repositório, os serviços e o
 * controlador, e abre a {@link JanelaPrincipal} no EDT via {@code
 * SwingUtilities.invokeLater}. O argumento {@code --demo} fixa a semente de
 * {@link Sorte} — demonstração sem depender de sorte nas rolagens.
 */
public final class Principal {

    private static final long SEMENTE_DEMO = 20260717L;

    private Principal() {
    }

    public static void main(String[] args) {
        if (Arrays.asList(args).contains("--demo")) {
            Sorte.fixarSemente(SEMENTE_DEMO);
        }

        RepositorioDeGrupos repositorio = new RepositorioDeGruposEmArquivoTexto(Path.of("dados", "grupos"));
        HistoricoDeBatalhas historico = new HistoricoDeBatalhas(Path.of("dados", "historico.txt"));
        ServicoDeGrupos servicoDeGrupos = new ServicoDeGrupos(repositorio);
        ServicoDeBatalha servicoDeBatalha = new ServicoDeBatalha();
        GeradorDeMonstros geradorDeMonstros = new GeradorDeMonstros();
        ControladorDeJogo controlador =
                new ControladorDeJogo(servicoDeGrupos, servicoDeBatalha, geradorDeMonstros, historico);

        SwingUtilities.invokeLater(() -> new JanelaPrincipal(controlador).setVisible(true));
    }
}
