package puft.persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import puft.excecao.BancoDePerguntasException;
import puft.excecao.PartidaInvalidaException;
import puft.modelo.Jogador;
import puft.modelo.Partida;
import puft.modelo.Pergunta;

/**
 * Grava e lê partidas salvas, uma por arquivo ({@code nome.puft}).
 * Formato: linha {@code P|...} da partida, uma linha {@code J|...} por jogador e
 * linhas {@code S|nome|valor} com o estado da regra de pontuação.
 */
public class RepositorioPartidas {
    private static final String EXTENSAO = ".puft";

    private final String pasta;

    public RepositorioPartidas(String pasta) {
        this.pasta = pasta;
    }

    public void salvar(Partida partida, String nome) throws BancoDePerguntasException {
        Path arquivo = caminhoDe(nome);
        List<String> linhas = new ArrayList<>();
        linhas.add(partida.paraLinha());
        for (Jogador j : partida.getJogadores()) {
            linhas.add(j.paraLinha());
        }
        for (Map.Entry<String, Integer> e : partida.getEstadoDaRegra().entrySet()) {
            linhas.add("S|" + e.getKey() + "|" + e.getValue());
        }
        try {
            Files.createDirectories(Paths.get(pasta));
            Files.write(arquivo, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new BancoDePerguntasException("Não foi possível salvar a partida: " + e.getMessage());
        }
    }

    public Partida carregar(String nome, List<Pergunta> perguntasConhecidas) throws BancoDePerguntasException {
        Path arquivo = caminhoDe(nome);
        if (!Files.exists(arquivo)) {
            throw new BancoDePerguntasException("A partida salva \"" + nome + "\" não foi encontrada.");
        }
        try {
            List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
            if (linhas.isEmpty()) {
                throw new BancoDePerguntasException("O arquivo da partida salva está vazio.");
            }
            Partida partida = Partida.deLinha(linhas.get(0), perguntasConhecidas);
            for (String linha : linhas.subList(1, linhas.size())) {
                if (linha.startsWith("J|")) {
                    partida.restaurarJogador(Jogador.deLinha(linha));
                } else if (linha.startsWith("S|")) {
                    String[] c = linha.split("\\|", -1);
                    if (c.length != 3) {
                        throw new PartidaInvalidaException("Linha de estado inválida: \"" + linha + "\"");
                    }
                    partida.restaurarEstadoDaRegra(c[1], Integer.parseInt(c[2].trim()));
                } else if (!linha.isBlank()) {
                    throw new PartidaInvalidaException("Linha desconhecida: \"" + linha + "\"");
                }
            }
            partida.concluirRestauracao();
            return partida;
        } catch (IOException e) {
            throw new BancoDePerguntasException("Não foi possível ler a partida salva: " + e.getMessage());
        } catch (PartidaInvalidaException | NumberFormatException e) {
            throw new BancoDePerguntasException("Partida salva corrompida: " + e.getMessage());
        }
    }

    /** Nomes das partidas salvas, em ordem alfabética. */
    public List<String> listar() {
        Path dir = Paths.get(pasta);
        if (!Files.isDirectory(dir)) {
            return new ArrayList<>();
        }
        try (Stream<Path> arquivos = Files.list(dir)) {
            List<String> nomes = new ArrayList<>();
            arquivos.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(EXTENSAO))
                    .forEach(n -> nomes.add(n.substring(0, n.length() - EXTENSAO.length())));
            Collections.sort(nomes);
            return nomes;
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    private Path caminhoDe(String nome) throws BancoDePerguntasException {
        if (nome == null || !nome.trim().matches("[\\p{L}\\p{N}_\\- ]{1,40}")) {
            throw new BancoDePerguntasException(
                    "Nome de partida inválido. Use até 40 letras, números, espaço, _ ou -.");
        }
        return Paths.get(pasta, nome.trim() + EXTENSAO);
    }
}
