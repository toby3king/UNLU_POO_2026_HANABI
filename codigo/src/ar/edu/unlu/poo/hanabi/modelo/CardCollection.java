package ar.edu.unlu.poo.hanabi.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Colección base de cartas. Las subclases definen su capacidad. */
public abstract class CardCollection {
    protected final List<Card> cards;

    protected CardCollection() {
        this.cards = new ArrayList<>();
    }

    protected CardCollection(List<Card> cardList) {
        this.cards = new ArrayList<>(Objects.requireNonNull(cardList, "cardList"));
    }

    protected boolean takeCard(Card card) {
        for (int i = 0; i < cards.size(); i++) {
            if (cards.get(i) == card) {
                cards.remove(i);
                return true;
            }
        }
        return cards.remove(card);
    }

    protected Card takeCard(int index) {
        return cards.remove(index);
    }

    protected Card takeCard() {
        if (isEmpty()) return null;
        return cards.remove(size() - 1);
    }

    protected List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    protected void shuffle() {
        Collections.shuffle(cards);
    }

    public Card viewCard(int index) {
        return cards.get(index);
    }

    public boolean putCard(Card card) {
        if (card == null || isFull()) return false;
        cards.add(card);
        return true;
    }

    public boolean isEmpty() {
        return cards.isEmpty();
    }

    public int size() {
        return cards.size();
    }

    public abstract boolean isFull();
}
