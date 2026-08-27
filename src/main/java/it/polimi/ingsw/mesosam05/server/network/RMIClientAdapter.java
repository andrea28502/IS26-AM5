package it.polimi.ingsw.mesosam05.server.network;

import it.polimi.ingsw.mesosam05.common.dto.BoardDTO;
import it.polimi.ingsw.mesosam05.common.dto.PlayerDTO;
import it.polimi.ingsw.mesosam05.common.network.VirtualClient;
import it.polimi.ingsw.mesosam05.common.network.VirtualClientRMI;

import java.rmi.RemoteException;
import java.util.List;

/**
 * Adapter class that bridges the RMI-specific client interface with the generic server interface.
 * <p>
 * This class implements the <b>Adapter Design Pattern</b>. The core server logic (like {@code GameRoom})
 * expects to interact with a protocol-agnostic {@link VirtualClient}. However, Java RMI requires that
 * all remote methods throw a {@link RemoteException}. This adapter wraps the {@link VirtualClientRMI} stub,
 * catching and handling any RMI-specific network exceptions internally. This ensures the core server model
 * remains decoupled from RMI boilerplate and network failure logic.
 * </p>
 */
public class RMIClientAdapter implements VirtualClient {

    /**
     * The actual RMI remote stub representing the connected client.
     */
    private final VirtualClientRMI rmiClient;

    /**
     * Constructs a new adapter for the given RMI client stub.
     *
     * @param rmiClient The remote RMI object reference to wrap.
     */
    public RMIClientAdapter(VirtualClientRMI rmiClient) {
        this.rmiClient = rmiClient;
    }

    /**
     * Delegates the game start notification to the remote RMI client.
     *
     * @param board   The initial state of the game board.
     * @param players The initial state of all players.
     */
    @Override
    public void onGameStarted(BoardDTO board, List<PlayerDTO> players) {
        try { rmiClient.onGameStarted(board, players); }
        catch (RemoteException e) { System.err.println("RMI Error: Impossibile inviare start."); }
    }

    /**
     * Delegates the board update notification to the remote RMI client.
     *
     * @param board   The updated game board state.
     * @param players The updated list of players.
     */
    @Override
    public void onBoardUpdated(BoardDTO board, List<PlayerDTO> players) {
        try { rmiClient.onBoardUpdated(board, players); }
        catch (RemoteException e) { System.err.println("RMI Error: Impossibile aggiornare plancia."); }
    }

    /**
     * Delegates the round change notification to the remote RMI client.
     *
     * @param round   The current round number.
     * @param board   The refreshed board state.
     * @param players The state of all players.
     */
    @Override
    public void onRoundChanged(int round, BoardDTO board, List<PlayerDTO> players) {
        try { rmiClient.onRoundChanged(round, board, players); }
        catch (RemoteException e) { System.err.println("RMI Error: Impossibile notificare cambio round."); }
    }

    /**
     * Delegates the totem placement turn notification to the remote RMI client.
     */
    @Override
    public void onTotemTurn() {
        try { rmiClient.onTotemTurn(); }
        catch (RemoteException e) { System.err.println("RMI Error: Impossibile sbloccare turno totem."); }
    }

    /**
     * Delegates the card draft turn notification to the remote RMI client.
     */
    @Override
    public void onDraftTurn() {
        try { rmiClient.onDraftTurn(); }
        catch (RemoteException e) { System.err.println("RMI Error: Impossibile sbloccare turno draft."); }
    }

    /**
     * Delegates the game over notification and final rankings to the remote RMI client.
     *
     * @param winners A list of players sorted by their final score.
     */
    @Override
    public void onGameOverDTO(List<PlayerDTO> winners) {
        try { rmiClient.onGameOver(winners); }
        catch (RemoteException e) { System.err.println("RMI Error: Impossibile inviare game over."); }
    }

    /**
     * Delegates an error message to be displayed on the remote client's UI.
     *
     * @param message The error message detailing the issue.
     */
    @Override
    public void showErrorMessage(String message) {
        try { rmiClient.showErrorMessage(message); }
        catch (RemoteException e) { System.err.println("RMI Error: Impossibile mostrare errore."); }
    }

    /**
     * Acts as a heartbeat ping to verify the RMI connection is still active.
     * <p>
     * If the underlying RMI call throws a {@link RemoteException}, the adapter catches it
     * and returns {@code false}, cleanly signaling to the server's connection manager
     * that the client has disconnected without crashing the server thread.
     * </p>
     *
     * @return {@code true} if the client successfully responds, {@code false} if the connection is lost.
     */
    @Override
    public boolean pingClient() {
        try {
            rmiClient.pingClient();
            return true; // The client responded, it is alive
        } catch (RemoteException e) {
            return false; // Network exception: the client is disconnected
        }
    }

    /**
     * Delegates the lobby player count update to the remote RMI client.
     *
     * @param newCount The updated number of players in the lobby.
     */
    @Override
    public void onPlayerCountChanged(int newCount){
        try{
            rmiClient.onPlayerCountChanged(newCount);
        }
        catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Delegates the active turn change notification to the remote RMI client.
     *
     * @param activePlayer The player who currently holds the turn.
     */
    @Override
    public void onTurnChanged(PlayerDTO activePlayer){
        try{
            rmiClient.onTurnChanged(activePlayer);
        }
        catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Delegates the server's response to a login or room creation request.
     *
     * @param loginResponse {@code true} if the request was accepted, {@code false} otherwise.
     */
    @Override
    public void onServerLoginResponse(boolean loginResponse){
        try {
            rmiClient.onServerLoginResponse(loginResponse);
        }
        catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Delegates the synchronization of chosen lobby colors to the remote RMI client.
     *
     * @param colors A map linking usernames to their currently selected totem color.
     */
    @Override
    public void onTotemColorsUpdated(java.util.Map<String, String> colors) {
        try {
            rmiClient.onTotemColorsUpdated(colors);
        } catch (Exception e) {
            System.err.println("Errore invio colori RMI: " + e.getMessage());
        }
    }
}
