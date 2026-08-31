package it.polimi.ingsw.mesosam05.server.network;

import it.polimi.ingsw.mesosam05.common.network.VirtualClient;
import it.polimi.ingsw.mesosam05.server.controller.GameController;
import it.polimi.ingsw.mesosam05.server.model.GameModel;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The central management hub and router for the server.
 * <p>
 * According to the simplified rules requirements, this server hosts a single game instance
 * for strictly 2 players. It handles the initial connection, creates the room, and blocks
 * any further connections once the capacity is reached.
 * </p>
 */
public class ServerHub {
    private GameRoom singleRoom;
    public ServerHub() {}

    /**
     * Orchestrates a player attempting to join the single game lobby.
     * <p>
     * If the room does not exist, it creates a fresh GameModel, Controller, and Room.
     * If the room exists and has space, it hooks the player into the active session.
     * If the room is full, it rejects the connection.
     * </p>
     *
     * @param username  The player's username.
     * @param client    The abstract network interface representing the connected client.
     * @throws Exception If the server is already full.
     */
    public synchronized void joinOrCreateGame(String username, VirtualClient client) throws Exception {
        if (singleRoom == null) {
            System.out.println("HUB: Creazione dell'unica stanza in RAM...");
            GameModel model = new GameModel();
            GameController controller = new GameController(model);
            singleRoom = new GameRoom (model, controller, this);
        }

        if (singleRoom.getPlayerCount() >= 2) {
            throw new Exception("Il server è pieno! Partita in corso.");
        }

        // Trigger internal login logic and notify existing players
        singleRoom.getController().handleLogin(username);

        // Attach the new network client to the room's broadcaster
        singleRoom.addClient(username, client);

        client.onServerLoginResponse(true);

        GameModel model = singleRoom.getController().getGameModel();

        if (model.getBoard() != null) {
            it.polimi.ingsw.mesosam05.common.dto.BoardDTO boardDTO = DTOMapper.toBoardDTO(model.getBoard(), model.getCurrentEra());
            List<it.polimi.ingsw.mesosam05.common.dto.PlayerDTO> playersDTO = DTOMapper.toFullPlayerDTOs(model.getPlayers());

            client.onGameStarted(boardDTO, playersDTO);

            if (model.getCurrentPlayer() != null) {
                client.onTurnChanged(DTOMapper.toPlayerDTO(model.getCurrentPlayer()));
            }
        } else {
            // New game still in the lobby phase: update the waiting room player count normally
            singleRoom.notifyLobbyChange();
        }
    }

    /**
     * Retrieves the controller for the single active room.
     *
     * @param username The player making the request.
     * @return The specific {@link GameController}.
     * @throws Exception If there is no active game.
     */
    public GameController getControllerForPlayer(String username) throws Exception {
        if (singleRoom == null) throw new Exception("Nessuna partita attiva");
        return singleRoom.getController();
    }

    /**
     * Retrieves the single active game room.
     *
     * @param username The player's username.
     * @return The {@link GameRoom} instance, or {@code null} if it doesn't exist.
     */
    public GameRoom getRoomForPlayer(String username) {
        return singleRoom;
    }

    /**
     * Safely unloads the game room from server memory.
     */
    public synchronized void removeEmptyRoom() {
        if (singleRoom != null) {
            singleRoom.destroy();
            singleRoom = null;
        }
        System.out.println("HUB: Partita chiusa e rimossa dalla RAM");
    }
}