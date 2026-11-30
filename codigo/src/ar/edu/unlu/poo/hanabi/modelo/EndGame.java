package ar.edu.unlu.poo.hanabi.modelo;

/** Motivos por los que puede finalizar una partida. */
public enum EndGame {
    CASTLE_COMPLETE("¡Todos los castillos de fuegos artificiales fueron completados!"),
    DECK_EMPTY("Se agotó el mazo y finalizó la última ronda."),
    EXCEEDED_MISTAKE_LIMIT("Se alcanzó el límite de 3 rayos de tormenta.");

    private final String description;

    EndGame(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
