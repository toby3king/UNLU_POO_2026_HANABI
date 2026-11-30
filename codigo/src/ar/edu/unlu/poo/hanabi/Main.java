package ar.edu.unlu.poo.hanabi;

import ar.edu.unlu.poo.hanabi.controller.Controller;
import ar.edu.unlu.poo.hanabi.modelo.GameSetUp;
import ar.edu.unlu.poo.hanabi.modelo.Table;
import ar.edu.unlu.poo.hanabi.vista.ConsoleView;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ConsoleView.clearScreen();
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== BIENVENIDO A HANABI (POO - UNLu) ===");

        int numPlayers = 0;
        while (numPlayers < 2 || numPlayers > 5) {
            System.out.print("Cantidad de jugadores (2 a 5): ");
            try {
                numPlayers = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException ignored) {
            }
        }

        GameSetUp setup = new GameSetUp();
        Table table = setup.createTable(numPlayers);
        Controller controller = new Controller(table);
        ConsoleView view = new ConsoleView(controller);
        controller.setView(view);

        for (int i = 1; i <= numPlayers; i++) {
            System.out.print("Nombre del jugador " + i + ": ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) name = "Jugador " + i;

            int age = 0;
            while (age <= 0) {
                System.out.print("Edad de " + name + ": ");
                try {
                    age = Integer.parseInt(scanner.nextLine().trim());
                } catch (NumberFormatException ignored) {
                }
            }
            controller.registerPlayer(name, age);
        }

        view.start();
    }
}
