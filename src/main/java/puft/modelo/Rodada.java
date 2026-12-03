package puft.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Uma rodada: uma pergunta e as respostas de todos os jogadores.
 * Também guarda, por jogador, as alternativas ocultadas pelo Chef, para a {@link Pergunta} não mudar.
 */
public class Rodada {
    private final int numero;
    private final Pergunta pergunta;
    private final List<Resposta> respostas = new ArrayList<>();
    private final Map<Jogador, Set<Integer>> ocultas = new LinkedHashMap<>();

    public Rodada(int numero, Pergunta pergunta) {
        this.numero = numero;
        this.pergunta = pergunta;
    }

    public void adicionarResposta(Resposta r) {
        respostas.add(r);
    }

    public int getNumero() {
        return numero;
    }

    public Pergunta getPergunta() {
        return pergunta;
    }

    public List<Resposta> getRespostas() {
        return Collections.unmodifiableList(respostas);
    }

    public Set<Integer> getAlternativasOcultas(Jogador jogador) {
        return Collections.unmodifiableSet(ocultas.getOrDefault(jogador, Collections.emptySet()));
    }

    public void ocultarAlternativa(Jogador jogador, int indice) {
        ocultas.computeIfAbsent(jogador, j -> new LinkedHashSet<>()).add(indice);
    }
}
