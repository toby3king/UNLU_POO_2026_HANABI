package ar.edu.unlu.poo.hanabi;

import ar.edu.unlu.poo.hanabi.controller.Controller;
import ar.edu.unlu.poo.hanabi.modelo.GameSetUp;
import ar.edu.unlu.poo.hanabi.modelo.Table;
import ar.edu.unlu.poo.hanabi.vista.ConsoleView;
import ar.edu.unlu.poo.hanabi.vista.IView;

import java.util.Scanner;

/**
 * Punto de ensamblado de la aplicación: es el único lugar donde se crean (y se conectan)
 * el modelo, el controlador y la vista.
 */
public class Main {
    public static void main(String[] args) {
        // Un único Scanner sobre la entrada estándar, compartido con la vista
        // (dos Scanner sobre System.in pueden perder líneas por el buffer interno).
        Scanner scanner = new Scanner(System.in);

        System.out.println("=== BIENVENIDO A HANABI (POO - UNLu) ===");
        int numPlayers = readPlayers(scanner);

        // Modelo
        Table model = new GameSetUp().createTable(numPlayers);

        // Controlador (recibe el modelo ya creado) y suscripción a sus eventos
        Controller controller = new Controller(model);
        model.addObserver(controller);

        // Vista
        IView view = new ConsoleView(controller, scanner);
        controller.setView(view);

        view.start();
    }

    /** Pide por consola la cantidad de jugadores (2 a 5) hasta recibir un valor válido. */
    private static int readPlayers(Scanner scanner) {
        while (true) {
            System.out.print("Cantidad de jugadores (2 a 5): ");
            try {
                int n = Integer.parseInt(scanner.nextLine().trim());
                if (n >= 2 && n <= 5) return n;
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Entrada inválida. Ingresá un número entre 2 y 5.");
        }
    }
}
