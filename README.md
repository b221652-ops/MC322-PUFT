<<<<<<< HEAD
# Puft!

Quiz em Java para 1 a 4 jogadores, com personagens de poderes especiais.
Projeto Final de MC322A (Programação Orientada a Objetos), UNICAMP.

**Integrantes**

| Nome completo | RA | GitHub |
|---|---|---|
| Beatriz Aimi Ramos Umetsu | 221652 | `b221652-ops` |
| Giovana Dioz Recio | 285682 | `g285682` |
| Lucas Bueno de França | 171064 | `l3ueno` |
| Pedro Henrique Magri Silva | 196602 | `PedroHMSilva196602` |

## Como jogar

Cada jogador escolhe um personagem (Piloto, Mecânico, Craque ou Chef). Em cada rodada todos respondem à mesma
pergunta, um de cada vez. As categorias são Futebol, Robótica, Fórmula SAE e Cultura geral. Vence quem tiver mais pontos
ao final das rodadas.

| Personagem | Poder |
|---|---|
| Piloto | Automático: acerto em até 5 s ganha +5 pontos |
| Mecânico | Automático: ao errar, tem mais uma tentativa (1 vez por partida) |
| Craque | Botão "Usar poder": pula a pergunta sem perder pontos (2 vezes por partida) |
| Chef | Botão "Usar poder": corta uma alternativa errada de uma pergunta de múltipla escolha (2 vezes por partida) |

Regras de pontuação (escolhidas ao criar a partida):

- **Normal**: pontos base da pergunta × multiplicador da dificuldade (fácil 1, médio 2, difícil 3).
- **Por tempo**: igual à normal, com até +50% para quem responde mais rápido (limite de 20 s).
- **Por sequência**: +2 pontos por cada acerto anterior seguido; errar ou pular zera a sequência.

Todas as perguntas do jogo são de **múltipla escolha**. Errar uma resposta tira 10 pontos.

Pular uma pergunta custa 5 pontos (o Craque pula de graça, por isso o poder dele vale a pena). Os pontos podem ficar negativos.
Cada personagem só pode ser escolhido por um jogador na mesma partida. O computador (fácil, médio ou difícil) joga
sozinho quando chega a vez dele; a partida precisa de pelo menos um jogador humano.

Telas: início (configuração), escolha de personagem, pergunta, placar, ranking e cadastro de novas perguntas.
Também é possível salvar a partida a qualquer momento e retomá-la depois.

![Tela inicial](docs/telas/inicio.png)

## Como executar

Pré-requisito: JDK 17 ou superior (o Gradle 9.1 do wrapper aceita até o JDK 25). O Gradle é baixado pelo wrapper e o JavaFX vem pelo plugin
`org.openjfx.javafxplugin`; é preciso internet na primeira execução.

```bash
./gradlew run     # abre o jogo (no Windows: gradlew.bat run)
./gradlew test    # roda os testes unitários
./gradlew build   # compila, testa e empacota
```

Os dados ficam na pasta `dados/`, criada ao abrir o jogo pela primeira vez:

- `dados/perguntas.txt`: banco de perguntas (copiado de `src/main/resources/perguntas_padrao.txt`). Pode ser editado à mão.
- `dados/ranking.txt`: ranking geral dos jogadores humanos.
- `dados/partidas/*.puft`: partidas salvas.

## Estrutura do código

| Pacote | Conteúdo |
|---|---|
| `puft.modelo` | `Pergunta` (abstrata) e subclasses, `Personagem` (abstrata) e subclasses, `Jogador`, `Rodada`, `Resposta`, `Partida`, enums e as interfaces `Avaliavel` e `Persistivel` |
| `puft.estrategia` | Padrão Strategy: `EstrategiaPontuacao` (3 regras) e `EstrategiaBot` (3 níveis) |
| `puft.excecao` | `PuftException` e as três exceções próprias |
| `puft.persistencia` | `BancoDePerguntas`, `Ranking` e `RepositorioPartidas` (leitura e gravação em arquivo) |
| `puft.controle` | `ControladorJogo`, que liga a interface à lógica |
| `puft.gui` | Interface JavaFX: `JanelaPrincipal` e as telas |

## Requisitos do enunciado

- **Relacionamentos e polimorfismo**: `Partida` agrega `Jogador`es e compõe `Rodada`s; cada `Rodada` tem uma
  `Pergunta` e várias `Resposta`s. A partida chama `verificar()`, `ajustarPontos()` e `usarPoder()` sem conhecer o tipo
  concreto da pergunta ou do personagem.
- **Classes abstratas (2)**: `Pergunta` e `Personagem`.
- **Interfaces (4 próprias, mais `Comparable`)**: `Avaliavel`, `Persistivel`, `EstrategiaPontuacao`,
  `EstrategiaBot`; `Jogador` implementa `Comparable<Jogador>` para ordenar o ranking.
- **Padrão de projeto**: Strategy em dois pontos (regra de pontuação e comportamento do computador).
- **Exceções**: `PuftException` (base, verificada) e `PerguntaInvalidaException`, `BancoDePerguntasException`,
  `PartidaInvalidaException`. A interface captura `PuftException` e mostra uma mensagem em vez de travar.
- **Arquivos**: perguntas, ranking e partidas salvas são lidos e gravados em texto (UTF-8).
- **Interface gráfica**: JavaFX.
- **Testes**: JUnit 5 em `src/test/java`.

## Mudanças em relação ao UML das Atividades 2 e 3

Durante a implementação ajustamos alguns pontos do diagrama. As mudanças e os motivos:

1. **Poderes dos personagens**: `usarPoder(Rodada, Jogador)` devolve um `Efeito`, para a tela e o controlador saberem o
   que aconteceu sem usar `instanceof`. Piloto e Mecânico agem sozinhos (ganchos `ajustarPontos` e `aoErrar`, que
   definimos em `Personagem`); Craque e Chef têm botão. Removemos `Craque.pularPergunta`, `Chef.eliminarAlternativa` e
   `Mecanico.corrigirResposta`, que ficaram redundantes.
2. **Chef sem alterar a pergunta**: as alternativas cortadas ficam guardadas na `Rodada`, por jogador. Assim a
   `Pergunta` não muda, o gabarito não se desloca e o banco não é regravado alterado.
3. **Mecânico**: "corrigir" significa ganhar mais uma tentativa de resposta (uso único, automático).
4. **Computador sabe a resposta**: `Pergunta` ganhou `getRespostaCorreta()` e `gerarRespostaErrada()`, que o computador
   usa por polimorfismo.
5. **Pergunta**: `getPontos()` (base × dificuldade) e `eliminarAlternativaErrada(ocultas, Random)` (devolve -1 fora
   da múltipla escolha).
6. **Vez do jogador**: `Partida` controla o jogador da vez (`getJogadorDaVez()`), recebe as perguntas antes de iniciar
   (`definirPerguntas`) e abre a rodada seguinte sozinha em `registrarResposta`. `proximaRodada()` não recebe
   parâmetros.
7. **Penalidade de pulo**: `Resposta` ganhou `semPenalidade`, para o pulo do Craque; a penalidade (5 pontos) fica em
   `EstrategiaPontuacao.penalidadePulo`. Errar uma resposta tira 10 pontos (`EstrategiaPontuacao.PENALIDADE_ERRO`) e o
   total do jogador pode ficar negativo.
8. **Leitura de arquivos**: `Persistivel` continua só com `paraLinha()`. A leitura é feita por fábricas estáticas
   (`Pergunta.deLinha`, `Jogador.deLinha`, `Partida.deLinha`), e `RepositorioPartidas.carregar` recebe a lista de
   perguntas conhecidas. Para retomar a partida, gravamos também os usos restantes dos poderes e a sequência de acertos
   (`EstrategiaPontuacao.estado()` e `restaurar()`).
9. **ControladorJogo**: `iniciarPartida` recebe os `Jogador`es já criados, e `cadastrarComputador` cria jogadores do
   computador. Ele também joga os turnos do computador e registra o ranking ao fim da partida.
10. **Telas**: os construtores recebem também a `JanelaPrincipal`, para navegar entre telas. A tela inicial chama a de
    personagens passando uma `ConfiguracaoPartida`.
11. **BancoDePerguntasException** também é lançada pelo ranking e pelas partidas salvas (qualquer problema de arquivo).
12. **Regras que definimos**: poderes com 1 (Mecânico) ou 2 usos (Craque e Chef), Piloto sem limite; personagem único
    por partida; ao menos um humano; ranking com uma entrada por jogador humano em cada partida; sem limite de tempo por
    pergunta (o tempo só vale para o bônus do Piloto e a pontuação por tempo).
13. **Só múltipla escolha**: o banco padrão tem 40 perguntas de alternativas, o sorteio ignora outros tipos e a tela de
    cadastro só cria perguntas de múltipla escolha. As classes `PerguntaVerdadeiroOuFalso` e `PerguntaNumerica` continuam
    no modelo (polimorfismo), e bancos antigos são atualizados ao abrir o jogo.

## Entrega no GitHub (release)

```bash
git init && git add . && git commit -m "Puft! versão 1.0.0"
git branch -M main && git remote add origin https://github.com/<usuário>/<repositório>.git
git push -u origin main
git tag v1.0.0 && git push origin v1.0.0
```

Depois, no GitHub: **Releases → Draft a new release**, escolha a tag `v1.0.0` e publique. O link da release vai no
Classroom. Se o repositório for privado, adicione os PEDs como membros.
=======
# MC322-PUFT
Projeto final de MC322 do grupo formado por Beatriz Aimi, Giovana Dioz, Lucas Bueno e Pedro Magri
>>>>>>> cfa30a5f1f3b531c2fbf3b9a6891efcd5913b3f8
