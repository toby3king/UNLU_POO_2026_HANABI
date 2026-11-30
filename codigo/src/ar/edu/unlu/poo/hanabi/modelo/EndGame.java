package ar.edu.unlu.poo.hanabi.modelo;

/**
 * Motivos por los que puede terminar una partida.
 *
 * <p>Mientras la partida sigue en juego, {@code Table.endReason} vale {@code null}. Cuando
 * se cumple alguna de estas condiciones, {@code Table} guarda el motivo correspondiente y
 * la partida se considera terminada.</p>
 */
public enum EndGame {
    /** Los 5 castillos se completaron (llegaron a nivel 5). Es la victoria perfecta: 25 puntos. */
    CASTLE_COMPLETE("¡Todos los castillos de fuegos artificiales fueron completados!"),

    /** El mazo se agotó y ya se jugó la última ronda de turnos. */
    DECK_EMPTY("Se agotó el mazo y finalizó la última ronda."),

    /** Se llegó a 3 rayos de tormenta (3 jugadas erróneas). La partida se pierde y el puntaje es 0. */
    EXCEEDED_MISTAKE_LIMIT("Se alcanzó el límite de 3 rayos de tormenta.");

    /** Texto explicativo en español que la vista muestra en la pantalla de fin de partida. */
    private final String description;

    /**
     * Constructor del enum (se ejecuta una vez por cada constante).
     *
     * @param description texto que explica el motivo del final de la partida
     */
    EndGame(String description) {
        this.description = description;
    }

    /**
     * Devuelve el texto que explica por qué terminó la partida.
     *
     * @return descripción del motivo, lista para mostrar al jugador
     */
    public String getDescription() {
        return description;
    }
}
