package ar.edu.unlu.poo.hanabi.modelo;

public class FwCastleCardStack extends CardCollection {
    private final Color fwColor;

    public FwCastleCardStack(Color color) {
        super();
        this.fwColor = color;
    }

    public Color getFwColor() {
        return fwColor;
    }

    public int getCurrentLevel() {
        return size();
    }

    /** Solo es jugable si coincide el color y su nivel es exactamente el siguiente (size + 1). */
    public boolean isPlayable(Card card) {
        if (card == null || card.getFwColor() != fwColor || isFull()) return false;
        return card.getFwLevel() == size() + 1;
    }

    public boolean playCard(Card card) {
        if (!isPlayable(card)) return false;
        return putCard(card);
    }

    @Override
    public boolean isFull() {
        return size() >= 5;
    }
}
