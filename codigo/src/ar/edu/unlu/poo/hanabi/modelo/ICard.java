package ar.edu.unlu.poo.hanabi.modelo;

import java.util.Set;

/**
 * Vista pública y de solo lectura de una carta.
 *
 * <p>El controlador y la vista trabajan con esta interfaz en lugar de con {@link Card}, de modo
 * que no pueden modificar la carta (no ven métodos como {@code revealColor()}). Solo pueden
 * consultarla.</p>
 *
 * <p>Una carta tiene dos tipos de información: la <b>real</b> (color y número que realmente
 * tiene) y la <b>conocida</b> (lo que su dueño sabe gracias a las pistas recibidas). La vista
 * decide qué mostrar: al dueño solo le enseña lo conocido; a los compañeros les muestra todo.</p>
 */
public interface ICard {
    /**
     * Color real de la carta (el dueño no debería verlo salvo que se lo hayan dicho).
     *
     * @return el color del fuego artificial
     */
    Color getFwColor();

    /**
     * Número real de la carta, de 1 a 5.
     *
     * @return el nivel del fuego artificial
     */
    Integer getFwLevel();

    /**
     * Indica si el dueño ya sabe el color de esta carta (porque recibió una pista de ese color).
     *
     * @return {@code true} si el color es conocido por el dueño
     */
    boolean isColorKnown();

    /**
     * Indica si el dueño ya sabe el número de esta carta (porque recibió una pista de ese número).
     *
     * @return {@code true} si el número es conocido por el dueño
     */
    boolean isLevelKnown();

    /**
     * Colores que el dueño sabe que esta carta NO es (por pistas de color que no la incluyeron).
     *
     * @return conjunto de colores descartados (no modificable)
     */
    Set<Color> getKnownNotColors();

    /**
     * Números que el dueño sabe que esta carta NO es (por pistas de número que no la incluyeron).
     *
     * @return conjunto de números descartados (no modificable)
     */
    Set<Integer> getKnownNotLevels();
}
