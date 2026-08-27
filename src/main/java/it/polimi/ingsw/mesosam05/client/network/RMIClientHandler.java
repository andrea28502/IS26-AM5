package it.polimi.ingsw.mesosam05.client.network;

import it.polimi.ingsw.mesosam05.client.view.View;
import it.polimi.ingsw.mesosam05.common.dto.BoardDTO;
import it.polimi.ingsw.mesosam05.common.dto.PlayerDTO;
import it.polimi.ingsw.mesosam05.common.network.VirtualClientRMI;
import it.polimi.ingsw.mesosam05.common.network.VirtualServerRMI;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

/**
 * Handles incoming RMI calls from the server to the client.
 * <p>
 * This class implements the {@link VirtualClientRMI} interface and is exported as a remote object
 * (extending {@link UnicastRemoteObject}). It acts as a listener that receives asynchronous updates,
 * state changes, and turn notifications from the remote server, delegating the actual visualization
 * and user interaction to the provided {@link View}.
 * It also manages a background heartbeat thread to detect server disconnections.
 * </p>
 */
public class RMIClientHandler extends UnicastRemoteObject implements VirtualClientRMI {
    private final View view;
    private boolean active = true;

    /**
     * Constructs a new RMI client handler and exports it to the RMI runtime.
     *
     * @param view The {@link View} (CLI or GUI) responsible for rendering the game state and showing messages.
     * @throws RemoteException If the object cannot be exported to the RMI runtime.
     */
    public RMIClientHandler(View view) throws RemoteException {
        super();
        this.view = view;
    }

    /**
     * Notifies the client that the game has officially started.
     *
     * @param initialBoard A Data Transfer Object representing the initial state of the game board.
     * @param players      A list of Data Transfer Objects representing all players in the game.
     * @throws RemoteException If a network error occurs during the remote call.
     */
    @Override
    public void onGameStarted(BoardDTO initialBoard, List<PlayerDTO> players) throws RemoteException {
        view.onGameStarted(initialBoard, players);
    }

    /**
     * Notifies the client of a general update to the game state (board or players) during a round.
     *
     * @param updatedBoard The updated state of the game board.
     * @param players      The updated list of players.
     * @throws RemoteException If a network error occurs during the remote call.
     */
    @Override
    public void onBoardUpdated(BoardDTO updatedBoard, List<PlayerDTO> players) throws RemoteException {
        view.onBoardUpdated(updatedBoard, players);
    }

    /**
     * Notifies the client that a new round has begun, providing the new board setup and current player states.
     *
     * @param roundNumber  The current round number.
     * @param newBoard     The refreshed state of the game board (e.g., new cards on the offer track).
     * @param players      The updated list of players.
     * @throws RemoteException If a network error occurs during the remote call.
     */
    @Override
    public void onRoundChanged(int roundNumber, BoardDTO newBoard, List<PlayerDTO> players) throws RemoteException {
        view.onRoundChanged(roundNumber, newBoard, players);
    }

    /**
     * Prompts the client to make a move during the "Totem Placement" phase.
     *
     * @throws RemoteException If a network error occurs during the remote call.
     */
    @Override
    public void onTotemTurn() throws RemoteException {
        view.onTotemTurn();
    }

    /**
     * Prompts the client to make a move during the "Card Draft" phase.
     *
     * @throws RemoteException If a network error occurs during the remote call.
     */
    @Override
    public void onDraftTurn() throws RemoteException {
        view.onDraftTurn();
    }

    /**
     * Displays an error message to the user, usually sent by the server after an invalid action.
     *
     * @param message The error message to display.
     * @throws RemoteException If a network error occurs during the remote call.
     */
    @Override
    public void showErrorMessage(String message) throws RemoteException {
        view.showErrorMessage(message);
    }

    /**
     * Notifies the client that the game has ended and provides the final results.
     *
     * @param finalRankings A list of players sorted by their final score, determining the winner.
     * @throws RemoteException If a network error occurs during the remote call.
     */
    @Override
    public void onGameOver(List<PlayerDTO> finalRankings) throws RemoteException {
        view.onGameOver(finalRankings);
    }

    /**
     * A lightweight method called by the server to verify if this client is still reachable and active.
     * Does not trigger any UI updates.
     *
     * @throws RemoteException If the client is unreachable.
     */
    @Override
    public void pingClient() throws RemoteException {
        // Empty implementation: used only for network reachability testing by the server.
    }

    /**
     * Starts a background thread that periodically pings the remote server to ensure the connection is alive.
     * <p>
     * If a ping fails (e.g., the server crashes or the network drops), it marks the connection as inactive
     * and triggers a disconnection error on the view.
     * </p>
     *
     * @param server The remote {@link VirtualServerRMI} instance to ping.
     * @throws RemoteException If an error occurs while initiating the heartbeat mechanism.
     */
    public void startHeartBeat(VirtualServerRMI server) throws RemoteException {
        new Thread(() -> {
            while (active) {
                try {
                    server.ping();
                    Thread.sleep(5000);
                } catch (RemoteException | InterruptedException e) {
                    active = false;
                    view.printDisconesionError();
                }
            }
        }).start();
    }

    /**
     * Updates the client on the current number of players waiting in the pre-game lobby.
     *
     * @param newCount The updated number of players currently in the lobby.
     */
    @Override
    public void onPlayerCountChanged(int newCount) {
        //System.out.println("DEBUG CLIENT: Invio update lobby via RMI. Conteggio: " + newCount);
        view.onPlayerCountChanged(newCount);
    }

    /**
     * Notifies the client that the turn has passed to a specific player.
     *
     * @param p A Data Transfer Object containing the basic information of the player whose turn it is.
     * @throws RemoteException If a network error occurs during the remote call.
     */
    @Override
    public void onTurnChanged(PlayerDTO p) throws RemoteException {
        view.onTurnChanged(p);
    }

    /**
     * Receives the server's response after a login or game creation attempt.
     *
     * @param loginResponse {@code true} if the login or creation was successful, {@code false} otherwise.
     */
    @Override
    public void onServerLoginResponse(boolean loginResponse) {
        view.onServerLoginResponse(loginResponse);
    }

    /**
     * Synchronizes the mapping of player usernames to their respective totem colors.
     *
     * @param colors A map where the key is the player's username and the value is the assigned color as a string.
     * @throws RemoteException If a network error occurs during the remote call.
     */
    @Override
    public void onTotemColorsUpdated(java.util.Map<String, String> colors) throws RemoteException {
        view.onTotemColorsUpdated(colors);
    }
}