package it.polimi.ingsw.mesosam05.server.network;

import it.polimi.ingsw.mesosam05.common.network.VirtualClientRMI;
import it.polimi.ingsw.mesosam05.common.network.VirtualServerRMI;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

/**
 * Concrete implementation of the Server's Remote Method Invocation (RMI) interface.
 * <p>
 * This class acts as the "Skeleton" or gateway for all RMI-based clients connecting to the server.
 * By extending {@link UnicastRemoteObject}, it allows its methods to be invoked remotely across
 * the network. Its primary responsibility is to receive remote requests, wrap the incoming RMI
 * client callback inside an adapter (see {@link RMIClientAdapter}), and delegate the execution
 * to the centralized {@link ServerHub} or the specific {@link GameRoom} controller.
 * <br>
 * <b>Architectural Note:</b> It intentionally catches game logic exceptions (like trying to place a totem
 * out of turn) and routes them through {@link #sendErrorSafely(String, String)} rather than crashing
 * the RMI connection, ensuring graceful error handling on the client side.
 * </p>
 */
public class RMIServerHandler extends UnicastRemoteObject implements VirtualServerRMI {

    /**
     * Reference to the central hub that manages all active game lobbies.
     */
    private final ServerHub hub;

    /**
     * Constructs the RMI Handler and exports the remote object to the RMI runtime.
     *
     * @param hub The centralized {@link ServerHub} managing game instances.
     * @throws RemoteException If the object cannot be exported to the RMI runtime.
     */
    public RMIServerHandler(ServerHub hub) throws RemoteException {
        super();
        this.hub = hub;
    }

    /**
     * Processes a client's request to join an existing lobby or create a new one.
     * <p>
     * Wraps the remote client callback ({@code VirtualClientRMI}) inside a protocol-agnostic
     * {@link RMIClientAdapter} before passing it to the central hub.
     * </p>
     *
     * @param username       The requested player username.
     * @param gameName       The target lobby name.
     * @param isNewGame      {@code true} if creating a new lobby, {@code false} if joining an existing one.
     * @param clientCallback The remote RMI reference allowing the server to push updates to the client.
     * @throws RemoteException If the underlying network connection fails or if lobby constraints are violated.
     */
    @Override
    public void joinOrCreateGame(String username, String gameName, boolean isNewGame, VirtualClientRMI clientCallback) throws RemoteException {
        try {
            RMIClientAdapter adapter = new RMIClientAdapter(clientCallback);
            hub.joinOrCreateGame(username, gameName, isNewGame, adapter);
            System.out.println("✅ Utente " + username + " entrato nella stanza '" + gameName + "' (RMI).");
        } catch (Exception e) {
            throw new RemoteException(e.getMessage());
        }
    }

    /**
     * Processes a client's request to officially start the game from the lobby.
     *
     * @param username The player initiating the start request.
     * @throws RemoteException If a network error occurs.
     */
    @Override
    public void startGame(String username) throws RemoteException {
        try {
            hub.getControllerForPlayer(username).handleStartRequest();
        } catch (Exception e) {
            sendErrorSafely(username, e.getMessage());
        }
    }

    /**
     * Processes a client's request to place their totem on a specific offer tile.
     *
     * @param username  The player making the move.
     * @param tileIndex The 1-based index of the chosen offer tile.
     * @throws RemoteException If a network error occurs.
     */
    @Override
    public void totemPlacement(String username, int tileIndex) throws RemoteException {
        try {
            hub.getControllerForPlayer(username).resolveTotemPlacement(username, tileIndex);
        } catch (Exception e) {
            sendErrorSafely(username, e.getMessage());
        }
    }

    /**
     * Processes a client's request to draft cards from the board.
     *
     * @param username      The player making the draft.
     * @param upperPicks    A list of requested upper row card indices.
     * @param lowerPicks    A list of requested lower row card indices.
     * @param buildingPicks A list of requested building card indices.
     * @throws RemoteException If a network error occurs.
     */
    @Override
    public void resolveTileDraft(String username, List<Integer> upperPicks, List<Integer> lowerPicks, List<Integer> buildingPicks) throws RemoteException {
        try {
            hub.getControllerForPlayer(username).resolveTileDraft(username, upperPicks, lowerPicks, buildingPicks);
        } catch (Exception e) {
            sendErrorSafely(username, e.getMessage());
        }
    }

    // =========================================================================
    // --- LOBBY COLOR SELECTION ---
    // =========================================================================

    /**
     * Processes a client's selection of a totem color during the pre-game lobby phase.
     * <p>
     * It locates the specific room the player is currently in and delegates the color
     * locking mechanism to the {@link GameRoom}, which handles the synchronized broadcasting
     * of the color state to all other clients.
     * </p>
     *
     * @param username The player selecting the color.
     * @param color    The string identifier of the chosen color.
     * @throws RemoteException If a network error occurs.
     */
    @Override
    public void chooseTotemColor(String username, String color) throws RemoteException {
        try {
            GameRoom room = hub.getRoomForPlayer(username);
            if (room != null) {
                // Pass the request to the Game Room, which stores the color and notifies everyone!
                room.handleTotemColorChoice(username, color);
            }
        } catch (Exception e) {
            sendErrorSafely(username, e.getMessage());
        }
    }

    /**
     * A simple, empty method used by the client to verify the connection is still alive.
     *
     * @throws RemoteException If the server is unreachable.
     */
    @Override
    public void ping() throws RemoteException {
        // Keep-alive heartbeat acknowledgment
    }

    /**
     * Helper method to safely route game logic exceptions back to the specific client
     * that caused them, without interrupting the main RMI execution thread.
     *
     * @param username The player who triggered the error.
     * @param message  The detailed error message to be displayed on their UI.
     */
    private void sendErrorSafely(String username, String message) {
        GameRoom room = hub.getRoomForPlayer(username);
        if (room != null) {
            room.sendError(username, message);
        }
    }

    /**
     * Retrieves a list of all currently active and joinable game rooms.
     *
     * @return A list of room names as Strings.
     * @throws RemoteException If a network error occurs.
     */
    @Override
    public List<String> getAvailableRooms() throws RemoteException {
        return hub.getAvailableRooms();
    }
}