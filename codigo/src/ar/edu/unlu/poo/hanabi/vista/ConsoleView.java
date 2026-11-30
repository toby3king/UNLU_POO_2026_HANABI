package ar.edu.unlu.poo.hanabi.vista;

import ar.edu.unlu.poo.hanabi.controller.Controller;
import ar.edu.unlu.poo.hanabi.modelo.Color;
import ar.edu.unlu.poo.hanabi.modelo.ICard;
import ar.edu.unlu.poo.hanabi.modelo.IPlayer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class ConsoleView implements IView {
    private final Controller controller;
    private final Scanner scanner;

    public ConsoleView(Controller controller) {
        this.controller = controller;
        this.scanner = new Scanner(System.in);
    }

    @Override
    public void start() {
        clearScreen();
        System.out.println("=== BIENVENIDO A HANABI (POO - UNLu) ===");
        setupGame();
        while (!controller.isGameOver()) {
            showTurnHandoffScreen();
            renderBoard();
            handleTurnAction();
        }
    }

    /** Pide la cantidad de jugadores, crea la partida y registra a cada jugador (nombre y edad). */
    private void setupGame() {
        int numPlayers = readInt("Cantidad de jugadores (2 a 5): ", 2, 5);
        controller.createGame(numPlayers);

        for (int i = 1; i <= numPlayers; i++) {
            System.out.print("Nombre del jugador " + i + ": ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) name = "Jugador " + i;
            int age = readInt("Edad de " + name + ": ", 1, 120);
            controller.registerPlayer(name, age);
        }
    }

    @Override
    public void showActionOutcome(String message) {
        clearScreen();
        System.out.println("==========================================");
        System.out.println("           RESULTADO DE LA ACCIÓN         ");
        System.out.println("==========================================");
        System.out.println(message);
        System.out.println("==========================================");
        waitForEnter("Presioná ENTER para continuar...");
    }

    @Override
    public void showGameOver() {
        clearScreen();
        System.out.println("==========================================");
        System.out.println("              FIN DE LA PARTIDA           ");
        System.out.println("==========================================");
        if (controller.getEndReason() != null) {
            System.out.println("Motivo: " + controller.getEndReason().getDescription());
        }
        System.out.println("\n--- ESTADO FINAL DE LOS CASTILLOS ---");
        StringBuilder castlesLine = new StringBuilder();
        for (Color color : Color.values()) {
            castlesLine.append(String.format("[%s: %d/5]  ", color.getLabel(), controller.getCastleLevel(color)));
        }
        System.out.println(castlesLine);
        System.out.println("\nPuntaje final: " + controller.getScore() + " / 25");
        System.out.println("Calificación: " + controller.getRating());
        System.out.println("==========================================");
    }

    /** Pantalla intermedia limpia para pasar la terminal sin que el otro jugador vea sus cartas. */
    private void showTurnHandoffScreen() {
        clearScreen();
        IPlayer current = controller.getCurrentPlayer();
        System.out.println("==========================================");
        System.out.println("  SIGUIENTE TURNO: " + current.getName().toUpperCase());
        System.out.println("==========================================");
        System.out.println("Asegurate de que solo " + current.getName() + " esté mirando la pantalla.");
        waitForEnter("Presioná ENTER para ver tu tablero...");
    }

    private void renderBoard() {
        IPlayer current = controller.getCurrentPlayer();
        System.out.println("==========================================");
        System.out.println(" TURNO DE: " + current.getName().toUpperCase()
                + (controller.isLastRound() ? "  [¡ÚLTIMA RONDA - NO SE ROBA!]" : ""));
        System.out.println("==========================================");
        System.out.printf("Fichas de pista: %d/8  |  Rayos: %d/3  |  Mazo: %d cartas  |  Puntaje: %d/25%n",
                controller.getRemainingClues(),
                controller.getMistakes(),
                controller.getDeckSize(),
                controller.getScore());

        System.out.println("\n--- CASTILLOS DE FUEGOS ARTIFICIALES ---");
        StringBuilder castlesLine = new StringBuilder();
        for (Color color : Color.values()) {
            castlesLine.append(String.format("[%s: %d/5]  ", color.getLabel(), controller.getCastleLevel(color)));
        }
        System.out.println(castlesLine);

        System.out.println("\n--- MANOS DE TUS COMPAÑEROS (Visibles) ---");
        for (IPlayer p : controller.getPlayers()) {
            if (p.equals(current)) continue;
            System.out.print(" * " + p.getName() + ": ");
            List<? extends ICard> hand = controller.getPlayerHand(p);
            for (int i = 0; i < hand.size(); i++) {
                ICard c = hand.get(i);
                System.out.printf("%d:[%s %d %s]  ", i + 1, c.getFwColor().getLabel(), c.getFwLevel(), formatKnownStatus(c));
            }
            System.out.println();
        }

        System.out.println("\n--- TU MANO (Solo ves tus pistas recibidas) ---");
        List<? extends ICard> myHand = controller.getPlayerHand(current);
        for (int i = 0; i < myHand.size(); i++) {
            ICard c = myHand.get(i);
            System.out.println(" " + (i + 1) + ": " + formatOwnCard(c));
        }
        System.out.println("------------------------------------------");
    }

    private String formatOwnCard(ICard c) {
        String colorInfo;
        if (c.isColorKnown()) {
            colorInfo = "Color: " + c.getFwColor().getLabel();
        } else if (!c.getKnownNotColors().isEmpty()) {
            String notColors = c.getKnownNotColors().stream().map(Color::getLabel).collect(Collectors.joining(", "));
            colorInfo = "Color: ? (no es " + notColors + ")";
        } else {
            colorInfo = "Color: ?";
        }

        String levelInfo;
        if (c.isLevelKnown()) {
            levelInfo = "Nro: " + c.getFwLevel();
        } else if (!c.getKnownNotLevels().isEmpty()) {
            String notLevels = c.getKnownNotLevels().stream().sorted().map(String::valueOf).collect(Collectors.joining(", "));
            levelInfo = "Nro: ? (no es " + notLevels + ")";
        } else {
            levelInfo = "Nro: ?";
        }

        return "[" + colorInfo + " | " + levelInfo + "]";
    }

    private String formatKnownStatus(ICard card) {
        if (card.isColorKnown() && card.isLevelKnown()) return "(sabe color y nro)";
        if (card.isColorKnown()) return "(sabe color)";
        if (card.isLevelKnown()) return "(sabe nro)";
        if (!card.getKnownNotColors().isEmpty() || !card.getKnownNotLevels().isEmpty()) return "(con descartes de pista)";
        return "(sin pistas)";
    }

    private void handleTurnAction() {
        boolean turnCompleted = false;
        while (!turnCompleted && !controller.isGameOver()) {
            System.out.println("\nElegí una acción:");
            System.out.println(" 1. Jugar una carta");
            System.out.println(" 2. Dar una pista a un compañero");
            System.out.println(" 3. Descartar una carta (recupera 1 pista)");
            System.out.println(" 4. Ver pila de descartes");
            System.out.println(" 5. Reordenar cartas de mi mano (no gasta turno)");

            int option = readInt("Opción (1-5): ", 1, 5);
            switch (option) {
                case 1 -> turnCompleted = handlePlayCard();
                case 2 -> turnCompleted = handleGiveClue();
                case 3 -> turnCompleted = handleDiscardCard();
                case 4 -> showDiscardPile();
                case 5 -> handleReorderHand();
            }
        }
    }

    private boolean handlePlayCard() {
        int handSize = controller.getPlayerHand(controller.getCurrentPlayer()).size();
        int idx = readInt("¿Qué número de carta querés jugar? (1-" + handSize + ", 0 para volver): ", 0, handSize);
        if (idx == 0) {
            clearScreen();
            renderBoard();
            return false;
        }
        return controller.playCard(idx - 1);
    }

    private boolean handleDiscardCard() {
        if (controller.getRemainingClues() >= 8) {
            System.out.println("\nTodas las fichas de pista están boca arriba (8/8); no podés descartar.");
            waitForEnter("Presioná ENTER para volver...");
            renderBoard();
            return false;
        }
        int handSize = controller.getPlayerHand(controller.getCurrentPlayer()).size();
        int idx = readInt("¿Qué número de carta querés descartar? (1-" + handSize + ", 0 para volver): ", 0, handSize);
        if (idx == 0) {
            clearScreen();
            renderBoard();
            return false;
        }
        return controller.discardCard(idx - 1);
    }

    private boolean handleGiveClue() {
        if (controller.getRemainingClues() <= 0) {
            System.out.println("\nNo quedan fichas de pista disponibles.");
            waitForEnter("Presioná ENTER para volver...");
            renderBoard();
            return false;
        }
        IPlayer current = controller.getCurrentPlayer();
        List<IPlayer> teammates = new ArrayList<>();
        for (IPlayer p : controller.getPlayers()) {
            if (!p.equals(current)) teammates.add(p);
        }

        System.out.println("¿A qué compañero querés darle una pista?");
        for (int i = 0; i < teammates.size(); i++) {
            System.out.println(" " + (i + 1) + ". " + teammates.get(i).getName());
        }
        int playerChoice = readInt("Jugador (0 para volver): ", 0, teammates.size());
        if (playerChoice == 0) {
            clearScreen();
            renderBoard();
            return false;
        }
        IPlayer target = teammates.get(playerChoice - 1);

        System.out.println("Tipo de pista: 1. Color  |  2. Valor numérico");
        int type = readInt("Elegí (1-2): ", 1, 2);

        if (type == 1) {
            Color[] colors = Color.values();
            for (int i = 0; i < colors.length; i++) {
                System.out.println(" " + (i + 1) + ". " + colors[i].getLabel());
            }
            int colorIdx = readInt("Color (1-" + colors.length + "): ", 1, colors.length);
            return controller.giveColorClue(target, colors[colorIdx - 1]);
        } else {
            int level = readInt("Valor numérico (1-5): ", 1, 5);
            return controller.giveLevelClue(target, level);
        }
    }

    private void handleReorderHand() {
        int handSize = controller.getPlayerHand(controller.getCurrentPlayer()).size();
        int from = readInt("Posición actual de la carta (1-" + handSize + ", 0 para cancelar): ", 0, handSize);
        if (from == 0) {
            clearScreen();
            renderBoard();
            return;
        }
        int to = readInt("Nueva posición (1-" + handSize + "): ", 1, handSize);
        if (controller.reorderHand(from - 1, to - 1)) {
            renderBoard();
        }
    }

    private void showDiscardPile() {
        clearScreen();
        List<? extends ICard> discarded = controller.getDiscardedCards();
        System.out.println("==========================================");
        System.out.println("      PILA DE DESCARTES (" + discarded.size() + " cartas)      ");
        System.out.println("==========================================");
        if (discarded.isEmpty()) {
            System.out.println("(Ninguna carta descartada todavía)");
        } else {
            for (ICard c : discarded) {
                System.out.print("[" + c.getFwColor().getLabel() + " " + c.getFwLevel() + "] ");
            }
            System.out.println();
        }
        System.out.println("==========================================");
        waitForEnter("Presioná ENTER para volver a tu tablero...");
        renderBoard();
    }

    private void waitForEnter(String prompt) {
        System.out.print("\n" + prompt);
        scanner.nextLine();
        clearScreen();
    }

    private static final boolean IS_WINDOWS =
            System.getProperty("os.name", "").toLowerCase().contains("win");

    /** Cantidad de líneas en blanco que se imprimen cuando la consola no soporta comandos de limpieza. */
    private static final int BLANK_LINES_FALLBACK = 60;

    /**
     * Limpia la pantalla según dónde se esté ejecutando el programa:
     * <ul>
     *   <li>Terminal real (System.console() != null): "cls" en Windows, secuencias ANSI en Linux/macOS.</li>
     *   <li>Consola de un IDE (IntelliJ, Eclipse...) o salida redirigida: esas consolas NO interpretan
     *       los comandos de limpieza, así que se empuja el contenido anterior fuera de la vista con
     *       líneas en blanco.</li>
     * </ul>
     */
    private static void clearScreen() {
        if (System.console() != null) {
            try {
                if (IS_WINDOWS) {
                    new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
                } else {
                    System.out.print("\033[H\033[2J\033[3J");
                    System.out.flush();
                }
                return;
            } catch (IOException e) {
                // si falla, se usa el método alternativo
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.print("\n".repeat(BLANK_LINES_FALLBACK));
        System.out.flush();
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= min && value <= max) {
                    return value;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Entrada inválida. Ingresá un número entre " + min + " y " + max + ".");
        }
    }
}
