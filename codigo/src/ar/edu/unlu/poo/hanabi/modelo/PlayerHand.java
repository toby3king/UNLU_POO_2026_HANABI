package ar.edu.unlu.poo.hanabi.modelo;

import java.util.List;

/**
 * La mano de un jugador: sus cartas, con un máximo de 4 o 5 según la cantidad de jugadores.
 *
 * <p>Las cartas se mantienen en el orden en que el jugador las tiene "físicamente"; por eso se
 * puede reordenar con {@link #moveCard(int, int)}.</p>
 */
public class PlayerHand extends CardCollection {
    /** Cantidad máxima de cartas que admite esta mano. */
    private final int maxCards;

    /** Crea una mano vacía con capacidad para 5 cartas (valor por defecto). */
    public PlayerHand() {
        this(5);
    }

    /**
     * Crea una mano vacía con la capacidad indicada.
     *
     * @param maxCards cantidad máxima de cartas
     */
    public PlayerHand(int maxCards) {
        super();
        this.maxCards = maxCards;
    }

    /**
     * La mano está llena cuando tiene la cantidad máxima de cartas.
     *
     * @return {@code true} si ya no admite más cartas
     */
    @Override
    public boolean isFull() {
        return size() >= maxCards;
    }

    /**
     * Quita una carta concreta de la mano. Versión pública del método protegido de la clase padre.
     *
     * @param card carta a quitar
     * @return {@code true} si se quitó
     */
    public boolean takeCard(Card card) {
        return super.takeCard(card);
    }

    /**
     * Quita y devuelve la carta en la posición dada, validando que la posición exista.
     *
     * @param index posición de la carta, empezando en 0
     * @return la carta quitada, o {@code null} si la posición no es válida
     */
    public Card takeCardAt(int index) {
        if (index < 0 || index >= size()) return null;
        return super.takeCard(index);
    }

    /**
     * Mueve una carta de una posición a otra. Las demás cartas se corren para dejarle lugar.
     * Ejemplo: en [A, B, C, D], {@code moveCard(0, 2)} deja [B, C, A, D].
     *
     * @param fromIndex posición actual de la carta, empezando en 0
     * @param toIndex   nueva posición, empezando en 0
     * @return {@code true} si se movió; {@code false} si alguna posición está fuera de la mano
     */
    public boolean moveCard(int fromIndex, int toIndex) {
        if (fromIndex < 0 || fromIndex >= size() || toIndex < 0 || toIndex >= size()) {
            return false;
        }
        Card moving = cards.remove(fromIndex);
        cards.add(toIndex, moving);
        return true;
    }

    /**
     * Devuelve las cartas de la mano en orden.
     *
     * @return lista no modificable de cartas
     */
    public List<Card> getHand() {
        return getCards();
    }
}
