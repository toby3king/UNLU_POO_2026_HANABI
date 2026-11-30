package ar.edu.unlu.poo.hanabi.modelo;

/** Administra errores (rayos) y fichas de pista disponibles. */
public class MisstakeAndClueManager {
    public static final int MAX_MISTAKES = 3;
    public static final int MAX_CLUES = 8;

    private int issues;
    private int availableClues;

    public MisstakeAndClueManager() {
        this.issues = 0;
        this.availableClues = MAX_CLUES;
    }

    public boolean addMisstake() {
        issues++;
        return issues < MAX_MISTAKES;
    }

    public boolean hasExceededMistakes() {
        return issues >= MAX_MISTAKES;
    }

    public boolean addClue() {
        if (availableClues >= MAX_CLUES) return false;
        availableClues++;
        return true;
    }

    public void useClue() {
        if (availableClues > 0) availableClues--;
    }

    public boolean isAvailableClue() {
        return availableClues > 0;
    }

    public boolean isAllUnusedClue() {
        return availableClues >= MAX_CLUES;
    }

    public int getIssues() {
        return issues;
    }

    public int getAvailableClues() {
        return availableClues;
    }
}
