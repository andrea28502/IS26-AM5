package it.polimi.ingsw.mesosam05.server.model;

import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.GameErrorCode;
import it.polimi.ingsw.mesosam05.common.enumfile.RoundType;
import it.polimi.ingsw.mesosam05.common.exceptions.GameRuleException;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.board.BoardLoader;
import it.polimi.ingsw.mesosam05.server.model.board.OfferTile;
import it.polimi.ingsw.mesosam05.server.model.card.Card;
import it.polimi.ingsw.mesosam05.server.model.card.TribeCard;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.card.building.BuildingDeck;
import it.polimi.ingsw.mesosam05.server.model.card.event.Event;
import it.polimi.ingsw.mesosam05.server.model.interfaces.ModelInterface;
import it.polimi.ingsw.mesosam05.server.model.interfaces.ModelListener;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import it.polimi.ingsw.mesosam05.server.model.services.Deck;
import it.polimi.ingsw.mesosam05.server.model.services.DraftValidator;
import it.polimi.ingsw.mesosam05.server.model.services.ScoreManager;
import it.polimi.ingsw.mesosam05.server.model.services.TurnManager;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * The central controller class representing the Game Model.
 * It manages the game state, players, board, deck, and turn transitions,
 * implementing the Model in an MVC-like architecture.
 */
public class GameModel implements ModelInterface, Serializable {
    private static final long serialVersionUID = 1L;
    private List<Player> players = new ArrayList<>();
    private Board board;
    private Deck deck;
    private BuildingDeck buildingDeck;
    private TurnManager turnManager;
    private List<ModelListener> listeners = new ArrayList<>();
    private String gameName;

    /**
     * Initializes the game environment, players, decks, and board with starting resources.
     *
     * @param players The list of players participating in the game.
     */
    @Override
    public void setUpGame(List<Player> players) {
        this.players = players;
        this.deck = new Deck();
        this.board = new Board();
        this.buildingDeck = new BuildingDeck();
        this.turnManager = new TurnManager();
        this.turnManager.initializeFirstPlayer(players);
        for (int i = 0; i < players.size(); i++) {
            if (i == 0) {
                players.get(i).modifyFood(2, 0); // 1° giocatore: 2 cibo
            } else if (i == 1 || i == 2) {
                players.get(i).modifyFood(3, 0); // 2° e 3° giocatore: 3 cibo
            } else if (i == 3 || i == 4) {
                players.get(i).modifyFood(4, 0); // 4° e 5° giocatore: 4 cibo
            }
        }
        try {

            this.buildingDeck.buildDeck(players.size());

            board.getListBuildingsUpper().addAll(this.buildingDeck.getBEra1());

            this.deck = deck.buildDeck(players.size());
            int targetLower = players.size() + 1;
            int targetUpper = players.size() + 4;

            List<TribeCard> initialLower = new ArrayList<>();
            List<TribeCard> initialUpper = new ArrayList<>();

            while (initialLower.size() < targetLower && deck.getRemainingCardsCount() > 0) {
                TribeCard drawnCard = deck.drawCards(1).get(0);
                if (drawnCard instanceof Event) {
                    initialUpper.add(drawnCard);
                } else {
                    initialLower.add(drawnCard);
                }
            }

            while (initialUpper.size() < targetUpper && deck.getRemainingCardsCount() > 0) {
                initialUpper.add(deck.drawCards(1).get(0));
            }

            board.setListUp(initialUpper);
            board.setListLow(initialLower);
            board.setOfferTrack(BoardLoader.loadOfferTrack(players.size()));
            board.setOfferBase(BoardLoader.loadOfferBase(players.size()));
            notifyGameStarted();
            notifyTurnChanged(getCurrentPlayer());
        } catch (IllegalArgumentException e) {
            notifyIllegalMove("Players must be between 2 and 5, actual : " + players.size());
        }
        //notifyTurnChanged(turnManager.getCurrentPlayer());
    }


    /**
     * Prepares the board and deck for the next round by drawing new cards.
     */
    public void prepareNextRound() {
        int cardToDraw = this.players.size() + 4;


        if (deck.getRemainingCardsCount() < cardToDraw) {
            System.out.println("Warning: Not enough cards in deck. Remaining: " +
                    deck.getRemainingCardsCount() + ", Requested: " + cardToDraw);
        }

        List<TribeCard> newCards = this.deck.drawCards(cardToDraw);

        if (!newCards.isEmpty()) {
            int cardEra = newCards.get(0).getEra();
            if (cardEra > this.buildingDeck.getEra()) {
                this.buildingDeck.drawFromEra(Era.values()[cardEra - 1], this.board);
            }

            board.shiftCards(newCards);
        } else {
            System.out.println("Warning: No cards available to draw for next round");
        }
    }

    /**
     * Transitions to the next player and triggers state saving.
     *
     * @param gamePhase The current round type/phase.
     */
    public void nextPlayer(RoundType gamePhase) {
        turnManager.nextPlayer(this.board, this);
        notifyTurnChanged(getCurrentPlayer());
    }

    /**
     * Retrieves a player by their username.
     *
     * @param username The name of the player.
     * @return The Player object if found, null otherwise.
     */
    public Player getPlayerByNameOrNull(String username) {
        if (this.players == null) {
            return null;
        }
        for (Player p : this.players) {
            if (p != null && p.getName() != null && p.getName().equals(username)) {
                return p;
            }
        }
        return null;
    }

    /**
     * Transitions to the next game phase.
     */
    public void nextPhase() {
        turnManager.nextPhase(this.board, this);
        notifyTurnChanged(getCurrentPlayer());
    }

    /**
     * Handles the totem placement action for a player.
     *
     * @param player    The player placing the totem.
     * @param tileIndex The index of the tile on the offer track.
     * @throws GameRuleException If the move is illegal.
     */
    public void placeTotem(Player player, int tileIndex) {

        if (getPhase() != 1) {
            throw new GameRuleException(GameErrorCode.PHASE_NOT_VALID);
        }

        if (!player.equals(getCurrentPlayer())) {
            throw new GameRuleException(GameErrorCode.NOT_YOUR_TURN);
        }

        if (tileIndex < 1 || tileIndex > board.getOfferTrack().size()) {
            throw new GameRuleException(GameErrorCode.INVALID_TILE_INDEX);
        }

        OfferTile targetTile = board.getOfferTrack().get(tileIndex - 1);
        if (!targetTile.isAvailable()) throw new GameRuleException(GameErrorCode.TILE_ALREADY_OCCUPIED);

        targetTile.setTotemOwner(player);

        if (targetTile.getFoodAmount() > 0) {
            player.modifyFood(targetTile.getFoodAmount(), 0);
        }

        notifyBoardUpdated();
        nextPlayer(RoundType.PLACE_TOTEM);
    }

    /**
     * Notifies listeners that the round has changed.
     */
    public void notifyRoundChanged() {
        for(ModelListener listener : listeners) {
            listener.onRoundChanged(this.board, this);
        }
    }

    /**
     * Executes the drafting phase for a player, picking cards and buildings.
     *
     * @param player        The player drafting.
     * @param upperPicks    Indices of cards picked from the upper row.
     * @param lowerPicks    Indices of cards picked from the lower row.
     * @param buildingPicks Indices of buildings picked.
     */
    public void executeDraft(Player player, List<Integer> upperPicks, List<Integer> lowerPicks, List<Integer> buildingPicks) {
        // preparation for the draft and validation
        OfferTile activeTile = DraftValidator.validateAndGetActiveTile(this.board, player, getPhase());
        if (activeTile == null) return;

        DraftValidator.validateDraftPicks(this.board, player, activeTile, upperPicks, lowerPicks, buildingPicks);

        List<Integer> correctedLowerPicks = new ArrayList<>();
        if (lowerPicks != null) {
            for (Integer i : lowerPicks) {
                correctedLowerPicks.add(i > 0 ? -i : i);
            }
        }

        // the card is given to the player
        List<Card> draftedUpper = board.pickTribeCard(upperPicks);
        List<Card> draftedLower = board.pickTribeCard(correctedLowerPicks);

        //we avoid a null card
        if (draftedUpper != null) {
            for (Card c : draftedUpper) {
                if (c != null) {
                    c.getAcquiredBy(player, this.board);
                } else {
                    System.out.println("[ATTENZIONE] Il client ha richiesto una carta Upper vuota!");
                }
            }
        }

        if (draftedLower != null) {
            for (Card c : draftedLower) {
                if (c != null) {
                    c.getAcquiredBy(player, this.board);
                } else {
                    System.out.println("[ATTENZIONE] Il client ha richiesto una carta Lower vuota!");
                }
            }
        }

        if (buildingPicks != null && !buildingPicks.isEmpty()) {
            List<Card> draftedBuildings = board.pickBuildingCard(buildingPicks);
            if (draftedBuildings != null) {
                for (Card c : draftedBuildings) {
                    if (c != null) {
                        c.getAcquiredBy(player, this.board);
                    }
                }
            }
        }

        // the board is reset

        int foodGained = board.nextPlayerTurn(activeTile);

        if (player.getTribe().getBuildings() != null) {
            for (Building b : player.getTribe().getBuildings()) {
                if (b.getEffect() != null) {
                    if (foodGained != 0) {
                        b.getEffect().onAction("TOTEM_RETURN", player, null);
                    }
                }
            }
        }

        //we ask the turn manager if we need to change era
        turnManager.nextPlayer(this.board, this);

        //notify the board changes
        notifyBoardUpdated();
        notifyTurnChanged(getCurrentPlayer());
    }


    /**
     * Registers a listener for model events.
     *
     * @param l The listener to add.
     */
    public void addModelListener(ModelListener l) { this.listeners.add(l); }

    /**
     * Calculates the winners of the game.
     *
     * @return A sorted list of players by final score.
     */
    @Override
    public List<Player> calculateFinalScore() {
        return ScoreManager.calculateWinners(this.players);
    }

    /**
     * Ends the game and notifies all listeners of the results.
     */
    public void terminateGame(){
        List<Player> winners = calculateFinalScore();
        for (ModelListener listener : listeners){
            listener.onGameOver(winners);
        }
    }

    /**
     * Notifies listeners about an illegal move.
     *
     * @param message The error message to report.
     */
    public void notifyIllegalMove(String message) {
        for (ModelListener l : listeners) {
            l.onIllegalMove(message);
        }
    }

    /**
     * Notifies listeners that the number of players has changed.
     */
    public void notifyNewPlayer() {
        System.out.println("Number of players : "+players.size());
        System.out.println("la lista è lunga : "+listeners.size());
        for (ModelListener l : listeners) {
            l.onPlayerCountChanged(players.size());
        }
    }

    /**
     * Notifies listeners of the result of a login request.
     *
     * @param loginResponse True if login was successful.
     */
    public void notifyServerLoginResponse(boolean loginResponse) {
        for (ModelListener l : listeners) {
            l.onServerLoginResponse(loginResponse);
        }
    }

    /**
     * Notifies listeners that the game has started.
     */
    private void notifyGameStarted() {
        for (ModelListener l : listeners) {
            l.onGameStarted(this.board, this.players);
        }
    }

    /**
     * Notifies listeners that the game is over and cleans up persistent data.
     */
    public void notifyGameOver() {
        List<Player> winners = calculateFinalScore();
        for (ModelListener l : listeners) {
            l.onGameOver(winners);
        }
    }

    /**
     * Notifies listeners that the game board state has been updated.
     */
    private void notifyBoardUpdated() {
        for (ModelListener l : listeners) {
            l.onBoardUpdated(this.board, this.players);
        }
    }

    /**
     * Gets the current round number.
     *
     * @return The round number.
     */
    public int getRound() {
        return turnManager != null ? turnManager.getRound() : 1;
    }

    /**
     * Gets the current game board.
     *
     * @return The Board object.
     */
    public Board getBoard() { return board; }

    /**
     * Sets the game board.
     *
     * @param board The Board object.
     */
    public void setBoard(Board board) { this.board = board; }

    /**
     * Gets the list of players.
     *
     * @return A list of Player objects.
     */
    public List<Player> getPlayers() { return players; }

    /**
     * Sets the list of players.
     *
     * @param players A list of Player objects.
     */
    public void setPlayers(List<Player> players) { this.players = players; }

    /**
     * Gets the current game phase.
     *
     * @return The phase integer.
     */
    public int getPhase() {
        return turnManager != null ? turnManager.getPhase() : 1;
    }

    /**
     * Gets the current active player.
     *
     * @return The current Player object.
     */
    public Player getCurrentPlayer() {
        return turnManager != null ? turnManager.getCurrentPlayer() : null;
    }

    /**
     * Gets the main game deck.
     *
     * @return The Deck object.
     */
    public Deck getDeck() { return this.deck; }

    /**
     * Gets the current era of the game.
     *
     * @return The current Era.
     */
    public Era getCurrentEra() {
        return Era.fromValue(buildingDeck.getEra());
    }

    /**
     * Notifies listeners that the turn has passed to a new player.
     *
     * @param p The player whose turn it is now.
     */
    public void notifyTurnChanged(Player p){
        //System.out.println("allora, ora tocca a ... "+p.getName());
        //PlayerDTO playerDTO = DTOMapper.toPlayerDTO(p);
        for (ModelListener l : listeners) {
            l.onTurnChanged(p);
        }
    }

    /**
     * Gets the turn manager instance.
     *
     * @return The TurnManager object.
     */
    public TurnManager getTurnManager() {
        return turnManager;
    }
}
