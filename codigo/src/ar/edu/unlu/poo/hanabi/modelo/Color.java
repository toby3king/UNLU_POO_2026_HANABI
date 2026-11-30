package ar.edu.unlu.poo.hanabi.modelo;


public enum Color {
    RED("Rojo"),
    GREEN("Verde"),
    BLUE("Azul"),
    WHITE("Blanco"),
    YELLOW("Amarillo");

    private final String label;

    Color(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
