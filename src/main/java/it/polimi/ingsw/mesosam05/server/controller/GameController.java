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
 * <li><b>Fault Tolerance:</b> It actively manages player disconnections via {@link #setPlayerOffline(String)}
 * and {@link #forceAutoPlay(String)}, ensuring the game loop does not deadlock if a client drops out.</li>
 * </ul>
 * </p>
 */
public class GameController {
    private final GameModel gameModel;
    private boolean isGameStarted = false;
    private String gameName;
    private RoundType gamePhase;

    /**
     * Constructs a new GameController bound to a specific GameModel.
     *
     * @param gameModel The core logic and state of the game.
     * @param gameName  The unique identifier/name for this game lobby.
     */
    public GameController(GameModel gameModel, String gameName) {
        this.gameModel = gameModel;
        this.gameName = gameName;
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
        if (gameModel.getPlayers().size() < 2) {
            throw new GameRuleException(GameErrorCode.INVALID_PLAYER_COUNT);
        }

        this.isGameStarted = true;
        gameModel.setUpGame(gameModel.getPlayers());
    }

    /**
     * Processes a player's attempt to join the server lobby or reconnect to an active game.
     * <p>
     * This method handles three distinct scenarios:
     * 1. <b>Reconnection:</b> The player exists and is offline -> Sets them back online.
     * 2. <b>Rejection:</b> The game has already started and the player is unknown -> Throws an exception.
     * 3. <b>New Lobby Join:</b> The game hasn't started -> Creates the player and assigns a default color.
     * </p>
     *
     * @param username The requested username.
     * @throws GameRuleException If the username is already taken by an active player, or if the game is closed to new joins.
     */
    public synchronized void handleLogin(String username) throws GameRuleException {
        Player existingPlayer = gameModel.getPlayerByNameOrNull(username);
        if (existingPlayer != null && existingPlayer.isOnline()) {
            gameModel.notifyServerLoginResponse(false);
            throw new GameRuleException(GameErrorCode.NAME_ALREADY_LOGGED);
        }

        // CASE 1: Reconnection
        if (existingPlayer != null) {
            existingPlayer.setOnline(true);
            return;
        }

        // CASE 2: The game is already running and the player does not exist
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
        checkPauseState(username);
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
        checkPauseState(username);
        Player player = getPlayerByUsername(username);
        gameModel.placeTotem(player, tileIndex);
    }

    /**
     * Security check to ensure the game has enough active players to proceed.
     * <p>
     * If too many players disconnect (falling below the minimum threshold of 2 online players),
     * this throws a runtime exception to block actions and effectively pause the game.
     * </p>
     *
     * @param requestUsername The user attempting to make a move.
     */
    private void checkPauseState(String requestUsername) {
        Player p = getPlayerByUsername(requestUsername);
        if (p != null && !p.isOnline()) return; // The internal Bot bypasses the pause check

        long onlineCount = gameModel.getPlayers().stream().filter(Player::isOnline).count();
        if (onlineCount < 2) {
            throw new RuntimeException("⏸️ Partita in pausa: in attesa di giocatori (max 5 min).");
        }
    }

    /**
     * Executes an automated "bot" move on behalf of a disconnected player.
     * <p>
     * This prevents the game loop from deadlocking when the active player loses their connection.
     * The bot employs basic fallback logic: it places the totem on the first available tile,
     * and drafts the first legally allowed cards from the rows, completely ignoring strategy
     * (and buildings) to quickly pass the turn.
     * </p>
     *
     * @param username The name of the offline player.
     */
    public synchronized void forceAutoPlay(String username) {
        if (gameModel.getCurrentPlayer() == null || !gameModel.getCurrentPlayer().getName().equals(username)) return;
        System.out.println("🤖 Mossa automatica eseguita per il giocatore offline: " + username);
        try {
            if (gameModel.getPhase() == 1) {
                int emptyIndex = -1;
                for (int i = 0; i < gameModel.getBoard().getOfferTrack().size(); i++) {
                    if (gameModel.getBoard().getOfferTrack().get(i).getTotemOwner() == null) {
                        emptyIndex = i + 1; // FIX Base 1
                        break;
                    }
                }
                if (emptyIndex != -1) resolveTotemPlacement(username, emptyIndex);
            } else if (gameModel.getPhase() == 2) {
                Player player = gameModel.getPlayerByNameOrNull(username);
                OfferTile activeTile = null;

                // Find the tile where the bot's totem is located
                for (OfferTile tile : gameModel.getBoard().getOfferTrack()) {
                    if (tile.getTotemOwner() != null && tile.getTotemOwner().equals(player)) {
                        activeTile = tile;
                        break;
                    }
                }

                List<Integer> upPicks = new java.util.ArrayList<>();
                List<Integer> lowPicks = new java.util.ArrayList<>();

                if (activeTile != null) {
                    int reqUpper = activeTile.getCardsFromUpperRow();

                    // Factor in potential building effects (e.g., Effect ID 14 gives an extra upper pick)
                    if (player.getTribe().getBuildings() != null) {
                        for (Building b : player.getTribe().getBuildings()) {
                            if (b.getEffect() != null && "14".equals(b.getEffect().getEffectId())) {
                                reqUpper++;
                                break;
                            }
                        }
                    }

                    int reqLower = activeTile.getCardsFromLowerRow();

                    // Draft Upper Row (valid cards only)
                    List<TribeCard> upCards = gameModel.getBoard().getListUp();
                    for (int i = 0; i < upCards.size() && upPicks.size() < reqUpper; i++) {
                        if (upCards.get(i).isPickable()) {
                            upPicks.add(i + 1);
                        }
                    }

                    // Draft Lower Row (valid cards only)
                    List<TribeCard> lowCards = gameModel.getBoard().getListLow();
                    for (int i = 0; i < lowCards.size() && lowPicks.size() < reqLower; i++) {
                        if (lowCards.get(i).isPickable()) {
                            lowPicks.add(i + 1);
                        }
                    }
                }

                // Resolve the turn sending the valid lists (no buildings drafted by the bot)
                resolveTileDraft(username, upPicks, lowPicks, new java.util.ArrayList<>());
            }
        } catch (Exception e) {
            System.err.println("Errore nell'auto-play: " + e.getMessage());
            gameModel.nextPlayer(RoundType.OFFLINE_MOVE);
        }
    }

    /**
     * Marks a player as offline when their network connection drops.
     * <p>
     * If it is currently that player's turn, this method spins up a background thread
     * to trigger the {@link #forceAutoPlay(String)} mechanism after a brief delay.
     * </p>
     *
     * @param username The name of the player who disconnected.
     */
    public void setPlayerOffline(String username) {
        Player p = gameModel.getPlayerByNameOrNull(username);
        if (p != null && p.isOnline()) {
            p.setOnline(false);
            System.out.println("⚠️ " + username + " impostato OFFLINE nel Model.");

            long onlineCount = gameModel.getPlayers().stream().filter(Player::isOnline).count();
            if (onlineCount < 2) return; // Wait for reconnection, do not auto-play!

            if (gameModel.getCurrentPlayer() != null && gameModel.getCurrentPlayer().getName().equals(username)) {
                new Thread(() -> {
                    try { Thread.sleep(1500); } catch (Exception ignored) {}
                    forceAutoPlay(username);
                }).start();
            }
        }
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