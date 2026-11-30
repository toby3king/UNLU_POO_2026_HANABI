package ar.edu.unlu.poo.hanabi.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Colección base de cartas: la clase padre de todo lo que "guarda cartas" en el juego.
 *
 * <p>De ella heredan {@link Deck} (mazo), {@link DiscardStack} (descartes), {@link PlayerHand}
 * (mano de un jugador) y {@link FwCastleCardStack} (castillo de un color). Todas comparten la
 * lógica de agregar, quitar y mirar cartas; lo único que cambia es la capacidad, que cada
 * subclase define en {@link #isFull()}.</p>
 *
 * <p>Es {@code abstract} porque no tiene sentido crear una colección "genérica": siempre se
 * crea alguna de las subclases.</p>
 */
public abstract class CardCollection {
    /**
     * Lista interna donde se guardan las cartas. Es {@code protected} para que las subclases
     * (por ejemplo {@code Deck}) puedan manipularla directamente. El final de la lista es la
     * "cima" de la pila.
     */
    protected final List<Card> cards;

    /** Crea una colección vacía. */
    protected CardCollection() {
        this.cards = new ArrayList<>();
    }

    /**
     * Crea una colección con una copia de las cartas dadas (así modificar la lista original
     * después no afecta a esta colección).
     *
     * @param cardList cartas iniciales; no puede ser {@code null}
     * @throws NullPointerException si {@code cardList} es {@code null}
     */
    protected CardCollection(List<Card> cardList) {
        this.cards = new ArrayList<>(Objects.requireNonNull(cardList, "cardList"));
    }

    /**
     * Quita una carta concreta de la colección. Primero busca la <b>misma instancia</b> (por
     * referencia, {@code ==}); si no la encuentra, intenta quitar una carta "igual"
     * (mismo color y número) con {@code remove}.
     *
     * @param card carta a quitar
     * @return {@code true} si se quitó alguna carta
     */
    protected boolean takeCard(Card card) {
        for (int i = 0; i < cards.size(); i++) {
            if (cards.get(i) == card) {
                cards.remove(i);
                return true;
            }
        }
        return cards.remove(card);
    }

    /**
     * Quita y devuelve la carta de la posición indicada.
     *
     * @param index posición de la carta, empezando en 0
     * @return la carta quitada
     * @throws IndexOutOfBoundsException si la posición no es válida (las subclases que lo
     *         exponen, como {@code PlayerHand}, validan antes)
     */
    protected Card takeCard(int index) {
        return cards.remove(index);
    }

    /**
     * Quita y devuelve la última carta (la de la cima).
     *
     * @return la carta de la cima, o {@code null} si la colección está vacía
     */
    protected Card takeCard() {
        if (isEmpty()) return null;
        return cards.remove(size() - 1);
    }

    /**
     * Devuelve todas las cartas en una lista que no se puede modificar (para que nadie de
     * afuera agregue o quite cartas sin pasar por los métodos de la colección).
     *
     * @return vista de solo lectura de las cartas
     */
    protected List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    /** Mezcla las cartas en orden aleatorio (se usa al crear el mazo). */
    protected void shuffle() {
        Collections.shuffle(cards);
    }

    /**
     * Mira una carta sin quitarla de la colección.
     *
     * @param index posición de la carta, empezando en 0
     * @return la carta en esa posición
     * @throws IndexOutOfBoundsException si la posición no es válida
     */
    public Card viewCard(int index) {
        return cards.get(index);
    }

    /**
     * Agrega una carta al final de la colección (a la cima), siempre que haya lugar.
     *
     * @param card carta a agregar
     * @return {@code true} si se agregó; {@code false} si la carta es {@code null} o la
     *         colección está llena según {@link #isFull()}
     */
    public boolean putCard(Card card) {
        if (card == null || isFull()) return false;
        cards.add(card);
        return true;
    }

    /**
     * Indica si no hay ninguna carta.
     *
     * @return {@code true} si la colección está vacía
     */
    public boolean isEmpty() {
        return cards.isEmpty();
    }

    /**
     * Cantidad de cartas que hay actualmente.
     *
     * @return número de cartas
     */
    public int size() {
        return cards.size();
    }

    /**
     * Indica si la colección alcanzó su capacidad máxima. Cada subclase define su propio
     * criterio (la mano se llena con 4 o 5 cartas, el castillo con 5, los descartes nunca).
     *
     * @return {@code true} si no admite más cartas
     */
    public abstract boolean isFull();
}
