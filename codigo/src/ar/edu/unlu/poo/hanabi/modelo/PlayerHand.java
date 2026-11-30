package ar.edu.unlu.poo.hanabi.modelo;

import java.util.List;

public class PlayerHand extends CardCollection {
    private final int maxCards;

    public PlayerHand() {
        this(5);
    }

    public PlayerHand(int maxCards) {
        super();
        this.maxCards = maxCards;
    }

    @Override
    public boolean isFull() {
        return size() >= maxCards;
    }

    public boolean takeCard(Card card) {
        return super.takeCard(card);
    }

    public Card takeCardAt(int index) {
        if (index < 0 || index >= size()) return null;
        return super.takeCard(index);
    }

    public boolean moveCard(int fromIndex, int toIndex) {
        if (fromIndex < 0 || fromIndex >= size() || toIndex < 0 || toIndex >= size()) {
            return false;
        }
        Card moving = cards.remove(fromIndex);
        cards.add(toIndex, moving);
        return true;
    }

    public List<Card> getHand() {
        return getCards();
    }
}
