package ar.edu.unlu.poo.hanabi.modelo;

/**
 * Administra dos contadores del juego: los errores (rayos de tormenta) y las fichas de pista.
 *
 * <ul>
 *   <li><b>Rayos:</b> empiezan en 0 y suben con cada carta jugada por error. Al llegar a 3, se pierde.</li>
 *   <li><b>Fichas de pista:</b> empiezan en 8. Dar una pista gasta una; descartar una carta (o
 *       completar un castillo) recupera una. Nunca pasan de 8 ni bajan de 0.</li>
 * </ul>
 */
public class MisstakeAndClueManager {
    /** Cantidad de rayos con la que se pierde la partida. */
    public static final int MAX_MISTAKES = 3;

    /** Cantidad máxima (y también inicial) de fichas de pista. */
    public static final int MAX_CLUES = 8;

    /** Rayos acumulados hasta ahora (errores cometidos). */
    private int issues;

    /** Fichas de pista que quedan disponibles para usar. */
    private int availableClues;

    /** Crea el gestor al comienzo de la partida: 0 rayos y las 8 fichas de pista disponibles. */
    public MisstakeAndClueManager() {
        this.issues = 0;
        this.availableClues = MAX_CLUES;
    }

    /**
     * Suma un rayo de tormenta (se llama cuando se juega una carta que no encaja).
     *
     * @return {@code true} si todavía no se alcanzó el límite (la partida puede seguir);
     *         {@code false} si ya se llegó a {@link #MAX_MISTAKES}
     */
    public boolean addMisstake() {
        issues++;
        return issues < MAX_MISTAKES;
    }

    /**
     * Indica si se alcanzó o superó el límite de rayos.
     *
     * @return {@code true} si hay 3 o más rayos (partida perdida)
     */
    public boolean hasExceededMistakes() {
        return issues >= MAX_MISTAKES;
    }

    /**
     * Devuelve una ficha de pista (por descartar una carta o completar un castillo).
     * No pasa de {@link #MAX_CLUES}.
     *
     * @return {@code true} si se recuperó una ficha; {@code false} si ya estaban todas disponibles
     */
    public boolean addClue() {
        if (availableClues >= MAX_CLUES) return false;
        availableClues++;
        return true;
    }

    /** Gasta una ficha de pista (se llama al dar una pista). No baja de 0. */
    public void useClue() {
        if (availableClues > 0) availableClues--;
    }

    /**
     * Indica si queda al menos una ficha de pista para usar.
     *
     * @return {@code true} si se puede dar una pista
     */
    public boolean isAvailableClue() {
        return availableClues > 0;
    }

    /**
     * Indica si todas las fichas están disponibles (ninguna gastada). En ese caso no se permite
     * descartar, porque no habría ficha que recuperar.
     *
     * @return {@code true} si hay 8 fichas disponibles
     */
    public boolean isAllUnusedClue() {
        return availableClues >= MAX_CLUES;
    }

    /**
     * Cantidad de rayos acumulados.
     *
     * @return rayos de 0 a 3
     */
    public int getIssues() {
        return issues;
    }

    /**
     * Cantidad de fichas de pista disponibles.
     *
     * @return fichas de 0 a 8
     */
    public int getAvailableClues() {
        return availableClues;
    }
}
