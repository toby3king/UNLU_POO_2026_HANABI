package ar.edu.unlu.poo.hanabi.modelo;

import java.util.Set;

/** Vista pública mínima de una carta. */
public interface ICard {
    Color getFwColor();
    Integer getFwLevel();
    boolean isColorKnown();
    boolean isLevelKnown();
    Set<Color> getKnownNotColors();
    Set<Integer> getKnownNotLevels();
}
