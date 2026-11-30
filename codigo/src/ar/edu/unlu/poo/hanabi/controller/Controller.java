package ar.edu.unlu.poo.hanabi.controller;

import ar.edu.unlu.poo.hanabi.common.IObserver;
import ar.edu.unlu.poo.hanabi.modelo.Color;
import ar.edu.unlu.poo.hanabi.modelo.EndGame;
import ar.edu.unlu.poo.hanabi.modelo.Event;
import ar.edu.unlu.poo.hanabi.modelo.GameSetUp;
import ar.edu.unlu.poo.hanabi.modelo.ICard;
import ar.edu.unlu.poo.hanabi.modelo.IPlayer;
import ar.edu.unlu.poo.hanabi.modelo.Table;
import ar.edu.unlu.poo.hanabi.vista.IView;

import java.util.List;

public class Controller implements IObserver {
    private Table model;
    private IView view;

    /**
     * Crea el controlador sin partida todavía: la cantidad de jugadores la decide la vista,
     * así que el modelo se crea recién cuando la vista llama a {@link #createGame(int)}.
     */
    public Controller() {
    }

    /**
     * Crea la partida (mesa con el mazo estándar) para la cantidad de jugadores indicada y
     * se suscribe a sus eventos.
     *
     * @param numPlayers cantidad de jugadores (de 2 a 5)
     */
    public void createGame(int numPlayers) {
        this.model = new GameSetUp().createTable(numPlayers);
        this.model.addObserver(this);
    }

    public void setView(IView view) {
        this.view = view;
    }

    public boolean registerPlayer(String name, int age) {
        return model.addPlayer(name, age) != null;
    }

    public boolean playCard(int cardIndex) {
        return model.playCard(model.getCurrentPlayer(), cardIndex);
    }

    public boolean discardCard(int cardIndex) {
        return model.discardCard(model.getCurrentPlayer(), cardIndex);
    }

    public boolean giveColorClue(IPlayer target, Color color) {
        return model.giveColorClue(model.getCurrentPlayer(), target, color);
    }

    public boolean giveLevelClue(IPlayer target, int level) {
        return model.giveLevelClue(model.getCurrentPlayer(), target, level);
    }

    public boolean reorderHand(int fromIndex, int toIndex) {
        return model.reorderHand(model.getCurrentPlayer(), fromIndex, toIndex);
    }

    public IPlayer getCurrentPlayer() {
        return model.getCurrentPlayer();
    }

    public List<? extends IPlayer> getPlayers() {
        return model.getPlayers();
    }

    public List<? extends ICard> getPlayerHand(IPlayer player) {
        return model.getPlayerCards(player);
    }

    public List<? extends ICard> getDiscardedCards() {
        return model.getDiscardedCards();
    }

    public int getCastleLevel(Color color) {
        return model.getCastleLevel(color);
    }

    public int getRemainingClues() {
        return model.getRemainingClues();
    }

    public int getMistakes() {
        return model.getMisstakes();
    }

    public int getDeckSize() {
        return model.getDeckSize();
    }

    public int getScore() {
        return model.getScore();
    }

    public String getRating() {
        return model.getRating();
    }

    public boolean isLastRound() {
        return model.isLastRound();
    }

    public boolean isGameOver() {
        return model.isGameOver();
    }

    public EndGame getEndReason() {
        return model.getEndReason();
    }

    @Override
    public void update(Event event) {
        if (view == null) return;
        ICard resolved = model.getLastResolvedCard();
        String cardLabel = resolved != null
                ? "[" + resolved.getFwColor().getLabel() + " " + resolved.getFwLevel() + "]"
                : "";

        switch (event) {
            case INIT -> view.showActionOutcome(
                    "¡Todos los jugadores registrados! Comienza " + model.getCurrentPlayer().getName() + " (mayor edad).");
            case PLAYER_PLAY -> view.showActionOutcome(
                    "¡Excelente! Jugaste " + cardLabel + " y se colocó correctamente en el castillo.");
            case MISTAKE -> view.showActionOutcome(
                    "¡TORMENTA! Jugaste " + cardLabel + ", pero no encajaba en el castillo ("
                            + model.getMisstakes() + "/3 rayos).");
            case CLUE_GIVEN -> view.showActionOutcome(
                    model.getLastClueSummary() + "\nFichas de pista restantes: " + model.getRemainingClues() + "/8.");
            case CARD_DISCARDED -> view.showActionOutcome(
                    "Descartaste " + cardLabel + ". Recuperaste 1 ficha de pista ("
                            + model.getRemainingClues() + "/8).");
            case HAND_REORDERED -> view.showActionOutcome(
                    "Mano reordenada correctamente (esta acción no consume turno).");
            case GAME_OVER -> view.showGameOver();
        }
    }
}
