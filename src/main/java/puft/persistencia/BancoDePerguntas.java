package puft.persistencia;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import puft.excecao.BancoDePerguntasException;
import puft.excecao.PerguntaInvalidaException;
import puft.modelo.Categoria;
import puft.modelo.Pergunta;
import puft.modelo.PerguntaMultiplaEscolha;

/** Guarda as perguntas em memória e as lê e grava em um arquivo de texto (uma pergunta por linha). */
public class BancoDePerguntas {
    private final String caminho;
    private final List<Pergunta> perguntas = new ArrayList<>();
    private final Random aleatorio;

    public BancoDePerguntas(String caminho) {
        this(caminho, new Random());
    }

    public BancoDePerguntas(String caminho, Random aleatorio) {
        this.caminho = caminho;
        this.aleatorio = aleatorio;
    }

    /** Lê o arquivo, substituindo o conteúdo atual. Linhas em branco e comentários (#) são ignorados. */
    public void carregar() throws BancoDePerguntasException {
        Path arquivo = Paths.get(caminho);
        if (!Files.exists(arquivo)) {
            throw new BancoDePerguntasException("O arquivo de perguntas não foi encontrado: " + caminho);
        }
        List<String> linhas;
        try {
            linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new BancoDePerguntasException("Não foi possível ler o arquivo de perguntas: " + e.getMessage());
        }
        List<Pergunta> lidas = new ArrayList<>();
        for (int i = 0; i < linhas.size(); i++) {
            String linha = linhas.get(i).trim();
            if (linha.isEmpty() || linha.startsWith("#")) {
                continue;
            }
            try {
                Pergunta p = Pergunta.deLinha(linha);
                for (Pergunta existente : lidas) {
                    if (existente.getId() == p.getId()) {
                        throw new PerguntaInvalidaException("Identificador repetido: " + p.getId());
                    }
                }
                lidas.add(p);
            } catch (PerguntaInvalidaException e) {
                throw new BancoDePerguntasException(
                        "Arquivo de perguntas corrompido na linha " + (i + 1) + ": " + e.getMessage());
            }
        }
        perguntas.clear();
        perguntas.addAll(lidas);
    }

    public void salvar() throws BancoDePerguntasException {
        List<String> linhas = new ArrayList<>();
        for (Pergunta p : perguntas) {
            linhas.add(p.paraLinha());
        }
        try {
            Path arquivo = Paths.get(caminho);
            if (arquivo.getParent() != null) {
                Files.createDirectories(arquivo.getParent());
            }
            Files.write(arquivo, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new BancoDePerguntasException("Não foi possível gravar o arquivo de perguntas: " + e.getMessage());
        }
    }

    public void adicionar(Pergunta pergunta) throws PerguntaInvalidaException {
        if (pergunta == null) {
            throw new PerguntaInvalidaException("Pergunta ausente.");
        }
        for (Pergunta existente : perguntas) {
            if (existente.getId() == pergunta.getId()) {
                throw new PerguntaInvalidaException("Já existe uma pergunta com o identificador " + pergunta.getId());
            }
            if (existente.getEnunciado().equalsIgnoreCase(pergunta.getEnunciado())) {
                throw new PerguntaInvalidaException("Essa pergunta já está cadastrada.");
            }
        }
        perguntas.add(pergunta);
    }

    /** Sorteia perguntas distintas das categorias escolhidas. */
    public List<Pergunta> sortear(List<Categoria> categorias, int quantidade) throws BancoDePerguntasException {
        List<Pergunta> candidatas = new ArrayList<>();
        for (Pergunta p : perguntas) {
            if (p instanceof PerguntaMultiplaEscolha && categorias.contains(p.getCategoria())) {
                candidatas.add(p);
            }
        }
        if (quantidade <= 0 || candidatas.size() < quantidade) {
            throw new BancoDePerguntasException("Não há perguntas suficientes nas categorias escolhidas (pedidas: "
                    + quantidade + ", disponíveis: " + candidatas.size() + ").");
        }
        Collections.shuffle(candidatas, aleatorio);
        return new ArrayList<>(candidatas.subList(0, quantidade));
    }

    public int contarPorCategoria(Categoria categoria) {
        int total = 0;
        for (Pergunta p : perguntas) {
            if (p instanceof PerguntaMultiplaEscolha && p.getCategoria() == categoria) {
                total++;
            }
        }
        return total;
    }

    /**
     * Troca por {@code novas} as perguntas de mesmo identificador que não são de múltipla escolha. Serve para
     * atualizar bancos antigos, em que algumas perguntas padrão eram de verdadeiro/falso ou numéricas.
     *
     * @return quantas perguntas foram trocadas
     */
    public int atualizarPerguntasAntigas(List<Pergunta> novas) {
        int trocadas = 0;
        for (Pergunta nova : novas) {
            for (int i = 0; i < perguntas.size(); i++) {
                Pergunta atual = perguntas.get(i);
                if (atual.getId() == nova.getId() && !(atual instanceof PerguntaMultiplaEscolha)
                        && nova instanceof PerguntaMultiplaEscolha) {
                    perguntas.set(i, nova);
                    trocadas++;
                }
            }
        }
        return trocadas;
    }

    /** Menor identificador livre para uma nova pergunta. */
    public int proximoId() {
        int maior = 0;
        for (Pergunta p : perguntas) {
            maior = Math.max(maior, p.getId());
        }
        return maior + 1;
    }

    public List<Pergunta> getPerguntas() {
        return Collections.unmodifiableList(perguntas);
    }
}
