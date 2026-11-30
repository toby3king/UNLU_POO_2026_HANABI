package ar.edu.unlu.poo.hanabi;

import ar.edu.unlu.poo.hanabi.controller.Controller;
import ar.edu.unlu.poo.hanabi.vista.ConsoleView;
import ar.edu.unlu.poo.hanabi.vista.IView;

public class Main {
    public static void main(String[] args) {
        Controller controller = new Controller();
        IView view = new ConsoleView(controller);
        controller.setView(view);
        view.start();
    }
}
