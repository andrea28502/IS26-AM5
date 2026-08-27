package it.polimi.ingsw.mesosam05.client.view.cli;

import it.polimi.ingsw.mesosam05.client.view.View;
import it.polimi.ingsw.mesosam05.common.dto.BoardDTO;
import it.polimi.ingsw.mesosam05.common.dto.PlayerDTO;

import java.util.ArrayList;
import java.util.List;

/**
 * Concrete implementation of the {@link View} interface for the Command Line Interface (CLI).
 * <p>
 * This class is responsible for receiving state updates from the network handlers and translating
 * them into text-based outputs on the standard console. To maintain clean architecture,
 * the actual string formatting and ASCII art generation are delegated to the {@link CLIViewSupp} helper class.
 * It also maintains a local cache of the players' state to allow the user to inspect statistics
 * at any time without needing to query the server.
 * </p>
 */
public class CLIView extends View {

    /**
     * Local cache of the players' states, used to quickly display stats upon user request.
     */
    private List<PlayerDTO> cachedPlayers = new ArrayList<>();

    /**
     * The username of the client running this view, used to filter and highlight personal data.
     */
    private String myUsername;

    /**
     * Helper class that handles the detailed formatting and printing of the CLI components.
     */
    private final CLIViewSupp supp = new CLIViewSupp();

    /**
     * Sets the username of the player using this client.
     *
     * @param username The client's registered username.
     */
    public void setMyUsername(String username) {
        this.myUsername = username;
    }

    /**
     * Triggered when the lobby is full and the game officially begins.
     * Updates the local player cache and prints the initial board layout and leaderboard.
     *
     * @param initialBoard The starting state of the game board.
     * @param players      The initial list of players and their starting resources.
     */
    @Override
    public synchronized void onGameStarted(BoardDTO initialBoard, List<PlayerDTO> players) {
        this.cachedPlayers = players;
        supp.printSeparator();
        System.out.println("🎮 LA PARTITA È INIZIATA!");
        supp.printLeaderboard(players);
        supp.printBoard(initialBoard);
    }

    /**
     * Triggered during the lobby phase whenever a new player connects.
     *
     * @param count The updated total number of players currently in the lobby.
     */
    @Override
    public synchronized void onPlayerCountChanged(int count) {
        supp.printSeparator();
        System.out.println("📢 LOBBY: Un giocatore si è unito! Ora siamo in " + count);
        System.out.println("In attesa degli altri giocatori...");
        supp.printSeparator();
    }

    /**
     * Triggered when a change occurs on the board or in the players' states during a round.
     * Refreshes the local cache and prints the updated global statistics and board state.
     *
     * @param board   The updated state of the game board.
     * @param players The updated list of players.
     */
    @Override
    public synchronized void onBoardUpdated(BoardDTO board, List<PlayerDTO> players) {
        this.cachedPlayers = players;
        supp.printSeparator();
        System.out.println("🔄 Aggiornamento Plancia:");
        supp.printGlobalStats(players);
        supp.printBoard(board);
    }

    /**
     * Triggered at the beginning of a new game round (or Era).
     * Prints the round announcement, global statistics, the personal tribe of the player,
     * and the newly populated board.
     *
     * @param roundNumber The number of the new round.
     * @param newBoard    The refreshed game board with newly drawn cards.
     * @param players     The current state of all players.
     */
    @Override
    public synchronized void onRoundChanged(int roundNumber, BoardDTO newBoard, List<PlayerDTO> players) {
        this.cachedPlayers = players;
        supp.printSeparator();
        System.out.println("⏳ INIZIA L'ERA: " + roundNumber);
        supp.printGlobalStats(players);
        supp.printMyTribe(players, myUsername);
        supp.printBoard(newBoard);
    }

    /**
     * Alerts the player that it is their turn to place a totem (Phase 1).
     * Prints instructions on how to formulate the command.
     */
    @Override
    public synchronized void onTotemTurn() {
        supp.printSeparator();
        System.out.println("▶️ È IL TUO TURNO! [Fase Totem]");
        System.out.println("Se vuoi un refresh delle regole scrivi 'help', invece se vuoi guardare le carte avversarie scrivi 'stats <nickname>'");
        System.out.print("Per piazzare il Totem scrivi 'totem <pos>': ");
    }

    /**
     * Alerts the player that it is their turn to draft cards (Phase 2).
     * Prints instructions on how to format the multiple selections required for the draft.
     */
    @Override
    public synchronized void onDraftTurn() {
        supp.printSeparator();
        System.out.println("▶️ È IL TUO TURNO! [Fase Draft]");
        System.out.println("se vuoi un refresh delle regole scrivi 'help'");
        System.out.println("Per pescare scrivi 'draft <sup> <inf> <build>'. (se hai più carte da una posizione dividi gli indici con la virgola)");
    }

    /**
     * Displays an error message received from the server (e.g., invalid move, wrong format).
     *
     * @param message The detailed error message to display to the user.
     */
    @Override
    public synchronized void showErrorMessage(String message) {
        System.out.println("\n❌ ERRORE IMPOSSIBILE PROCEDERE: " + message);
    }

    /**
     * Triggered at the end of the final round. Prints the definitive leaderboard
     * and announces the winner of the game.
     *
     * @param finalRankings A list of players sorted by their final score.
     */
    @Override
    public synchronized void onGameOver(List<PlayerDTO> finalRankings) {
        supp.printSeparator();
        System.out.println("🏆 PARTITA TERMINATA! CLASSIFICA FINALE 🏆");
        supp.printLeaderboard(finalRankings);
        supp.printSeparator();
    }

    /**
     * Displays the help box containing the game rules and valid commands.
     * Called when the user inputs the 'help' command.
     */
    public synchronized void printHelpBox() {
        supp.printHelpBox();
    }

    /**
     * Displays detailed statistics and cards for a specific opponent.
     * Called when the user inputs the 'stats &lt;nickname&gt;' command.
     *
     * @param targetName The username of the player to inspect.
     */
    public synchronized void printPlayerStats(String targetName) {
        supp.printPlayerStats(targetName, this.cachedPlayers);
    }

    /**
     * Handles a critical network failure by notifying the user that the server has disconnected.
     * <p>
     * It explains the server's persistence mechanism (allowing the user to reconnect later)
     * before safely terminating the client application.
     * </p>
     */
    @Override
    public void printDisconesionError(){
        while(true){
            System.out.println("\n==================================");
            System.out.println("      ❌ CONNESSIONE PERSA ❌     ");
            System.out.println("==================================");
            System.out.println("Siamo spiacenti ma il server è momentaneamente fuori uso...");
            System.out.println("Quando verrà ripristinato potrai riaprire il gioco, riconnetterti");
            System.out.println("con lo stesso username e riprendere la partita da dove eri rimasto.\n");
            System.exit(0);
        }
    }
}