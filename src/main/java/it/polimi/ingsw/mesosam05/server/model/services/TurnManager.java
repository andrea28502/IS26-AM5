package it.polimi.ingsw.mesosam05.server.model.services;

import it.polimi.ingsw.mesosam05.server.model.GameModel;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.board.OfferTile;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.io.Serializable;
import java.util.List;

/**
 * Manages the turn and phase progression for the game.
 * It handles the transition between the totem placement phase (Phase 1)
 * and the drafting phase (Phase 2), as well as round incrementation.
 */
public class TurnManager implements Serializable {
    private int round;
    private int phase;
    private Player currentPlayer;
    private final int MAX_ROUNDS = 10;

    /**
     * Initializes the TurnManager with default values (Round 1, Phase 1).
     */
    public TurnManager() {
        this.round = 1;
        this.phase = 1;
    }

    /**
     * Sets the initial current player for the game start.
     *
     * @param players The list of players in the game.
     */
    public void initializeFirstPlayer(List<Player> players) {
        if (!players.isEmpty()) {
            this.currentPlayer = players.get(0);
        }
    }

    /**
     * Advances to the next player based on the current phase.
     *
     * @param board     The current game board.
     * @param gameModel The current game model instance.
     */
    public void nextPlayer(Board board, GameModel gameModel) {
        if (phase == 1) {
            List<Player> players = gameModel.getPlayers();
            int currentIndex = players.indexOf(currentPlayer);
            if (currentIndex >= 0 && currentIndex + 1 < players.size()) {
                currentPlayer = players.get(currentIndex + 1);
            } else {
                nextPhase(board, gameModel);
            }
        } else if (phase == 2) {
            currentPlayer = null;
            for (OfferTile tile : board.getOfferTrack()) {
                if (tile.getTotemOwner() != null) {
                    currentPlayer = tile.getTotemOwner();
                    break;
                }
            }
            if (currentPlayer == null) {
                nextPhase(board, gameModel);
            }
        }
    }

    /**
     * Advances the game to the next phase or round.
     *
     * @param board     The current game board.
     * @param gameModel The current game model instance.
     */
    public void nextPhase(Board board, GameModel gameModel) {
        if (this.phase == 1) {
            this.phase = 2;
            nextPlayer(board, gameModel);
        } else {
            this.phase = 1;
            nextRound(board, gameModel);

            // new game order
            if (!board.getTurnOrderTile().isEmpty()) {
                List<Player> newTurnOrder = new java.util.ArrayList<>(board.getTurnOrderTile());

                // managing of offline players
                for (Player p : gameModel.getPlayers()) {
                    if (!newTurnOrder.contains(p)) {
                        newTurnOrder.add(p);
                    }
                }

                gameModel.setPlayers(newTurnOrder);
                board.getTurnOrderTile().clear();
                this.currentPlayer = gameModel.getPlayers().get(0);
            } else {
                this.currentPlayer = gameModel.getPlayers().get(0);
            }
        }
    }

    /**
     * Increments the round counter and triggers event resolution.
     * Checks for game-over conditions.
     *
     * @param board     The current game board.
     * @param gameModel The current game model instance.
     */
    private void nextRound(Board board, GameModel gameModel) {
        EventManager.resolveEvents(board, gameModel.getPlayers(), this.round);

        if (this.round >= MAX_ROUNDS) {
            gameModel.notifyGameOver();
        } else {
            gameModel.prepareNextRound();
            gameModel.notifyRoundChanged();
        }
        this.round++;
    }

    public int getRound() { return round; }
    public int getPhase() { return phase; }
    public Player getCurrentPlayer() { return currentPlayer; }

    public void setCurrentPlayer(Player currentPlayer) { this.currentPlayer = currentPlayer; }
    public void setRound(int round) {
        this.round = round;
    }
    public void setPhase(int phase) {this.phase = phase;}
}