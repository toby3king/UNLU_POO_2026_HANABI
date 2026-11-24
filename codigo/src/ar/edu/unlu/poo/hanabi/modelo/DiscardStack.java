package hanabi.model;

public class DiscardStack extends CardCollection {
    public DiscardStack() {
        super();
    }

    public Card showTopCard() {
        if (isEmpty()) return null;
        return viewCard(cards.size() - 1);
    }
    public void discard(Card card){
        putCard(card);
    }

    @Override
    public boolean isFull() {
        return false;
    }
}
