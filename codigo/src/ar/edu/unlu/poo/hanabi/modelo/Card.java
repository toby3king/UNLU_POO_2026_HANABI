package ar.edu.unlu.poo.hanabi.modelo;

import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Una carta del juego: un fuego artificial con un color y un número del 1 al 5.
 *
 * <p>Además de sus datos reales, la carta recuerda <b>lo que su dueño sabe sobre ella</b>.
 * Cada vez que un compañero le da una pista a su dueño, la carta se actualiza:</p>
 * <ul>
 *   <li>Si la pista la incluye, se marca como "conocida" (color o número revelado).</li>
 *   <li>Si la pista NO la incluye, se anota qué es lo que NO es (por ejemplo "no es rojo").</li>
 * </ul>
 *
 * <p>Implementa {@link ICard} para que la vista pueda consultarla sin poder modificarla.</p>
 */
public class Card implements ICard {
    /** Número real de la carta (1 a 5). No cambia nunca, por eso es {@code final}. */
    private final Integer fireworkLevel;

    /** Color real de la carta. No cambia nunca, por eso es {@code final}. */
    private final Color fireworkColor;

    /** {@code true} si el dueño ya sabe el color de la carta (recibió una pista de ese color que la incluía). */
    private boolean colorKnown;

    /** {@code true} si el dueño ya sabe el número de la carta (recibió una pista de ese número que la incluía). */
    private boolean levelKnown;

    /**
     * Colores que el dueño sabe que esta carta NO es. Se llena cuando recibe una pista de color
     * que no incluyó a esta carta. Es un {@link EnumSet} porque es una estructura eficiente
     * para conjuntos de valores de un enum.
     */
    private final Set<Color> knownNotColors;

    /**
     * Números que el dueño sabe que esta carta NO es. Se llena cuando recibe una pista de
     * número que no incluyó a esta carta.
     */
    private final Set<Integer> knownNotLevels;

    /**
     * Crea una carta nueva. Al nacer, nadie sabe nada sobre ella: no hay color ni número
     * revelados y no hay descartes.
     *
     * @param fwLevel número de la carta (1 a 5); no puede ser {@code null}
     * @param fwColor color de la carta; no puede ser {@code null}
     * @throws NullPointerException si alguno de los dos parámetros es {@code null}
     */
    public Card(Integer fwLevel, Color fwColor) {
        this.fireworkLevel = Objects.requireNonNull(fwLevel, "fwLevel");
        this.fireworkColor = Objects.requireNonNull(fwColor, "fwColor");
        this.colorKnown = false;
        this.levelKnown = false;
        this.knownNotColors = EnumSet.noneOf(Color.class);
        this.knownNotLevels = new HashSet<>();
    }

    /** {@inheritDoc} */
    @Override
    public Color getFwColor() {
        return fireworkColor;
    }

    /** {@inheritDoc} */
    @Override
    public Integer getFwLevel() {
        return fireworkLevel;
    }

    /** {@inheritDoc} */
    @Override
    public boolean isColorKnown() {
        return colorKnown;
    }

    /** {@inheritDoc} */
    @Override
    public boolean isLevelKnown() {
        return levelKnown;
    }

    /**
     * {@inheritDoc}
     * Devuelve una vista no modificable para que nadie de afuera pueda alterar los descartes.
     */
    @Override
    public Set<Color> getKnownNotColors() {
        return Collections.unmodifiableSet(knownNotColors);
    }

    /**
     * {@inheritDoc}
     * Devuelve una vista no modificable para que nadie de afuera pueda alterar los descartes.
     */
    @Override
    public Set<Integer> getKnownNotLevels() {
        return Collections.unmodifiableSet(knownNotLevels);
    }

    /**
     * Marca el color de la carta como conocido por su dueño.
     * Lo llama {@code Table} cuando una pista de color incluye a esta carta.
     */
    public void revealColor() {
        this.colorKnown = true;
    }

    /**
     * Anota que esta carta NO es del color indicado. Lo llama {@code Table} cuando se da una
     * pista de color que no incluyó a esta carta.
     *
     * <p>No hace nada si el color ya es conocido (no tiene sentido descartar colores cuando ya
     * se sabe cuál es), si el color es {@code null}, o si el color coincide con el real
     * (no se puede descartar el color verdadero).</p>
     *
     * @param color color que se descarta
     */
    public void eliminateColor(Color color) {
        if (!colorKnown && color != null && color != fireworkColor) {
            knownNotColors.add(color);
        }
    }

    /**
     * Marca el número de la carta como conocido por su dueño.
     * Lo llama {@code Table} cuando una pista de número incluye a esta carta.
     */
    public void revealLevel() {
        this.levelKnown = true;
    }

    /**
     * Anota que esta carta NO tiene el número indicado. Lo llama {@code Table} cuando se da una
     * pista de número que no incluyó a esta carta.
     *
     * <p>No hace nada si el número ya es conocido o si coincide con el número real.</p>
     *
     * @param level número que se descarta
     */
    public void eliminateLevel(int level) {
        if (!levelKnown && level != fireworkLevel) {
            knownNotLevels.add(level);
        }
    }

    /**
     * Dos cartas se consideran iguales si tienen el mismo color y el mismo número
     * (no se compara lo que el dueño sabe de ellas).
     *
     * @param obj objeto a comparar
     * @return {@code true} si es una carta con igual color y número
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Card other)) return false;
        return Objects.equals(fireworkLevel, other.fireworkLevel)
                && fireworkColor == other.fireworkColor;
    }

    /**
     * Código hash coherente con {@link #equals(Object)}: se calcula con color y número.
     *
     * @return el código hash de la carta
     */
    @Override
    public int hashCode() {
        return Objects.hash(fireworkLevel, fireworkColor);
    }

    /**
     * Representación en texto de la carta, por ejemplo {@code "Rojo 3"}.
     *
     * @return color (en español) y número separados por un espacio
     */
    @Override
    public String toString() {
        return fireworkColor.getLabel() + " " + fireworkLevel;
    }
}
