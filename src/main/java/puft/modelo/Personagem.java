package puft.modelo;

import java.util.ArrayList;
import java.util.List;
import puft.excecao.PartidaInvalidaException;

/**
 * Classe abstrata dos personagens. Cada subclasse tem um poder especial diferente,
 * e a partida só conhece o tipo {@code Personagem} (polimorfismo).
 */
public abstract class Personagem {
    /** Valor de {@code usos} que indica poder sem limite de usos. */
    public static final int ILIMITADO = -1;

    /** O que aconteceu quando o poder foi acionado; a tela e o controlador reagem a isso. */
    public enum Efeito {
        NENHUM,
        PULAR_SEM_PENALIDADE,
        ALTERNATIVA_ELIMINADA
    }

    private final String nome;
    private final String descricao;
    private final int usosIniciais;
    protected int usosRestantes;

    protected Personagem(String nome, String descricao, int usos) {
        this.nome = nome;
        this.descricao = descricao;
        this.usosIniciais = usos;
        this.usosRestantes = usos;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    /** Identificador usado nos arquivos (PILOTO, MECANICO, CRAQUE, CHEF). */
    public abstract String getTipo();

    /** Se o poder ainda pode ser usado. */
    public boolean podeUsarPoder() {
        return usosRestantes != 0;
    }

    /** Poderes manuais têm botão na tela; os automáticos agem sozinhos. */
    public boolean ehPoderManual() {
        return true;
    }

    /** Aciona o poder na rodada atual, para o jogador informado. */
    public abstract Efeito usarPoder(Rodada rodada, Jogador jogador);

    /** Gancho chamado depois que a pontuação da resposta foi calculada; o Piloto soma bônus aqui. */
    public int ajustarPontos(int pontos, Resposta resposta) {
        return pontos;
    }

    /**
     * Gancho chamado quando o jogador erra. Se devolver true, o jogador ganha uma nova tentativa
     * e o erro não é registrado (poder do Mecânico).
     */
    public boolean aoErrar() {
        return false;
    }

    public int getUsosRestantes() {
        return usosRestantes;
    }

    /** Usado ao retomar uma partida salva. */
    public void restaurarUsos(int usos) {
        this.usosRestantes = usos;
    }

    public void reiniciar() {
        this.usosRestantes = usosIniciais;
    }

    protected void consumirUso() {
        if (usosRestantes > 0) {
            usosRestantes--;
        }
    }

    /** Fábrica a partir do identificador gravado em arquivo. */
    public static Personagem criar(String tipo) throws PartidaInvalidaException {
        if (tipo != null) {
            switch (tipo.trim().toUpperCase()) {
                case "PILOTO":
                    return new Piloto();
                case "MECANICO":
                    return new Mecanico();
                case "CRAQUE":
                    return new Craque();
                case "CHEF":
                    return new Chef();
                default:
                    break;
            }
        }
        throw new PartidaInvalidaException("Personagem desconhecido: \"" + tipo + "\"");
    }

    /** Uma instância nova de cada personagem, na ordem em que aparecem na tela de escolha. */
    public static List<Personagem> todos() {
        List<Personagem> lista = new ArrayList<>();
        lista.add(new Piloto());
        lista.add(new Mecanico());
        lista.add(new Craque());
        lista.add(new Chef());
        return lista;
    }

    @Override
    public String toString() {
        return nome;
    }
}
