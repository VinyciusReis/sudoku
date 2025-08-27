import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toMap;
import static util.GameTemplate.GAME_TEMPALTE;

import model.Game;
import model.Space;

public class Main {

    private final static Scanner scanner = new Scanner(System.in);

    private static Game game;

    private static final int BOARD_LIMIT = 9;
    public static void main(String[] args) {
        final var positions = Stream.of(args)
                .collect(toMap(
                    k -> k.split(";")[0], 
                    v -> v.split(";")[1]
                ));
        while(true) {
            System.out.println("Selecione uma das opções abaixo:");
            System.out.println("1 - Iniciar um novo jogo");
            System.out.println("2 - Inserir um novo número");
            System.out.println("3 - Remove um número");
            System.out.println("4 - Visualizar jogo atual");
            System.out.println("5 - Verificar status do jogo");
            System.out.println("6 - Limpar jogo");
            System.out.println("7 - Finalizar jogo");
            System.out.println("8 - Sair");
            var option = scanner.nextInt();
            switch(option) {
                case 1 -> startGame(positions);
                case 2 -> insertNumber();
                case 3 -> removeNumber();
                case 4 -> showCurrentGame();
                case 5 -> showGameStatus();
                case 6 -> clearGame();
                case 7 -> finishGame();
                case 8 -> System.exit(0);
                default -> System.out.println("Informe uma das opções do menu");
            }
        }
    }

    private static void startGame(final Map<String, String> positions) {
        if(nonNull(game)) {
            System.out.println("O jogo já foi iniciado!");
            return;
        }

        List<List<Space>> spaces = new ArrayList<>();
        for(int i=0; i < BOARD_LIMIT; i++) {
            spaces.add(new ArrayList<>());
            for(int j=0; j < BOARD_LIMIT; j++) {
                var positionConfig = positions.get("%s,%s".formatted(i, j));
                var expected = Integer.parseInt(positionConfig.split(",")[0]);
                var fixed = Boolean.parseBoolean(positionConfig.split(",")[1]);
                var space = new Space(expected, fixed);
                spaces.get(i).add(space);
            }
        }

        game = new Game(spaces);
        System.out.println("O jogo está pronto para começar!");
    }

    private static void insertNumber() {
        if(isNull(game)) {
            System.out.println("O jogo ainda não foi iniciado!");
            return;
        }
        System.out.println("Informe a coluna que em que o número será inserido");
        var col = runUntilGetValidNumber(0, 8);
        System.out.println("Informe a linha que em que o número será inserido");
        var row = runUntilGetValidNumber(0, 8);
        System.out.printf("Informe o número que vai entrar na posição [%s,%s]\n", col, row);
        var value = runUntilGetValidNumber(1, 9);
        if (!game.changeValue(col, row, value)){
            System.out.printf("A posição [%s,%s] tem um valor fixo\n", col, row);
        }
    }

    private static void removeNumber() {
        if(isNull(game)) {
            System.out.println("O jogo ainda não foi iniciado!");
            return;
        }
        System.out.println("Informe a coluna que em que o número será inserido");
        var col = runUntilGetValidNumber(0, 8);
        System.out.println("Informe a linha que em que o número será inserido");
        var row = runUntilGetValidNumber(0, 8);
        if (!game.clearValue(col, row)){
            System.out.printf("A posição [%s,%s] tem um valor fixo\n", col, row);
        }
    }

    private static void clearGame() {
        if(isNull(game)) {
            System.out.println("O jogo ainda não foi iniciado!");
            return;
        }
        System.out.println("Tem certeza que deseja limpar o jogo?");
        var confirm = scanner.next();
        while(!confirm.equalsIgnoreCase("sim") || !confirm.equalsIgnoreCase("não")) {
            System.out.println("Informe sim ou não");
            confirm = scanner.next();
        }

        if(confirm.equalsIgnoreCase("sim")) {
            game.reset();
        }
    }

    private static void showCurrentGame() {
        if (isNull(game)){
            System.out.println("O jogo ainda não foi iniciado iniciado");
            return;
        }

        var args = new Object[81];
        var argPos = 0;
        for (int i = 0; i < BOARD_LIMIT; i++) {
            for (var col: game.getSpaces()){
                args[argPos ++] = " " + ((isNull(col.get(i).getActual())) ? " " : col.get(i).getActual());
            }
        }
        System.out.println("Seu jogo se encontra da seguinte forma");
        System.out.printf((GAME_TEMPALTE) + "\n", args);
    }

    private static void showGameStatus() {
        if (isNull(game)){
            System.out.println("O jogo ainda não foi iniciado iniciado");
            return;
        }

        System.out.printf("O jogo atualmente se encontra no status %s\n", game.getStatus().getLabel());
        if(game.hasAnyErrors()){
            System.out.println("O jogo contém erros");
        } else {
            System.out.println("O jogo não contém erros");
        }
    }

    private static void finishGame() {
        if (isNull(game)){
            System.out.println("O jogo ainda não foi iniciado iniciado");
            return;
        }

        if (game.gameIsFinished()){
            System.out.println("Parabéns! Você concluiu o jogo.");
            showCurrentGame();
            game = null;
        } else if (game.hasAnyErrors()) {
            System.out.println("Seu jogo contém erros, verifique seu board e ajuste-o");
        } else {
            System.out.println("Você ainda precisa preenhcer algum espaço");
        }
    }

    private static int runUntilGetValidNumber(int min, int max) {
        var current = scanner.nextInt();
        while(current < min || current > max) {
            System.out.printf("Informe um número entre %s e %s\n", min, max);
        }
        return current;
    }
}