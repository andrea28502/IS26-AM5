package it.polimi.ingsw.mesosam05.server.network;

import it.polimi.ingsw.mesosam05.common.network.VirtualClient;
import it.polimi.ingsw.mesosam05.server.controller.GameController;
import it.polimi.ingsw.mesosam05.server.model.GameModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The central management hub and router for the entire server.
 * <p>
 * This class acts as the "Lobby Manager." Since the server can host multiple independent game instances
 * simultaneously, the {@code ServerHub} acts as the primary switchboard. It maps incoming network requests
 * from specific usernames to their respective isolated {@link GameRoom} instances.
 * <br>
 * <b>Architectural Highlights:</b>
 * <ul>
 * <li><b>Thread Safety:</b> Uses {@link ConcurrentHashMap} to ensure safe scaling when multiple clients connect or disconnect at the same time.</li>
 * <li><b>Persistence Integration:</b> Automatically seamlessly restores crashed or paused games from disk backups into RAM.</li>
 * <li><b>Smart Routing:</b> Prevents players from joining multiple rooms at once and ensures network traffic only affects the relevant game instance.</li>
 * </ul>
 * </p>
 */
public class ServerHub {

    /**
     * Maps the unique name of a game lobby to its active, in-memory {@link GameRoom} instance.
     */
    private final Map<String, GameRoom> activeRooms = new ConcurrentHashMap<>();

    /**
     * Maps a connected player's username to the name of the game lobby they are currently participating in.
     */
    private final Map<String, String> playerLocations = new ConcurrentHashMap<>();

    /**
     * Initializes the central server hub.
     */
    public ServerHub() {
    }

    /**
     * Orchestrates the complex logic of a player attempting to join or create a game lobby.
     * <p>
     * This method acts as a smart gateway, handling several distinct scenarios:
     * <ol>
     * <li><b>Creation:</b> If the requested room does not exist in RAM or Disk, it creates a fresh GameModel, Controller, and Room.</li>
     * <li><b>Restoration:</b> If the room is not in RAM but a JSON backup exists, it seamlessly deserializes the file and spins the room back up.</li>
     * <li><b>Reconnection/Join:</b> If the room is already in RAM, it hooks the player into the active session.</li>
     * </ol>
     * It also features a <b>Smart Bypass</b>: if a player joins a game that has already started (e.g., reconnecting after a crash),
     * it forces the client to skip the Waiting Room GUI and jump directly into the game board.
     *
     * @param username  The player's username.
     * @param gameName  The requested lobby identifier.
     * @param isNewGame {@code true} if the user explicitly requested to create a new lobby.
     * @param client    The abstract network interface representing the connected client.
     * @throws Exception If the player is already in another room, or if trying to join a non-existent room without creating it.
     */
    public synchronized void joinOrCreateGame(String username, String gameName, boolean isNewGame, VirtualClient client) throws Exception {
        // Extra security: normalize game names to lowercase
        gameName = gameName.toLowerCase();

        if (playerLocations.containsKey(username)) {
            String currentRoom = playerLocations.get(username);
            // Block the user if they try to enter a different game while already registered to one
            if (!currentRoom.equals(gameName)) {
                throw new Exception("Sei già in un'altra partita (" + currentRoom + ")!");
            }
        }

        GameRoom room = activeRooms.get(gameName);

        // SCENARIO 1: Brand new game requested and no backup exists
        if (isNewGame && room == null) {
            System.out.println("🛠️ HUB: Creazione nuova stanza in RAM -> '" + gameName + "'");
            GameModel model = new GameModel();
            GameController controller = new GameController(model, gameName);
            room = new GameRoom(model, controller, gameName, this);
            activeRooms.put(gameName, room);
        }

        // SCENARIO 2: Game is already actively running in RAM
        else if (room != null) {
            System.out.println("🚪 HUB: La stanza '" + gameName + "' è già attiva in RAM. Unisco/Riconnetto il giocatore...");
        }
        else {
            throw new Exception("La partita '" + gameName + "' non esiste e non è stato trovato alcun salvataggio!");
        }

        // Trigger internal login logic and notify existing players
        room.getController().handleLogin(username);

        // Attach the new network client to the room's broadcaster
        room.addClient(username, client);

        client.onServerLoginResponse(true);

        GameModel model = room.getController().getGameModel();

        if (model.getBoard() != null) {
            it.polimi.ingsw.mesosam05.common.dto.BoardDTO boardDTO = DTOMapper.toBoardDTO(model.getBoard(), model.getCurrentEra());
            List<it.polimi.ingsw.mesosam05.common.dto.PlayerDTO> playersDTO = DTOMapper.toFullPlayerDTOs(model.getPlayers());

            client.onGameStarted(boardDTO, playersDTO);

            if (model.getCurrentPlayer() != null) {
                client.onTurnChanged(DTOMapper.toPlayerDTO(model.getCurrentPlayer()));
            }
        } else {
            // New game still in the lobby phase: update the waiting room player count normally
            room.notifyLobbyChange();
        }

        playerLocations.put(username, gameName);
    }

    /**
     * Helper method used by network handlers to dynamically route game actions to the correct controller.
     *
     * @param username The player making the request.
     * @return The specific {@link GameController} governing the room the player is in.
     * @throws Exception If the user is not currently assigned to any active game.
     */
    public GameController getControllerForPlayer(String username) throws Exception {
        String gameName = playerLocations.get(username);
        if (gameName == null) throw new Exception("Non sei in nessuna partita!");
        return activeRooms.get(gameName).getController();
    }

    /**
     * Helper method to retrieve the network room object associated with a specific player.
     *
     * @param username The player's username.
     * @return The {@link GameRoom} instance, or {@code null} if they are not in a room.
     */
    public GameRoom getRoomForPlayer(String username) {
        String gameName = playerLocations.get(username);
        if (gameName == null) return null;
        return activeRooms.get(gameName);
    }

    /**
     * Safely unloads a game room from server memory.
     * <p>
     * This is typically triggered by a {@link GameRoom} itself when its auto-destruct
     * timer expires due to all players disconnecting, freeing up server resources.
     * </p>
     *
     * @param gameName The unique identifier of the game to remove.
     */
    public synchronized void removeEmptyRoom(String gameName) {
        if (activeRooms.containsKey(gameName)) {
            activeRooms.get(gameName).destroy(); // Spegne i thread!
            activeRooms.remove(gameName);
        }
        System.out.println("🧹 HUB: Stanza '" + gameName + "' chiusa e rimossa dalla RAM per inattività.");
    }

    /**
     * Retrieves a list of raw names for all active games. Useful for the UDP Discovery protocol.
     *
     * @return A list of game names.
     */
    public List<String> getActiveGames() {
        return new ArrayList<>(activeRooms.keySet());
    }

    /**
     * Retrieves a formatted list of joinable rooms, displaying their current player capacities.
     * <p>
     * Used by the client GUI to populate the "Join Game" dropdown menu.
     * </p>
     *
     * @return A list of formatted strings (e.g., "Room1 (3/5)").
     */
    public synchronized List<String> getAvailableRooms() {
        List<String> roomList = new ArrayList<>();
        for (GameRoom room : activeRooms.values()) {
            roomList.add(room.getGameName() + " (" + room.getPlayerCount() + "/5)");
        }
        return roomList;
    }
}