package ar.edu.unlu.poo.hanabi.modelo;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Card implements ICard {
    private final Integer fireworkLevel;
    private final Color fireworkColor;
    private boolean colorKnown;
    private boolean levelKnown;
    private final Set<Color> knownNotColors;
    private final Set<Integer> knownNotLevels;

    public Card(Integer fwLevel, Color fwColor) {
        this.fireworkLevel = Objects.requireNonNull(fwLevel, "fwLevel");
        this.fireworkColor = Objects.requireNonNull(fwColor, "fwColor");
        this.colorKnown = false;
        this.levelKnown = false;
        this.knownNotColors = EnumSet.noneOf(Color.class);
        this.knownNotLevels = new HashSet<>();
    }

    @Override
    public Color getFwColor() {
        return fireworkColor;
    }

    @Override
    public Integer getFwLevel() {
        return fireworkLevel;
    }

    @Override
    public boolean isColorKnown() {
        return colorKnown;
    }

    @Override
    public boolean isLevelKnown() {
        return levelKnown;
    }

    @Override
    public Set<Color> getKnownNotColors() {
        return Collections.unmodifiableSet(knownNotColors);
    }

    @Override
    public Set<Integer> getKnownNotLevels() {
        return Collections.unmodifiableSet(knownNotLevels);
    }

    public void revealColor() {
        this.colorKnown = true;
    }

    public void eliminateColor(Color color) {
        if (!colorKnown && color != null && color != fireworkColor) {
            knownNotColors.add(color);
        }
    }

    public void revealLevel() {
        this.levelKnown = true;
    }

    public void eliminateLevel(int level) {
        if (!levelKnown && level != fireworkLevel) {
            knownNotLevels.add(level);
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Card other)) return false;
        return Objects.equals(fireworkLevel, other.fireworkLevel)
                && fireworkColor == other.fireworkColor;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fireworkLevel, fireworkColor);
    }

    @Override
    public String toString() {
        return fireworkColor.getLabel() + " " + fireworkLevel;
    }
}
