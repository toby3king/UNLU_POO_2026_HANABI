package ar.edu.unlu.poo.hanabi.modelo;

import java.util.List;

public class DiscardStack extends CardCollection {
    public DiscardStack() {
        super();
    }

    public Card showTopCard() {
        if (isEmpty()) return null;
        return viewCard(cards.size() - 1);
    }

    public void discard(Card card) {
        putCard(card);
    }

    public List<Card> getDiscardedCards() {
        return getCards();
    }

    @Override
    public boolean isFull() {
        return false;
    }
}
