package hanabi.model;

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
    private Boolean init=false;
    private boolean lastRound=false;

    public Table(Deck deck, int maxPlayers) {
        this.gameDeck = deck;
        this.gameDiscard = new DiscardStack();
        this.players = new TurnAndPlayerManager(maxPlayers);
        this.missAndCl = new MisstakeAndClueManager();
        this.fwCastles = new EnumMap<>(Color.class);
        for (Color color : Color.values()) {
            fwCastles.put(color, new FwCastleCardStack(color));
        }
        this.observers = new ArrayList<>();
    }

    public boolean playCard(IPlayer player, ICard card) {
        Player concretePlayer=(Player) player;
        Card concreteCard=(Card) card;
        if (!player.equals(players.playerInTurn())){
            return false;
        } else if (! concretePlayer.inHand(card)) {
            return false;
        }
        FwCastleCardStack castle= fwCastles.get(card.getFwColor());

        boolean played=castle.playCard(concreteCard);

        if (played) {

            concretePlayer.giveCard(gameDeck.takeCard());
            notify(Event.PLAYER_PLAY);
        }

        players.advanceTurn();
    return true;
    }

    public boolean useClue(IPlayer player) {
        // TODO: validar turno y disponibilidad de pistas.
        Player concretePlayer=(Player) player;
        if (!player.equals(players.playerInTurn()))
            return false;
        if (!missAndCl.isAvailableClue())
            return false;

        missAndCl.useClue();
        players.advanceTurn();
        return true;
    }

    public boolean discardCard(IPlayer player, ICard card) {
        Player concretePlayer=(Player) player;
        Card concreteCard=(Card) card;

        if (!player.equals(players.playerInTurn()) || missAndCl.isAllUnusedClue()) {
            return false;
        }else if (! concretePlayer.inHand(card)) {
            return false;
        }

        concretePlayer.removeCard(concreteCard);
        gameDiscard.discard(concreteCard);
        players.advanceTurn();
        notify(Event.PLAYER_PLAY);
        return true;
    }

    /** Devuelve una copia de las cartas visibles, no la colección interna. */
    public List<? extends ICard> getPlayerCards(IPlayer player) {
        Player concretePlayer=(Player) player;
        return concretePlayer.getHand();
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

    public IPlayer addPlayer(String name, int age) {
        Player player = new Player(age, name);

        if (!players.isAllPlayerConnected())
        {players.addPlayer(player);
            if (players.isAllPlayerConnected()){
                this.startGame();
            }
        return player;
        }
        else {
            return null;
        }

    }



    private void startGame(){
        init=true;
        gameDeck.dealInitialCards(players.getPlayers());
        players.playerInTurn();
        this.notify(Event.INIT);
        
    }
    private EndGame gameOver() {
        // TODO: determinar el motivo del final.
        return null;
    }

    @Override
    public void addObserver(IObserver observer) {
        if (observer != null && !observers.contains(observer)) observers.add(observer);
    }

    @Override
    public void notify(Event event) {
        for (IObserver observer : List.copyOf(observers)) {
            observer.update(event);
        }
    }
}
