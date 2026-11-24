package hanabi.model;

public class FwCastleCardStack extends CardCollection {
    private final Color fwColor;

    public FwCastleCardStack(Color color) {
        super();
        this.fwColor = color;
    }

    public Color getFwColor() {
        return fwColor;
    }

    public boolean isPlayable(Card card) {
        if (card == null || card.getFwColor() != fwColor || isFull()) return false;
        return true;
    }

    /** Añade la carta si respeta el orden del fuego artificial. */
    public boolean playCard(Card card) {
        if (!isPlayable(card)) return false;
        return putCard(card);
    }

    @Override
    public boolean isFull() {
        return size() >= 5;
    }
}
