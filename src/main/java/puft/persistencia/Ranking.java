package puft.persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import puft.excecao.BancoDePerguntasException;
import puft.excecao.PartidaInvalidaException;
import puft.modelo.Jogador;
import puft.modelo.Personagem;

/** Ranking geral dos jogadores humanos, acumulado entre partidas e gravado em arquivo. */
public class Ranking {
    private final String caminho;
    private final List<Jogador> entradas = new ArrayList<>();

    public Ranking(String caminho) {
        this.caminho = caminho;
    }

    /** Registra o resultado de uma partida; só jogadores humanos entram. Guarda uma cópia do jogador. */
    public void registrar(Jogador jogador) {
        if (jogador == null || !jogador.ehHumano()) {
            return;
        }
        Jogador copia = new Jogador(jogador.getNome(), copiaDoPersonagem(jogador));
        copia.restaurarPontos(jogador.getPontos());
        entradas.add(copia);
        Collections.sort(entradas);
    }

    private static Personagem copiaDoPersonagem(Jogador jogador) {
        try {
            return Personagem.criar(jogador.getPersonagem().getTipo());
        } catch (PartidaInvalidaException e) {
            throw new IllegalStateException("Personagem inválido no jogador", e);
        }
    }

    /** Os n melhores resultados. */
    public List<Jogador> top(int n) {
        List<Jogador> ordenadas = new ArrayList<>(entradas);
        Collections.sort(ordenadas);
        return new ArrayList<>(ordenadas.subList(0, Math.max(0, Math.min(n, ordenadas.size()))));
    }

    /** Lê o arquivo. Se ele ainda não existe, o ranking começa vazio. */
    public void carregar() throws BancoDePerguntasException {
        Path arquivo = Paths.get(caminho);
        entradas.clear();
        if (!Files.exists(arquivo)) {
            return;
        }
        try {
            for (String linha : Files.readAllLines(arquivo, StandardCharsets.UTF_8)) {
                if (!linha.isBlank()) {
                    entradas.add(Jogador.deLinha(linha.trim()));
                }
            }
        } catch (IOException e) {
            throw new BancoDePerguntasException("Não foi possível ler o ranking: " + e.getMessage());
        } catch (PartidaInvalidaException e) {
            entradas.clear();
            throw new BancoDePerguntasException("Arquivo de ranking corrompido: " + e.getMessage());
        }
        Collections.sort(entradas);
    }

    public void salvar() throws BancoDePerguntasException {
        List<String> linhas = new ArrayList<>();
        for (Jogador j : entradas) {
            linhas.add(j.paraLinha());
        }
        try {
            Path arquivo = Paths.get(caminho);
            if (arquivo.getParent() != null) {
                Files.createDirectories(arquivo.getParent());
            }
            Files.write(arquivo, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new BancoDePerguntasException("Não foi possível gravar o ranking: " + e.getMessage());
        }
    }

    public int tamanho() {
        return entradas.size();
    }
}
