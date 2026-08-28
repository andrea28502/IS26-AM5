package it.polimi.ingsw.mesosam05.server.network;

import it.polimi.ingsw.mesosam05.common.dto.*;
import it.polimi.ingsw.mesosam05.common.network.VirtualClient;
import it.polimi.ingsw.mesosam05.server.model.*;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.interfaces.ModelListener;
import it.polimi.ingsw.mesosam05.server.controller.GameController;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.util.*;
import java.util.concurrent.*;

/**
 * Manages the network state and client connections for a single, isolated game instance.
 * <p>
 * The {@code GameRoom} acts as the primary orchestrator between the Server's logic layer
 * ({@link GameModel} and {@link GameController}) and the attached network clients ({@link VirtualClient}).
 * <br>
 * <b>Architectural Highlights:</b>
 * <ul>
 * <li><b>Observer Implementation:</b> Implements {@link ModelListener} to receive synchronous game updates,
 * which it then broadcasts asynchronously to all connected clients using a cached thread pool.</li>
 * <li><b>Strict Disconnection Policy:</b> If a player drops out at any time, the game immediately ends
 * and the remaining player is notified, closing the room.</li>
 * <li><b>Concurrency:</b> Utilizes {@link ConcurrentHashMap} to ensure thread-safe tracking of connected clients.</li>
 * </ul>
 * </p>
 */
public class GameRoom implements ModelListener {
    private final Map<String, VirtualClient> clients = new ConcurrentHashMap<>();

    // Thread pool used to broadcast DTOs asynchronously, preventing slow clients from blocking the server.
    private final ExecutorService threadPool = Executors.newCachedThreadPool();

    private final GameModel model;
    private final GameController controller;
    private final String gameName;
    private final ServerHub hub;

    // Maps a player's username to their chosen totem color during the lobby phase.
    private final Map<String, String> playerTotemColors = new ConcurrentHashMap<>();

    /**
     * Constructs a new isolated game room and initiates the connection monitoring protocol.
     *
     * @param model      The game logic model.
     * @param controller The game controller handling rules and mutations.
     * @param gameName   The unique identifier for this lobby.
     * @param hub        The central server hub managing all rooms.
     */
    public GameRoom(GameModel model, GameController controller, String gameName, ServerHub hub) {
        this.model = model;
        this.controller = controller;
        this.gameName = gameName;
        this.hub = hub;

        // Register this room to listen to core model changes.
        this.model.addModelListener(this);

        startHeartbeat();
    }

    /**
     * Broadcasts the current number of connected players to all clients in the pre-game lobby.
     */
    public void notifyLobbyChange() {
        int size = model.getPlayers().size();
        for (Player player : model.getPlayers()) {
            clients.get(player.getName()).onPlayerCountChanged(size);
        }
    }

    /**
     * Registers a new client to this game room.
     *
     * @param username The identifier of the joining player.
     * @param client   The abstracted network interface representing the client connection.
     */
    public void addClient(String username, VirtualClient client) {
        clients.put(username, client);

        // Send the currently locked totem colors to the newcomer
        threadPool.submit(() -> {
            try {
                client.onTotemColorsUpdated(playerTotemColors);
            } catch (Exception ignored) {
            }
        });

        // Ensure the client instance itself also listens directly to the model
        //this.model.addModelListener(client);
    }

    /**
     * Sends a direct, localized error message to a specific player.
     *
     * @param username The target player.
     * @param message  The error description.
     */
    public void sendError(String username, String message) {
        VirtualClient c = clients.get(username);
        if (c != null) threadPool.submit(() -> c.showErrorMessage(message));
    }

    /**
     * Broadcasts a standard game board update to all connected clients asynchronously.
     */
    @Override
    public void onBoardUpdated(Board board, List<Player> players) {
        BoardDTO bDto = DTOMapper.toBoardDTO(board, model.getCurrentEra());
        List<PlayerDTO> pDTOs = DTOMapper.toFullPlayerDTOs(players);

        clients.values().forEach(c -> threadPool.submit(() -> {
            synchronized (c) {
                c.onBoardUpdated(bDto, pDTOs);
            }
        }));
    }

    /**
     * Manages turn progression notifications.
     */
    @Override
    public void onTurnChanged(Player activePlayer) {
        if (activePlayer == null) return;

        // Prompt the online active player to make their move
        VirtualClient c = clients.get(activePlayer.getName());
        if (c != null) {
            threadPool.submit(() -> {
                try {
                    Thread.sleep(50);
                } catch (InterruptedException ignored) {
                }
                synchronized (c) {
                    if (model.getPhase() == 1) c.onTotemTurn();
                    else c.onDraftTurn();
                }
            });
        }

        PlayerDTO pDTO = DTOMapper.toPlayerDTO(activePlayer);
        clients.values().forEach(cl -> threadPool.submit(() -> {
            synchronized (cl) {
                cl.onTurnChanged(pDTO);
            }
        }));
    }

    /**
     * Broadcasts the start of a new round (Era) to all connected clients.
     */
    @Override
    public void onRoundChanged(Board b, GameModel m) {
        BoardDTO bDto = DTOMapper.toBoardDTO(b, m.getCurrentEra());
        List<PlayerDTO> pDTOf = DTOMapper.toFullPlayerDTOs(m.getPlayers());

        clients.values().forEach(c -> threadPool.submit(() -> {
            synchronized (c) {
                c.onRoundChanged(m.getRound(), bDto, pDTOf);
            }
        }));
    }

    /**
     * Broadcasts the initial game start sequence.
     */
    @Override
    public void onGameStarted(Board b, List<Player> p) {
        // Resolve and apply chosen colors before creating DTOs
        controller.applyChosenColors(playerTotemColors);

        BoardDTO bDto = DTOMapper.toBoardDTO(b, model.getCurrentEra());
        List<PlayerDTO> pDTOf = DTOMapper.toFullPlayerDTOs(p);

        clients.values().forEach(c -> threadPool.submit(() -> c.onGameStarted(bDto, pDTOf)));
    }

    /**
     * Broadcasts the final game results and leaderboard.
     */
    @Override
    public void onGameOver(List<Player> winners) {
        List<PlayerDTO> pDTOf = DTOMapper.toFullPlayerDTOs(winners);
        clients.values().forEach(c -> threadPool.submit(() -> c.onGameOverDTO(pDTOf)));
    }

    public GameController getController() {
        return this.controller;
    }

    public String getGameName() {
        return this.gameName;
    }

    public int getPlayerCount() {
        return this.clients.size();
    }

    /**
     * Starts a background daemon thread that periodically pings all connected clients.
     * <p>
     * If a ping fails, the game immediately terminates according to the requirements,
     * notifying the remaining players and closing the room.
     * </p>
     */
    private void startHeartbeat() {
        new Thread(() -> {
            while (true) {
                for (String user : new java.util.ArrayList<>(clients.keySet())) {
                    if (!clients.get(user).pingClient()) {
                        System.out.println("🔌 Client " + user + " disconnesso. Terminazione partita.");
                        handleDisconnection();
                        return; // Ferma il thread di heartbeat
                    }
                }
                try { Thread.sleep(3000); } catch (InterruptedException ignored) {}
            }
        }).start();
    }

    /**
     * Handles the immediate termination of the game due to a player disconnecting.
     */
    private void handleDisconnection() {
        clients.values().forEach(c -> threadPool.submit(() ->
                c.showErrorMessage("🛑 Un giocatore si è disconnesso. La partita è terminata.")
        ));
        hub.removeEmptyRoom(this.gameName);
    }

    /**
     * Safely registers a player's totem color choice during the pre-game lobby.
     *
     * @param username The player making the choice.
     * @param color    The string identifier of the requested color.
     */
    public synchronized void handleTotemColorChoice(String username, String color) {
        // Prevent claiming a color already locked by someone else
        if (playerTotemColors.containsValue(color) && !color.equals(playerTotemColors.get(username))) {
            return;
        }

        playerTotemColors.put(username, color);
        System.out.println("🎨 [" + gameName + "] L'utente '" + username + "' ha bloccato il totem " + color);

        broadcastTotemColors();
    }

    /**
     * Broadcasts the current map of chosen totem colors to all clients in the lobby.
     */
    private void broadcastTotemColors() {
        clients.values().forEach(client -> threadPool.submit(() -> {
            try {
                client.onTotemColorsUpdated(playerTotemColors);
            } catch (Exception e) {
                System.err.println("Errore invio colori totem: " + e.getMessage());
            }
        }));
    }

    public void destroy() {
        threadPool.shutdownNow();
    }
}