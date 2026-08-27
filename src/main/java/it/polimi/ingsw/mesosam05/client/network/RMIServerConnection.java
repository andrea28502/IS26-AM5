package it.polimi.ingsw.mesosam05.client.network;

import it.polimi.ingsw.mesosam05.client.view.View;
import it.polimi.ingsw.mesosam05.common.network.VirtualServerRMI;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;

/**
 * Concrete implementation of the {@link ServerConnection} interface using Java RMI (Remote Method Invocation).
 * <p>
 * This class acts as a local proxy for the remote server. It handles the initial lookup in the RMI Registry
 * to obtain the server stub and forwards all client actions (e.g., joining a lobby, placing a totem, drafting cards)
 * directly to the remote server instance.
 * </p>
 */
public class RMIServerConnection implements ServerConnection {
    private final VirtualServerRMI serverStub;
    private final View view;

    /**
     * Constructs a new RMI connection to the server.
     * <p>
     * It locates the RMI Registry at the specified IP address and port, and performs a lookup for the
     * remote object bound to the name "MesosServer".
     * </p>
     *
     * @param ip   The IP address of the machine hosting the RMI Registry.
     * @param port The port number on which the RMI Registry is listening (typically 1099).
     * @param view The client's {@link View} (CLI or GUI) used to handle asynchronous callbacks.
     * @throws Exception If the registry cannot be located, or if the "MesosServer" object is not bound.
     */
    public RMIServerConnection(String ip, int port, View view) throws Exception {
        this.view = view;
        Registry registry = LocateRegistry.getRegistry(ip, port);
        this.serverStub = (VirtualServerRMI) registry.lookup("MesosServer");
    }

    /**
     * Requests the server to join an existing game lobby or create a new one.
     * <p>
     * This method also initializes the bidirectional communication channel by creating an
     * {@link RMIClientHandler} (the callback object), passing it to the server, and starting
     * the connection heartbeat monitor.
     * </p>
     *
     * @param username The chosen username for the player.
     * @param gameName The name of the lobby to join or create.
     * @param isNew    {@code true} if the player wants to create a new lobby, {@code false} to join an existing one.
     * @throws Exception If the server rejects the request (e.g., username taken, lobby full) or if a network error occurs.
     */
    @Override
    public void joinOrCreateGame(String username, String gameName, boolean isNew) throws Exception {
        // Create the RMI callback and pass it to the server
        RMIClientHandler clientCallback = new RMIClientHandler(view);

        // Call the new method of the RMI Hub
        serverStub.joinOrCreateGame(username, gameName, isNew, clientCallback);

        // Start the heartbeat to monitor connection health
        clientCallback.startHeartBeat(serverStub);
    }

    /**
     * Requests the server to formally start the game for the current lobby.
     *
     * @param username The username of the player issuing the start command.
     * @throws Exception If the game cannot be started (e.g., not enough players) or if a network error occurs.
     */
    @Override
    public void startGame(String username) throws Exception {
        serverStub.startGame(username);
    }

    /**
     * Submits a player's choice to place their totem on a specific offer tile during Phase 2.
     *
     * @param username  The username of the player making the move.
     * @param tileIndex The 1-based index of the chosen offer tile on the board.
     * @throws Exception If the move is invalid (e.g., tile already taken) or if a network error occurs.
     */
    @Override
    public void totemPlacement(String username, int tileIndex) throws Exception {
        serverStub.totemPlacement(username, tileIndex);
    }

    /**
     * Submits a player's drafted cards during the Card Draft phase.
     *
     * @param username The username of the player submitting the draft.
     * @param up       A list of indices representing the chosen upper-row cards.
     * @param low      A list of indices representing the chosen lower-row cards.
     * @param build    A list of indices representing the chosen building cards.
     * @throws Exception If the draft selection violates the game rules or if a network error occurs.
     */
    @Override
    public void resolveTileDraft(String username, List<Integer> up, List<Integer> low, List<Integer> build) throws Exception {
        serverStub.resolveTileDraft(username, up, low, build);
    }

    /**
     * Submits the player's choice for their totem color.
     *
     * @param username The username of the player making the choice.
     * @param color    A string representing the chosen color.
     * @throws Exception If the color is already taken or invalid, or if a network error occurs.
     */
    @Override
    public void chooseTotemColor(String username, String color) throws Exception {
        serverStub.chooseTotemColor(username, color);
    }

    /**
     * Retrieves a list of currently available lobbies/rooms from the server.
     *
     * @return A {@link List} of strings, where each string represents the name of an available game lobby.
     * @throws Exception If an RMI error occurs while fetching the rooms from the remote stub.
     */
    @Override
    public List<String> getAvailableRooms() throws Exception {
        try {
            // serverStub is the remote interface obtained from the RMI Registry
            return this.serverStub.getAvailableRooms();
        } catch (Exception e) {
            throw new Exception("Errore RMI durante il recupero delle stanze: " + e.getMessage());
        }
    }
}
