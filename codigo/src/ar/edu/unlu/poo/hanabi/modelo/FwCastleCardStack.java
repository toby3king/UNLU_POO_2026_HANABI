package ar.edu.unlu.poo.hanabi.modelo;

/**
 * El "castillo" de un color: la pila donde se construye el espectáculo de fuegos artificiales
 * de ese color, jugando cartas en orden estricto 1, 2, 3, 4, 5.
 *
 * <p>El nivel actual del castillo es simplemente la cantidad de cartas que tiene: un castillo con
 * 3 cartas está en nivel 3 y la próxima carta jugable es la de número 4. Hay 5 castillos, uno
 * por cada {@link Color}, y cada uno aporta hasta 5 puntos al puntaje final.</p>
 */
public class FwCastleCardStack extends CardCollection {
    /** Color de este castillo: solo se aceptan cartas de este color. */
    private final Color fwColor;

    /**
     * Crea un castillo vacío (nivel 0) para el color indicado.
     *
     * @param color color del castillo
     */
    public FwCastleCardStack(Color color) {
        super();
        this.fwColor = color;
    }

    /**
     * Color de este castillo.
     *
     * @return el color
     */
    public Color getFwColor() {
        return fwColor;
    }

    /**
     * Nivel actual del castillo, de 0 (vacío) a 5 (completo). Coincide con la cantidad de
     * cartas colocadas y con los puntos que aporta este color.
     *
     * @return el nivel actual
     */
    public int getCurrentLevel() {
        return size();
    }

    /**
     * Solo es jugable si coincide el color y su nivel es exactamente el siguiente (size + 1).
     * Ejemplo: con el castillo en nivel 2, solo se puede jugar el 3 de ese color.
     *
     * @param card carta que se quiere jugar
     * @return {@code true} si la carta se puede colocar ahora en este castillo
     */
    public boolean isPlayable(Card card) {
        if (card == null || card.getFwColor() != fwColor || isFull()) return false;
        return card.getFwLevel() == size() + 1;
    }

    /**
     * Intenta colocar una carta en el castillo.
     *
     * @param card carta a jugar
     * @return {@code true} si era jugable y se colocó; {@code false} si no encajaba
     *         (en ese caso el castillo no cambia)
     */
    public boolean playCard(Card card) {
        if (!isPlayable(card)) return false;
        return putCard(card);
    }

    /**
     * El castillo está completo al llegar a 5 cartas.
     *
     * @return {@code true} si ya tiene el nivel 5
     */
    @Override
    public boolean isFull() {
        return size() >= 5;
    }
}
