package it.polimi.ingsw.mesosam05.client.network;

import java.util.List;

/**
 * Defines the standard contract for client-to-server communication.
 * <p>
 * This interface abstracts the underlying network protocol (e.g., RMI or TCP Sockets),
 * allowing the client application to send commands and game actions to the remote server
 * in a uniform manner, regardless of the chosen connection technology.
 * </p>
 */
public interface ServerConnection {

    /**
     * Sends a request to the server to either create a new game lobby or join an existing one.
     *
     * @param username The desired username for the player.
     * @param gameName The name of the lobby to join or create.
     * @param isNew    {@code true} to request the creation of a new lobby, {@code false} to join an existing one.
     * @throws Exception If the server rejects the request (e.g., duplicate username, full lobby) or if a network error occurs.
     */
    void joinOrCreateGame(String username, String gameName, boolean isNew) throws Exception;

    /**
     * Requests the server to start the game for the current lobby.
     * <p>
     * Typically, this command is only accepted if the lobby has reached the minimum required number
     * of players and is issued by a valid player within that lobby.
     * </p>
     *
     * @param username The username of the player issuing the start command.
     * @throws Exception If the game cannot be started (e.g., not enough players) or if a network error occurs.
     */
    void startGame(String username) throws Exception;

    /**
     * Submits a player's action to place their totem on a specific offer tile during the Totem Placement phase.
     *
     * @param username  The username of the player making the move.
     * @param tileIndex The index (or identifier) of the chosen offer tile on the board.
     * @throws Exception If the placement is invalid (e.g., tile already occupied, not the player's turn) or if a network error occurs.
     */
    void totemPlacement(String username, int tileIndex) throws Exception;

    /**
     * Submits a player's drafted cards to the server during the Card Draft phase.
     *
     * @param username      The username of the player submitting the draft.
     * @param upperPicks    A list of indices representing the chosen cards from the upper row.
     * @param lowerPicks    A list of indices representing the chosen cards from the lower row.
     * @param buildingPicks A list of indices representing the chosen building cards.
     * @throws Exception If the drafted selection violates game rules or if a network error occurs.
     */
    void resolveTileDraft(String username, List<Integer> upperPicks, List<Integer> lowerPicks, List<Integer> buildingPicks) throws Exception;

    /**
     * Submits a player's choice for their totem color to the server.
     *
     * @param username The username of the player selecting the color.
     * @param color    A string representing the chosen color (e.g., "RED", "BLUE").
     * @throws Exception If the color is already taken, invalid, or if a network error occurs.
     */
    void chooseTotemColor(String username, String color) throws Exception;

    /**
     * Retrieves a list of currently active and joinable game lobbies from the server.
     *
     * @return A {@link List} of strings, where each string represents the name of an available room.
     * @throws Exception If a network error occurs while fetching the active rooms from the server.
     */
    List<String> getAvailableRooms() throws Exception;
}