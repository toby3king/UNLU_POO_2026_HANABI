package ar.edu.unlu.poo.hanabi.modelo;

import java.util.List;

/**
 * La pila de descartes: acá van las cartas descartadas y las cartas jugadas por error.
 *
 * <p>No tiene límite de capacidad. Sirve para que los jugadores puedan consultar qué cartas
 * ya salieron del juego y así deducir cuáles quedan.</p>
 */
public class DiscardStack extends CardCollection {
    /** Crea una pila de descartes vacía. */
    public DiscardStack() {
        super();
    }

    /**
     * Mira la última carta descartada sin quitarla.
     *
     * @return la carta de la cima, o {@code null} si todavía no se descartó ninguna
     */
    public Card showTopCard() {
        if (isEmpty()) return null;
        return viewCard(cards.size() - 1);
    }

    /**
     * Agrega una carta a los descartes.
     *
     * @param card carta descartada
     */
    public void discard(Card card) {
        putCard(card);
    }

    /**
     * Devuelve todas las cartas descartadas, en el orden en que se descartaron.
     *
     * @return lista no modificable de cartas
     */
    public List<Card> getDiscardedCards() {
        return getCards();
    }

    /**
     * Los descartes nunca se llenan: siempre admiten más cartas.
     *
     * @return siempre {@code false}
     */
    @Override
    public boolean isFull() {
        return false;
    }
}
