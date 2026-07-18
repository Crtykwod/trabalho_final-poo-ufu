package rpg.persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import rpg.excecao.ArquivoCorrompidoException;
import rpg.excecao.InventarioCheioException;
import rpg.excecao.PersistenciaException;
import rpg.modelo.item.Arma;
import rpg.modelo.item.Item;
import rpg.modelo.item.PocaoDeCura;
import rpg.modelo.item.PocaoDeMana;
import rpg.modelo.item.Raridade;
import rpg.modelo.personagem.Arqueiro;
import rpg.modelo.personagem.GrupoDeHerois;
import rpg.modelo.personagem.Guerreiro;
import rpg.modelo.personagem.Heroi;
import rpg.modelo.personagem.Mago;
import rpg.modelo.personagem.TipoDeHeroi;

/**
 * Persiste o grupo de heróis em arquivo texto próprio, formato
 * {@code chave=valor} (versão 1, documentado em {@code docs/arquitetura.md}
 * §5). Um parser escrito à mão — sem serialização binária — para que o save
 * seja 100% legível e explicável: abrir o arquivo num editor de texto é
 * prova ao vivo da persistência.
 */
public class RepositorioDeGruposEmArquivoTexto implements RepositorioDeGrupos {

    private static final String CABECALHO = "# A Crônica da Masmorra — save v1";

    private final Path diretorio;

    public RepositorioDeGruposEmArquivoTexto(Path diretorio) {
        this.diretorio = diretorio;
    }

    @Override
    public void salvar(GrupoDeHerois grupo) throws PersistenciaException {
        try {
            Files.createDirectories(diretorio);
            Files.writeString(arquivoDoGrupo(grupo.getNome()), montarConteudo(grupo), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("Falha ao salvar o grupo " + grupo.getNome() + ".", e);
        }
    }

    @Override
    public GrupoDeHerois carregar(String nome) throws PersistenciaException {
        Path caminho = arquivoDoGrupo(nome);
        if (!Files.exists(caminho)) {
            throw new PersistenciaException("Grupo não encontrado: " + nome);
        }
        String arquivo = caminho.getFileName().toString();
        List<String> linhasDoArquivo;
        try {
            linhasDoArquivo = Files.readAllLines(caminho, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("Falha ao ler o grupo " + nome + ".", e);
        }
        return interpretar(arquivo, linhasDoArquivo);
    }

    @Override
    public List<String> listarNomes() throws PersistenciaException {
        try {
            Files.createDirectories(diretorio);
            List<String> nomes = new ArrayList<>();
            try (DirectoryStream<Path> arquivos = Files.newDirectoryStream(diretorio, "*.txt")) {
                for (Path arquivo : arquivos) {
                    String nomeDoGrupo = lerNomeDoGrupo(arquivo);
                    if (nomeDoGrupo != null) {
                        nomes.add(nomeDoGrupo);
                    }
                }
            }
            return nomes;
        } catch (IOException e) {
            throw new PersistenciaException("Falha ao listar os grupos salvos.", e);
        }
    }

    @Override
    public boolean existe(String nome) throws PersistenciaException {
        return Files.exists(arquivoDoGrupo(nome));
    }

    @Override
    public void excluir(String nome) throws PersistenciaException {
        try {
            Files.deleteIfExists(arquivoDoGrupo(nome));
        } catch (IOException e) {
            throw new PersistenciaException("Falha ao excluir o grupo " + nome + ".", e);
        }
    }

    // ---------------------------------------------------------------- escrita

    private String montarConteudo(GrupoDeHerois grupo) {
        StringBuilder conteudo = new StringBuilder();
        conteudo.append(CABECALHO).append('\n');
        conteudo.append("versao=1\n");
        conteudo.append("grupo.nome=").append(grupo.getNome()).append('\n');
        conteudo.append("grupo.batalhasVencidas=").append(grupo.getBatalhasVencidas()).append('\n');

        List<Heroi> herois = grupo.getHerois();
        for (int i = 0; i < herois.size(); i++) {
            escreverHeroi(conteudo, i + 1, herois.get(i));
        }

        List<Item> itens = grupo.getInventario().listar();
        for (int i = 0; i < itens.size(); i++) {
            escreverItem(conteudo, i + 1, itens.get(i));
        }
        return conteudo.toString();
    }

    private void escreverHeroi(StringBuilder conteudo, int indice, Heroi heroi) {
        String prefixo = "heroi." + indice + ".";
        conteudo.append(prefixo).append("classe=").append(heroi.getTipo()).append('\n');
        conteudo.append(prefixo).append("nome=").append(heroi.getNome()).append('\n');
        conteudo.append(prefixo).append("nivel=").append(heroi.getNivel()).append('\n');
        conteudo.append(prefixo).append("experiencia=").append(heroi.getExperiencia()).append('\n');
        conteudo.append(prefixo).append("vida=").append(heroi.getPontosDeVida()).append('\n');
        conteudo.append(prefixo).append("vidaMax=").append(heroi.getPontosDeVidaMax()).append('\n');
        conteudo.append(prefixo).append("forca=").append(heroi.getForca()).append('\n');
        conteudo.append(prefixo).append("recurso=").append(heroi.getRecurso()).append('\n');
        Arma arma = heroi.getArmaEquipada();
        if (arma != null) {
            conteudo.append(prefixo).append("arma.nome=").append(arma.getNome()).append('\n');
            conteudo.append(prefixo).append("arma.bonus=").append(arma.getBonusDeDano()).append('\n');
            conteudo.append(prefixo).append("arma.raridade=").append(arma.getRaridade()).append('\n');
        }
    }

    private void escreverItem(StringBuilder conteudo, int indice, Item item) {
        String prefixo = "item." + indice + ".";
        conteudo.append(prefixo).append("tipo=").append(tipoDoItem(item)).append('\n');
        conteudo.append(prefixo).append("nome=").append(item.getNome()).append('\n');
        conteudo.append(prefixo).append("raridade=").append(item.getRaridade()).append('\n');
        if (item instanceof Arma arma) {
            conteudo.append(prefixo).append("bonus=").append(arma.getBonusDeDano()).append('\n');
        } else if (item instanceof PocaoDeCura pocao) {
            conteudo.append(prefixo).append("potencia=").append(pocao.getPotencia()).append('\n');
        } else if (item instanceof PocaoDeMana pocao) {
            conteudo.append(prefixo).append("potencia=").append(pocao.getPotencia()).append('\n');
        }
    }

    private TipoDeItemSalvo tipoDoItem(Item item) {
        if (item instanceof Arma) {
            return TipoDeItemSalvo.ARMA;
        }
        if (item instanceof PocaoDeCura) {
            return TipoDeItemSalvo.POCAO_DE_CURA;
        }
        if (item instanceof PocaoDeMana) {
            return TipoDeItemSalvo.POCAO_DE_MANA;
        }
        throw new IllegalStateException("Tipo de item sem persistência definida: " + item.getClass());
    }

    // ---------------------------------------------------------------- leitura

    /**
     * Interpreta as linhas do arquivo e reconstrói o grupo. Mantém um mapa
     * chave→valor e um mapa chave→linha para que toda mensagem de erro que
     * envolva uma chave presente cite também o número da linha; ao final,
     * qualquer chave que não tenha sido consumida por um campo conhecido é
     * reportada como desconhecida — o que cobre tanto lixo no arquivo quanto
     * blocos {@code heroi.N.*}/{@code item.N.*} com índices salteados.
     */
    private GrupoDeHerois interpretar(String arquivo, List<String> linhasDoArquivo) throws ArquivoCorrompidoException {
        Map<String, String> valores = new LinkedHashMap<>();
        Map<String, Integer> linhas = new LinkedHashMap<>();
        for (int i = 0; i < linhasDoArquivo.size(); i++) {
            int numeroDaLinha = i + 1;
            String linha = linhasDoArquivo.get(i).trim();
            if (linha.isEmpty() || linha.startsWith("#")) {
                continue;
            }
            int posicaoDoIgual = linha.indexOf('=');
            if (posicaoDoIgual < 0) {
                throw new ArquivoCorrompidoException(arquivo, "linha " + numeroDaLinha + " mal formada: " + linha);
            }
            String chave = linha.substring(0, posicaoDoIgual).trim();
            String valor = linha.substring(posicaoDoIgual + 1).trim();
            if (valores.containsKey(chave)) {
                throw new ArquivoCorrompidoException(arquivo, "chave duplicada na linha " + numeroDaLinha + ": " + chave);
            }
            valores.put(chave, valor);
            linhas.put(chave, numeroDaLinha);
        }

        Set<String> consumidas = new HashSet<>();

        String versao = exigir(valores, consumidas, arquivo, "versao");
        if (!"1".equals(versao)) {
            throw valorInvalido(arquivo, "versao", versao, linhas.get("versao"));
        }

        String nomeDoGrupo = exigir(valores, consumidas, arquivo, "grupo.nome");
        int batalhasVencidas = lerInteiroNaoNegativo(valores, linhas, consumidas, arquivo, "grupo.batalhasVencidas");

        List<Heroi> herois = new ArrayList<>();
        int indiceHeroi = 1;
        while (valores.containsKey("heroi." + indiceHeroi + ".classe")) {
            herois.add(lerHeroi(valores, linhas, consumidas, arquivo, indiceHeroi));
            indiceHeroi++;
        }
        if (herois.isEmpty() || herois.size() > 3) {
            throw new ArquivoCorrompidoException(arquivo, "o save deve ter entre 1 e 3 heróis");
        }

        GrupoDeHerois grupo = new GrupoDeHerois(nomeDoGrupo, herois);
        grupo.restaurarBatalhasVencidas(batalhasVencidas);

        int indiceItem = 1;
        while (valores.containsKey("item." + indiceItem + ".tipo")) {
            Item item = lerItem(valores, linhas, consumidas, arquivo, indiceItem);
            try {
                grupo.getInventario().adicionar(item);
            } catch (InventarioCheioException e) {
                throw new ArquivoCorrompidoException(arquivo, "mais itens que a capacidade do inventário");
            }
            indiceItem++;
        }

        for (String chave : valores.keySet()) {
            if (!consumidas.contains(chave)) {
                throw new ArquivoCorrompidoException(arquivo, "chave desconhecida ou fora de contexto: " + chave);
            }
        }

        return grupo;
    }

    private Heroi lerHeroi(Map<String, String> valores, Map<String, Integer> linhas, Set<String> consumidas,
            String arquivo, int indice) throws ArquivoCorrompidoException {
        String prefixo = "heroi." + indice + ".";

        String classeStr = exigir(valores, consumidas, arquivo, prefixo + "classe");
        TipoDeHeroi tipo;
        try {
            tipo = TipoDeHeroi.valueOf(classeStr);
        } catch (IllegalArgumentException e) {
            throw valorInvalido(arquivo, prefixo + "classe", classeStr, linhas.get(prefixo + "classe"));
        }

        String nomeHeroi = exigir(valores, consumidas, arquivo, prefixo + "nome");

        int nivel = lerInteiroExigido(valores, linhas, consumidas, arquivo, prefixo + "nivel");
        // teto de 100: o reload reexecuta os ganchos de nivel (nivel-1) vezes de forma sincrona
        if (nivel < 1 || nivel > 100) {
            throw valorInvalido(arquivo, prefixo + "nivel", String.valueOf(nivel), linhas.get(prefixo + "nivel"));
        }
        int experiencia = lerInteiroNaoNegativo(valores, linhas, consumidas, arquivo, prefixo + "experiencia");
        int vidaMax = lerInteiroExigido(valores, linhas, consumidas, arquivo, prefixo + "vidaMax");
        if (vidaMax < 1) {
            throw valorInvalido(arquivo, prefixo + "vidaMax", String.valueOf(vidaMax), linhas.get(prefixo + "vidaMax"));
        }
        int vida = lerInteiroExigido(valores, linhas, consumidas, arquivo, prefixo + "vida");
        if (vida < 0 || vida > vidaMax) {
            throw valorInvalido(arquivo, prefixo + "vida", String.valueOf(vida), linhas.get(prefixo + "vida"));
        }
        int forca = lerInteiroExigido(valores, linhas, consumidas, arquivo, prefixo + "forca");
        // forca fora de 0..999 viraria dano negativo (cura o alvo alem do maximo) e corrompe o save seguinte
        if (forca < 0 || forca > 999) {
            throw valorInvalido(arquivo, prefixo + "forca", String.valueOf(forca), linhas.get(prefixo + "forca"));
        }
        int recurso = lerInteiroNaoNegativo(valores, linhas, consumidas, arquivo, prefixo + "recurso");

        Heroi heroi = criarHeroi(tipo, nomeHeroi);
        heroi.restaurarEstado(nivel, experiencia, vida, vidaMax, forca, recurso);

        boolean temBlocoDeArma = valores.containsKey(prefixo + "arma.nome")
                || valores.containsKey(prefixo + "arma.bonus")
                || valores.containsKey(prefixo + "arma.raridade");
        if (temBlocoDeArma) {
            String armaNome = exigir(valores, consumidas, arquivo, prefixo + "arma.nome");
            int bonus = lerInteiroNaoNegativo(valores, linhas, consumidas, arquivo, prefixo + "arma.bonus");
            String armaRaridadeStr = exigir(valores, consumidas, arquivo, prefixo + "arma.raridade");
            Raridade armaRaridade = lerRaridade(arquivo, prefixo + "arma.raridade", armaRaridadeStr,
                    linhas.get(prefixo + "arma.raridade"));
            heroi.equipar(new Arma(armaNome, armaRaridade, bonus));
        }
        return heroi;
    }

    private Heroi criarHeroi(TipoDeHeroi tipo, String nome) {
        return switch (tipo) {
            case GUERREIRO -> new Guerreiro(nome);
            case MAGO -> new Mago(nome);
            case ARQUEIRO -> new Arqueiro(nome);
        };
    }

    private Item lerItem(Map<String, String> valores, Map<String, Integer> linhas, Set<String> consumidas,
            String arquivo, int indice) throws ArquivoCorrompidoException {
        String prefixo = "item." + indice + ".";

        String tipoStr = exigir(valores, consumidas, arquivo, prefixo + "tipo");
        TipoDeItemSalvo tipo;
        try {
            tipo = TipoDeItemSalvo.valueOf(tipoStr);
        } catch (IllegalArgumentException e) {
            throw valorInvalido(arquivo, prefixo + "tipo", tipoStr, linhas.get(prefixo + "tipo"));
        }

        String nomeItem = exigir(valores, consumidas, arquivo, prefixo + "nome");
        String raridadeStr = exigir(valores, consumidas, arquivo, prefixo + "raridade");
        Raridade raridade = lerRaridade(arquivo, prefixo + "raridade", raridadeStr, linhas.get(prefixo + "raridade"));

        return switch (tipo) {
            case ARMA -> new Arma(nomeItem, raridade,
                    lerInteiroNaoNegativo(valores, linhas, consumidas, arquivo, prefixo + "bonus"));
            case POCAO_DE_CURA -> new PocaoDeCura(nomeItem, raridade,
                    lerInteiroNaoNegativo(valores, linhas, consumidas, arquivo, prefixo + "potencia"));
            case POCAO_DE_MANA -> new PocaoDeMana(nomeItem, raridade,
                    lerInteiroNaoNegativo(valores, linhas, consumidas, arquivo, prefixo + "potencia"));
        };
    }

    private Raridade lerRaridade(String arquivo, String chave, String valor, Integer linha) throws ArquivoCorrompidoException {
        try {
            return Raridade.valueOf(valor);
        } catch (IllegalArgumentException e) {
            throw valorInvalido(arquivo, chave, valor, linha);
        }
    }

    /**
     * Lê apenas a linha {@code grupo.nome=} do arquivo, sem interpretar o
     * restante do registro. Arquivo sem essa linha (ou com valor em branco)
     * é pulado na listagem, sem derrubar os demais; qualquer outra corrupção
     * NÃO esconde o grupo da lista — ela aparece ao tentar carregar, como
     * {@link ArquivoCorrompidoException}, com o motivo exato.
     */
    private String lerNomeDoGrupo(Path arquivo) {
        try {
            for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                if (linha.startsWith("grupo.nome=")) {
                    String nome = linha.substring("grupo.nome=".length()).trim();
                    return nome.isEmpty() ? null : nome;
                }
            }
            return null;
        } catch (IOException e) {
            return null;
        }
    }

    // -------------------------------------------------------- helpers do parser

    private String exigir(Map<String, String> valores, Set<String> consumidas, String arquivo, String chave)
            throws ArquivoCorrompidoException {
        String valor = valores.get(chave);
        if (valor == null) {
            throw campoAusente(arquivo, chave);
        }
        consumidas.add(chave);
        return valor;
    }

    private int lerInteiroExigido(Map<String, String> valores, Map<String, Integer> linhas, Set<String> consumidas,
            String arquivo, String chave) throws ArquivoCorrompidoException {
        String valor = exigir(valores, consumidas, arquivo, chave);
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            throw valorInvalido(arquivo, chave, valor, linhas.get(chave));
        }
    }

    private int lerInteiroNaoNegativo(Map<String, String> valores, Map<String, Integer> linhas, Set<String> consumidas,
            String arquivo, String chave) throws ArquivoCorrompidoException {
        int valor = lerInteiroExigido(valores, linhas, consumidas, arquivo, chave);
        if (valor < 0) {
            throw valorInvalido(arquivo, chave, String.valueOf(valor), linhas.get(chave));
        }
        return valor;
    }

    private ArquivoCorrompidoException campoAusente(String arquivo, String chave) {
        return new ArquivoCorrompidoException(arquivo, "campo obrigatório ausente: " + chave);
    }

    private ArquivoCorrompidoException valorInvalido(String arquivo, String chave, String valor, Integer linha) {
        return new ArquivoCorrompidoException(arquivo, "valor inválido para " + chave + " (linha " + linha + "): " + valor);
    }

    // --------------------------------------------------------------- caminhos

    private Path arquivoDoGrupo(String nome) {
        return diretorio.resolve(slug(nome) + ".txt");
    }

    /**
     * Reduz o nome do grupo a um slug de arquivo: minúsculas, sem acentos,
     * qualquer sequência de caracteres não alfanuméricos vira um único
     * {@code -}, sem hífen nas pontas.
     */
    private String slug(String nome) {
        String semAcentos = Normalizer.normalize(nome, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String comHifens = semAcentos.toLowerCase().replaceAll("[^a-z0-9]+", "-");
        return comHifens.replaceAll("^-+|-+$", "");
    }

    /** Vocabulário de {@code item.N.tipo} — a reconstrução do tipo concreto é fábrica local do repositório. */
    private enum TipoDeItemSalvo {
        ARMA, POCAO_DE_CURA, POCAO_DE_MANA
    }
}
