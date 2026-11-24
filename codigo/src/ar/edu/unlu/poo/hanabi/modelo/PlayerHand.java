package hanabi.model;

import java.util.List;

public class PlayerHand extends CardCollection {
    private static final int MAX_CARDS = 5;

    public PlayerHand() {
        super();
    }

    @Override
    public boolean isFull() {
        return size() >= MAX_CARDS;
    }

    /** Extrae una carta de la mano por índice. */
    public boolean takeCard(Card card) {
        return super.takeCard(card);
    }

    public List<Card> getHand(){
        return getCards();
    }
}
