package ar.edu.unlu.poo.hanabi.modelo;

import java.util.List;

/**
 * El mazo de robo: de acá salen las cartas que se reparten al empezar y las que se roban
 * después de jugar o descartar.
 *
 * <p>Las cartas se mezclan al crear el mazo. La cima del mazo es el final de la lista, y
 * {@link #dealCard()} siempre saca de ahí.</p>
 */
public class Deck extends CardCollection {
    /**
     * Cantidad total de cartas con las que arrancó el mazo (50 en el juego estándar).
     * Se usa en {@link #isFull()}.
     */
    private final int deckLength;

    /**
     * Crea el mazo con las cartas dadas y las mezcla.
     *
     * @param cards  cartas que forman el mazo
     * @param length cantidad total de cartas del mazo completo (define cuándo está "lleno")
     */
    public Deck(List<Card> cards, int length) {
        super(cards);
        this.deckLength = length;
        shuffle();
    }

    /**
     * El mazo está "lleno" cuando tiene todas las cartas con las que empezó. En la práctica
     * solo sirve al principio, porque a partir de ahí el mazo solo pierde cartas.
     *
     * @return {@code true} si el mazo tiene su cantidad inicial de cartas
     */
    @Override
    public boolean isFull() {
        return this.size() >= deckLength;
    }

    /**
     * Saca y devuelve la carta de la cima del mazo (robar una carta).
     *
     * @return la carta robada, o {@code null} si el mazo está vacío
     */
    public Card dealCard() {
        if (isEmpty()) return null;
        return takeCard(cards.size() - 1);
    }

    /**
     * Reparte las cartas iniciales: da una carta a cada jugador por vez, en ronda, hasta que
     * todos tengan {@code cardsPerPlayer} cartas (como se reparte en la mesa real).
     *
     * @param players        jugadores que reciben cartas
     * @param cardsPerPlayer cuántas cartas recibe cada uno
     */
    public void dealInitialCards(List<Player> players, int cardsPerPlayer) {
        for (int i = 0; i < cardsPerPlayer; i++) {
            for (Player player : players) {
                Card dealt = dealCard();
                if (dealt != null) {
                    player.giveCard(dealt);
                }
            }
        }
    }
}
