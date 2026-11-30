package ar.edu.unlu.poo.hanabi.modelo;

import ar.edu.unlu.poo.hanabi.common.IObservable;
import ar.edu.unlu.poo.hanabi.common.IObserver;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class Table implements IObservable {
    private final Deck gameDeck;
    private final DiscardStack gameDiscard;
    private final TurnAndPlayerManager players;
    private final MisstakeAndClueManager missAndCl;
    private final Map<Color, FwCastleCardStack> fwCastles;
    private final List<IObserver> observers;
    private final int cardsPerPlayer;

    private boolean init = false;
    private boolean lastRound = false;
    private int finalTurnsRemaining = 0;
    private EndGame endReason = null;
    private Card lastResolvedCard = null;
    private String lastClueSummary = "";

    public Table(Deck deck, int maxPlayers) {
        if (maxPlayers < 2 || maxPlayers > 5) {
            throw new IllegalArgumentException("Hanabi admite entre 2 y 5 jugadores.");
        }
        this.gameDeck = deck;
        this.gameDiscard = new DiscardStack();
        this.players = new TurnAndPlayerManager(maxPlayers);
        this.missAndCl = new MisstakeAndClueManager();
        this.cardsPerPlayer = (maxPlayers <= 3) ? 5 : 4;
        this.fwCastles = new EnumMap<>(Color.class);
        for (Color color : Color.values()) {
            fwCastles.put(color, new FwCastleCardStack(color));
        }
        this.observers = new ArrayList<>();
    }

    public boolean playCard(IPlayer player, int cardIndex) {
        if (!canAct(player)) return false;
        Player concretePlayer = (Player) player;
        Card concreteCard = concretePlayer.removeCardAt(cardIndex);
        if (concreteCard == null) return false;

        this.lastResolvedCard = concreteCard;
        this.lastClueSummary = "";

        FwCastleCardStack castle = fwCastles.get(concreteCard.getFwColor());
        boolean played = castle.playCard(concreteCard);

        if (played) {
            if (castle.isFull()) {
                missAndCl.addClue();
            }
            drawReplacementCard(concretePlayer);
            updateEndStateAfterTurn();
            if (!isGameOver()) {
                players.advanceTurn();
            }
            notify(Event.PLAYER_PLAY);
            if (isGameOver()) {
                notify(Event.GAME_OVER);
            }
        } else {
            gameDiscard.discard(concreteCard);
            missAndCl.addMisstake();
            drawReplacementCard(concretePlayer);
            updateEndStateAfterTurn();
            if (!isGameOver()) {
                players.advanceTurn();
            }
            notify(Event.MISTAKE);
            if (isGameOver()) {
                notify(Event.GAME_OVER);
            }
        }
        return true;
    }

    public boolean giveColorClue(IPlayer giver, IPlayer receiver, Color color) {
        if (!canAct(giver) || receiver == null || giver.equals(receiver) || color == null) {
            return false;
        }
        if (!missAndCl.isAvailableClue()) return false;

        Player target = (Player) receiver;
        int matches = 0;
        for (Card c : target.getHand()) {
            if (c.getFwColor() == color) {
                c.revealColor();
                matches++;
            } else {
                c.eliminateColor(color);
            }
        }
        this.lastResolvedCard = null;
        this.lastClueSummary = matches > 0
                ? giver.getName() + " le indicó a " + target.getName() + " sus cartas de color " + color.getLabel() + " (" + matches + ")."
                : giver.getName() + " le indicó a " + target.getName() + " que NO tiene cartas de color " + color.getLabel() + ".";

        missAndCl.useClue();
        updateEndStateAfterTurn();
        if (!isGameOver()) {
            players.advanceTurn();
        }
        notify(Event.CLUE_GIVEN);
        if (isGameOver()) {
            notify(Event.GAME_OVER);
        }
        return true;
    }

    public boolean giveLevelClue(IPlayer giver, IPlayer receiver, int level) {
        if (!canAct(giver) || receiver == null || giver.equals(receiver) || level < 1 || level > 5) {
            return false;
        }
        if (!missAndCl.isAvailableClue()) return false;

        Player target = (Player) receiver;
        int matches = 0;
        for (Card c : target.getHand()) {
            if (c.getFwLevel() == level) {
                c.revealLevel();
                matches++;
            } else {
                c.eliminateLevel(level);
            }
        }
        this.lastResolvedCard = null;
        this.lastClueSummary = matches > 0
                ? giver.getName() + " le indicó a " + target.getName() + " sus cartas con número " + level + " (" + matches + ")."
                : giver.getName() + " le indicó a " + target.getName() + " que NO tiene cartas con número " + level + ".";

        missAndCl.useClue();
        updateEndStateAfterTurn();
        if (!isGameOver()) {
            players.advanceTurn();
        }
        notify(Event.CLUE_GIVEN);
        if (isGameOver()) {
            notify(Event.GAME_OVER);
        }
        return true;
    }

    public boolean discardCard(IPlayer player, int cardIndex) {
        if (!canAct(player) || missAndCl.isAllUnusedClue()) {
            return false;
        }
        Player concretePlayer = (Player) player;
        Card concreteCard = concretePlayer.removeCardAt(cardIndex);
        if (concreteCard == null) return false;

        this.lastResolvedCard = concreteCard;
        this.lastClueSummary = "";

        gameDiscard.discard(concreteCard);
        missAndCl.addClue();
        drawReplacementCard(concretePlayer);
        updateEndStateAfterTurn();

        if (!isGameOver()) {
            players.advanceTurn();
        }
        notify(Event.CARD_DISCARDED);
        if (isGameOver()) {
            notify(Event.GAME_OVER);
        }
        return true;
    }

    public boolean reorderHand(IPlayer player, int fromIndex, int toIndex) {
        if (!canAct(player)) return false;
        boolean moved = ((Player) player).moveCard(fromIndex, toIndex);
        if (moved) {
            notify(Event.HAND_REORDERED);
        }
        return moved;
    }

    private boolean canAct(IPlayer player) {
        return init && !isGameOver() && player != null && player.equals(players.playerInTurn());
    }

    private void drawReplacementCard(Player player) {
        if (!gameDeck.isEmpty()) {
            Card drawn = gameDeck.dealCard();
            if (drawn != null) {
                player.giveCard(drawn);
            }
            if (gameDeck.isEmpty() && !lastRound) {
                lastRound = true;
                finalTurnsRemaining = players.getPlayers().size() + 1;
            }
        }
    }

    private void updateEndStateAfterTurn() {
        if (missAndCl.hasExceededMistakes()) {
            endReason = EndGame.EXCEEDED_MISTAKE_LIMIT;
            return;
        }
        if (areAllCastlesComplete()) {
            endReason = EndGame.CASTLE_COMPLETE;
            return;
        }
        if (lastRound) {
            finalTurnsRemaining--;
            if (finalTurnsRemaining <= 0) {
                endReason = EndGame.DECK_EMPTY;
            }
        }
    }

    private boolean areAllCastlesComplete() {
        for (FwCastleCardStack stack : fwCastles.values()) {
            if (!stack.isFull()) return false;
        }
        return true;
    }

    public IPlayer addPlayer(String name, int age) {
        if (players.isAllPlayerConnected()) return null;
        Player player = new Player(age, name, cardsPerPlayer);
        if (players.addPlayer(player)) {
            if (players.isAllPlayerConnected()) {
                this.startGame();
            }
            return player;
        }
        return null;
    }

    private void startGame() {
        init = true;
        players.selectStartingPlayer();
        gameDeck.dealInitialCards(players.getPlayers(), cardsPerPlayer);
        this.notify(Event.INIT);
    }

    public IPlayer getCurrentPlayer() {
        return players.playerInTurn();
    }

    public List<? extends IPlayer> getPlayers() {
        return players.getPlayers();
    }

    public List<? extends ICard> getPlayerCards(IPlayer player) {
        if (!(player instanceof Player concretePlayer)) return List.of();
        return concretePlayer.getHand();
    }

    public List<? extends ICard> getDiscardedCards() {
        return gameDiscard.getDiscardedCards();
    }

    public ICard getLastResolvedCard() {
        return lastResolvedCard;
    }

    public String getLastClueSummary() {
        return lastClueSummary;
    }

    public int getMisstakes() {
        return missAndCl.getIssues();
    }

    public int getDeckSize() {
        return gameDeck.size();
    }

    public int getRemainingClues() {
        return missAndCl.getAvailableClues();
    }

    public ICard getFwCastle(Color color) {
        FwCastleCardStack stack = fwCastles.get(color);
        if (stack == null || stack.isEmpty()) return null;
        return stack.viewCard(stack.size() - 1);
    }

    public int getCastleLevel(Color color) {
        FwCastleCardStack stack = fwCastles.get(color);
        return stack == null ? 0 : stack.getCurrentLevel();
    }

    public int getScore() {
        if (endReason == EndGame.EXCEEDED_MISTAKE_LIMIT) return 0;
        int total = 0;
        for (FwCastleCardStack stack : fwCastles.values()) {
            total += stack.getCurrentLevel();
        }
        return total;
    }

    public String getRating() {
        int score = getScore();
        if (score <= 5) return "¡Dios mío! La multitud abucheó a los maestros pirotécnicos.";
        if (score <= 10) return "Pobre! Apenas cosechan algunos aplausos.";
        if (score <= 15) return "OK! Los espectadores han visto mejores espectáculos.";
        if (score <= 20) return "¡Bueno! El público está contento.";
        if (score <= 24) return "¡Muy bien! El público está entusiasmado!";
        return "Legendario! El público nunca olvidará este espectáculo!";
    }

    public boolean isGameStarted() {
        return init;
    }

    public boolean isGameOver() {
        return endReason != null;
    }

    public boolean isLastRound() {
        return lastRound;
    }

    public EndGame getEndReason() {
        return endReason;
    }

    @Override
    public void addObserver(IObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void notify(Event event) {
        for (IObserver observer : List.copyOf(observers)) {
            observer.update(event);
        }
    }
}
