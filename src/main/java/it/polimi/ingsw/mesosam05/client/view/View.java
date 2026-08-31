package it.polimi.ingsw.mesosam05.client.view;

import it.polimi.ingsw.mesosam05.common.dto.BoardDTO;
import it.polimi.ingsw.mesosam05.common.dto.PlayerDTO;

import java.util.List;


/**
 * Base class representing the User Interface (UI) of the client application.
 * <p>
 * This class acts as the foundational blueprint for specific UI implementations
 * (such as CLI or GUI). It exposes a set of empty or default methods that serve
 * as callback hooks. The network handlers invoke these methods to push asynchronous
 * server events (state changes, turn notifications, errors) to the client, following
 * an Observer-like pattern.
 * </p>
 */
public class View {

    /**
     * The registered username of the player running this client instance.
     * Used by child classes to filter personal data or highlight the player's own statistics.
     */

    protected String myUsername;

    /**
     * Sets the local username for this view.
     *
     * @param username The client's registered username.
     */
    public void setMyUsername(String username) {
        this.myUsername = username;
    }

    // --- NOTIFICATION METHODS (EVENTS DISPATCHED FROM THE SERVER) ---

    /**
     * Triggered when the lobby requirements are met and the match officially starts.
     *
     * @param initialBoard A Data Transfer Object representing the starting state of the game board.
     * @param players      A list of Data Transfer Objects representing all players and their initial resources.
     */
    public void onGameStarted(BoardDTO initialBoard, List<PlayerDTO> players) {}

    /**
     * Triggered when a generic update occurs on the game board or to the players' states during a round.
     *
     * @param board   The updated state of the game board.
     * @param players The updated list of players.
     */
    public void onBoardUpdated(BoardDTO board, List<PlayerDTO> players) {}

    /**
     * Triggered at the beginning of a new game round (or Era).
     *
     * @param roundNumber The number of the new round.
     * @param newBoard    The refreshed game board containing new offer tiles and drafted cards.
     * @param players     The current state of all players.
     */
    public void onRoundChanged(int roundNumber, BoardDTO newBoard, List<PlayerDTO> players) {}

    /**
     * Alerts the local player that it is currently their turn to perform the Totem Placement phase.
     */
    public void onTotemTurn() {}

    /**
     * Alerts the local player that it is currently their turn to perform the Card Draft phase.
     */
    public void onDraftTurn() {}

    /**
     * Displays a server-generated error message to the local player, usually following an invalid action.
     *
     * @param message The detailed error message describing what went wrong.
     */
    public void showErrorMessage(String message) {}

    /**
     * Triggered at the end of the final round. Announces the end of the game and displays the final rankings.
     *
     * @param finalRankings A list of players sorted by their final computed score, determining the winner.
     */
    public void onGameOver(List<PlayerDTO> finalRankings) {}

    /**
     * Handles critical network failures by alerting the user that the connection to the server has been lost.
     */
    public void printDisconesionError() {}

    /**
     * Triggered during the pre-game lobby phase whenever a player joins or leaves.
     *
     * @param newCount The current total number of players waiting in the lobby.
     */
    public void onPlayerCountChanged(int newCount) {}

    /**
     * Notifies the client that the active turn has passed to a specific player.
     *
     * @param activePlayer A Data Transfer Object containing the basic information of the player whose turn it is.
     */
    public void onTurnChanged(PlayerDTO activePlayer) {}

    /**
     * Receives the server's immediate response following a login or lobby creation attempt.
     *
     * @param loginResponse {@code true} if the login or creation was successful, {@code false} if it was rejected.
     */
    public void onServerLoginResponse(boolean loginResponse) {}

    /**
     * Synchronizes the mapping of player usernames to their respective chosen totem colors within the lobby.
     *
     * @param colors A map where the key is the player's username and the value is their assigned color as a string.
     */
    public void onTotemColorsUpdated(java.util.Map<String, String> colors) {}
}