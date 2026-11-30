package ar.edu.unlu.poo.hanabi.modelo;

/**
 * Colores de los fuegos artificiales del juego.
 *
 * <p>Hanabi tiene 5 colores. Cada color tiene su propio "castillo" (una pila donde se
 * van jugando las cartas de 1 a 5 en orden) y 10 cartas en el mazo.</p>
 *
 * <p>Es un enum porque los colores son un conjunto fijo y conocido: así el compilador
 * impide usar un color inexistente y se puede recorrer con {@code Color.values()}.</p>
 */
public enum Color {
    /** Fuegos artificiales rojos. */
    RED("Rojo"),
    /** Fuegos artificiales verdes. */
    GREEN("Verde"),
    /** Fuegos artificiales azules. */
    BLUE("Azul"),
    /** Fuegos artificiales blancos. */
    WHITE("Blanco"),
    /** Fuegos artificiales amarillos. */
    YELLOW("Amarillo");

    /** Nombre en español que se le muestra al jugador (por ejemplo "Rojo"). */
    private final String label;

    /**
     * Constructor del enum (se ejecuta una vez por cada constante: RED, GREEN, etc.).
     *
     * @param label nombre en español que se mostrará en pantalla para este color
     */
    Color(String label) {
        this.label = label;
    }

    /**
     * Devuelve el nombre en español del color, pensado para mostrarlo en la vista.
     *
     * @return el texto del color, por ejemplo "Rojo" o "Amarillo"
     */
    public String getLabel() {
        return label;
    }
}
