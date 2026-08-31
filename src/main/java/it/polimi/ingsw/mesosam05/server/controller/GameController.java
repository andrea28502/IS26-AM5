package it.polimi.ingsw.mesosam05.server.controller;

import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.GameErrorCode;
import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.common.enumfile.RoundType;
import it.polimi.ingsw.mesosam05.common.exceptions.GameRuleException;
import it.polimi.ingsw.mesosam05.server.model.GameModel;
import it.polimi.ingsw.mesosam05.server.model.board.OfferTile;
import it.polimi.ingsw.mesosam05.server.model.card.TribeCard;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.util.List;

/**
 * The central Controller in the Model-View-Controller (MVC) architecture on the server side.
 * <p>
 * This class acts as the strict gatekeeper between the network layer and the {@link GameModel}.
 * It receives action requests from clients, validates them against the current game state and rules,
 * and safely mutates the model.
 * <br>
 * <b>Architectural Highlights:</b>
 * <ul>
 * <li><b>Concurrency Control:</b> Most mutator methods are marked as {@code synchronized} to prevent
 * race conditions when multiple network threads attempt to alter the game state simultaneously.</li>
 * </ul>
 * </p>
 */
public class GameController {
    private final GameModel gameModel;
    private boolean isGameStarted = false;
    private RoundType gamePhase;

    /**
     * Constructs a new GameController bound to a specific GameModel.
     *
     * @param gameModel The core logic and state of the game.
     */
    public GameController(GameModel gameModel) {
        this.gameModel = gameModel;
        // If the model already has an initialized board, it means we are attaching to an active game
        if (this.gameModel.getBoard() != null) {
            this.isGameStarted = true;
        }
    }

    /**
     * Retrieves the underlying game model.
     *
     * @return The bound {@link GameModel}.
     */
    public GameModel getGameModel() {
        return gameModel;
    }

    /**
     * Adds a newly connected player directly to the model's player list.
     *
     * @param p The {@link Player} entity to be added.
     */
    public void addPlayerToGame(Player p) {
        this.gameModel.getPlayers().add(p);
    }

    /**
     * Validates and processes a request to start the game from the lobby.
     * <p>
     * Ensures that the game has not already started and that the minimum player count
     * requirement (at least 2 players) is met before delegating the setup to the model.
     * </p>
     *
     * @throws GameRuleException If the game is already running or if there are not enough players.
     */
    public synchronized void handleStartRequest() throws GameRuleException {
        if (this.isGameStarted) {
            throw new GameRuleException(GameErrorCode.PHASE_NOT_VALID);
        }

        // Reads the lobby size directly from the Model
        if (gameModel.getPlayers().size() != 2) {
            throw new GameRuleException(GameErrorCode.INVALID_PLAYER_COUNT);
        }

        this.isGameStarted = true;
        gameModel.setUpGame(gameModel.getPlayers());
    }

    /**
     * Processes a player's attempt to join the server lobby.
     * <p>
     * This method handles validation for new players joining:
     * 1. <b>Duplicate Name Check:</b> If a player with the same username already exists, an exception is thrown.
     * 2. <b>Game Active Check:</b> If the game has already started, new joins are rejected.
     * 3. <b>Successful Join:</b> Creates the player and assigns a default color based on the queue order.
     * </p>
     *
     * @param username The requested username.
     * @throws GameRuleException If the username is already taken or if the game is already closed to new joins.
     */

    public synchronized void handleLogin(String username) throws GameRuleException {
        Player existingPlayer = gameModel.getPlayerByNameOrNull(username);
        if (existingPlayer != null) {
            throw new GameRuleException(GameErrorCode.NAME_ALREADY_LOGGED);
        }

        if (gameModel.getBoard() != null) {
            throw new GameRuleException(GameErrorCode.LOGIN_REJECTED);
        }

        // CASE 3: New game in lobby phase
        PlayerColor[] colors = PlayerColor.values();
        PlayerColor assignedColor = colors[gameModel.getPlayers().size() % colors.length];

        Player newPlayer = new Player(username, assignedColor);
        addPlayerToGame(newPlayer);
    }

    /**
     * Instructs the model to progress to the next logical phase of the game loop.
     */
    public synchronized void nextPhase() {
        gameModel.nextPhase();
    }

    /**
     * Validates and executes a player's card draft request.
     *
     * @param username      The name of the player making the move.
     * @param upperPicks    Indices of the cards requested from the upper row.
     * @param lowerPicks    Indices of the cards requested from the lower row.
     * @param buildingPicks Indices of the building cards requested.
     * @throws GameRuleException If the move is invalid or out of turn.
     */
    public synchronized void resolveTileDraft(String username, List<Integer> upperPicks, List<Integer> lowerPicks, List<Integer> buildingPicks) throws GameRuleException {
        Player player = getPlayerByUsername(username);
        gameModel.executeDraft(player, upperPicks, lowerPicks, buildingPicks);
    }

    /**
     * Validates and executes a player's totem placement request.
     *
     * @param username  The name of the player making the move.
     * @param tileIndex The 1-based index of the requested offer tile.
     * @throws GameRuleException If the move is invalid or out of turn.
     */
    public synchronized void resolveTotemPlacement(String username, int tileIndex) throws GameRuleException {
        Player player = getPlayerByUsername(username);
        gameModel.placeTotem(player, tileIndex);
    }



    /**
     * Security helper method to retrieve a player instance by name.
     *
     * @param username The target username.
     * @return The corresponding {@link Player} object.
     * @throws GameRuleException If the user does not exist in the current game, preventing unauthorized access.
     */
    private Player getPlayerByUsername(String username) {
        for (Player p : gameModel.getPlayers()) {
            if (p.getName().equals(username)) {
                return p;
            }
        }
        throw new GameRuleException(GameErrorCode.PLAYER_NOT_FOUND);
    }

    /**
     * Triggers the final scoring logic in the model at the end of the game.
     */
    public void calculateFinalScore() {
        gameModel.calculateFinalScore();
    }

    /**
     * Formally terminates the game instance.
     */
    public void endGame() {
        gameModel.terminateGame();
    }

    /**
     * Handles the reporting of an illegal move generated by network or parsing errors.
     *
     * @param username            The player who caused the error.
     * @param networkErrorMessage The raw error description.
     */
    public void onIllegalMove(String username, String networkErrorMessage) {
        System.err.println("[ERRORE] " + username);
    }

    /**
     * Retrieves the current logical phase of the round (e.g., 1 for Totem, 2 for Draft).
     *
     * @return The phase identifier as an integer.
     */
    public int getPhase() {
        return gameModel.getPhase();
    }

    /**
     * Retrieves the current chronological Era of the game.
     *
     * @return The {@link Era} enum.
     */
    public Era getCurrentEra() {
        return gameModel.getCurrentEra();
    }

    // =========================================================================
    // --- APPLY CHOSEN COLORS (PHASE 3) ---
    // =========================================================================

    /**
     * Synchronizes and applies the totem colors chosen by players during the lobby phase.
     * <p>
     * This method acts as a safe resolver: it first assigns the explicitly chosen colors
     * to the respective players. Then, as a fallback mechanism, it iterates through any players
     * who did not make a choice and safely assigns them one of the remaining free colors.
     * </p>
     *
     * @param chosenColors A map linking usernames to their requested color strings.
     */
    public synchronized void applyChosenColors(java.util.Map<String, String> chosenColors) {
        List<PlayerColor> availableColors = new java.util.ArrayList<>(java.util.Arrays.asList(PlayerColor.values()));

        // Assign colors to those who explicitly chose them in the Waiting Room
        for (Player p : gameModel.getPlayers()) {
            String colorName = chosenColors.get(p.getName());
            if (colorName != null) {
                try {
                    PlayerColor chosen = PlayerColor.valueOf(colorName.toUpperCase());
                    p.setColor(chosen);
                    availableColors.remove(chosen); // Remove from the pool of available colors
                } catch (Exception ignored) {}
            }
        }

        // Safely assign the remaining colors to players who did NOT make a choice
        for (Player p : gameModel.getPlayers()) {
            if (!chosenColors.containsKey(p.getName())) {
                if (!availableColors.isEmpty()) {
                    PlayerColor freeColor = availableColors.remove(0); // Takes the first free color
                    p.setColor(freeColor);
                }
            }
        }
    }
}