package rpg.persistencia;

import java.util.List;

import rpg.excecao.PersistenciaException;
import rpg.modelo.personagem.GrupoDeHerois;

/**
 * Contrato de persistência do grupo de heróis.
 *
 * <p>Isola o resto do jogo do formato de armazenamento concreto: trocar o
 * arquivo texto por um banco de dados exige apenas escrever uma nova classe
 * que implemente esta interface, sem tocar em serviço, controlador ou GUI.</p>
 */
public interface RepositorioDeGrupos {

    /** Grava o grupo por completo, sobrescrevendo um save anterior de mesmo nome. */
    void salvar(GrupoDeHerois grupo) throws PersistenciaException;

    /** Reconstrói o grupo salvo com o nome informado. */
    GrupoDeHerois carregar(String nome) throws PersistenciaException;

    /** Nomes de todos os grupos salvos, para a tela de "Continuar". */
    List<String> listarNomes() throws PersistenciaException;

    /** {@code true} se já existir um save para esse nome (verificação de duplicata). */
    boolean existe(String nome) throws PersistenciaException;

    /** Apaga o save do grupo informado, se existir. */
    void excluir(String nome) throws PersistenciaException;
}
