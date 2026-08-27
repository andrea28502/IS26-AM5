package it.polimi.ingsw.mesosam05.client.view.cli;

import it.polimi.ingsw.mesosam05.common.dto.BoardDTO;
import it.polimi.ingsw.mesosam05.common.dto.CardDTO;
import it.polimi.ingsw.mesosam05.common.dto.OfferTileDTO;
import it.polimi.ingsw.mesosam05.common.dto.PlayerDTO;

import java.util.ArrayList;
import java.util.List;

/**
 * Support class for {@link CLIView}.
 * <p>
 * This class isolates the logic required to format and print the game state
 * into the Command Line Interface (CLI). It handles the creation of ASCII art,
 * mapping card types to visual emojis, and formatting leaderboards and statistics.
 * By keeping this logic separate from the main View class, it adheres to the
 * Single Responsibility Principle.
 * </p>
 */
public class CLIViewSupp {

    /**
     * Prints a standard visual separator line to the console.
     * Used to divide different sections of the UI for better readability.
     */
    public void printSeparator() {
        System.out.println("\n==================================================");
    }

    /**
     * Prints the entire game board to the console, including the current Era,
     * the Offer Track (Totems), and the two rows of available cards (Upper and Lower).
     *
     * @param board The {@link BoardDTO} containing the current state of the game board.
     */
    public void printBoard(BoardDTO board) {
        System.out.println("\n--- PLANCIA DI GIOCO ---");
        System.out.println("Era Corrente: " + board.getCurrentEra());

        printOfferTrack(board.getOfferTrack());

        System.out.println("\n=== FILA SUPERIORE ===");
        System.out.println("Personaggi ed Eventi:");
        printCardRow(board.getUpperRowCards(), 0);
        System.out.println("Edifici:");
        printCardRow(board.getListBuildingsUpper(), 0);

        System.out.println("\n=== FILA INFERIORE ===");
        System.out.println("Personaggi ed Eventi:");
        printCardRow(board.getLowerRowCards(), 0);
        System.out.println("Edifici:");
        int upperBuildingsCount = (board.getListBuildingsUpper() != null) ? board.getListBuildingsUpper().size() : 0;
        printCardRow(board.getListBuildingsLower(), upperBuildingsCount);

        System.out.println("------------------------\n");
    }

    /**
     * Prints the Offer Track, displaying each tile's food reward, draft capacities,
     * and its current occupancy status (whether a player has placed a totem on it).
     *
     * @param track A list of {@link OfferTileDTO} representing the available offer tiles.
     */
    public void printOfferTrack(List<OfferTileDTO> track) {
        System.out.println("\n--- TRACCIATO OFFERTE (TOTEM) ---");
        for (int i = 0; i < track.size(); i++) {
            OfferTileDTO tile = track.get(i);

            String status = tile.isOccupied()
                    ? "[OCCUPATA da " + tile.getTotemOwnerName() + " ❌]"
                    : "[LIBERA ✅]";

            System.out.printf(" %d. %s -> +%d Cibo | Pesca: %d Sopra, %d Sotto\n",
                    (i + 1),
                    status,
                    tile.getFoodAmount(),
                    tile.getCardsFromUpperRow(),
                    tile.getCardsFromLowerRow()
            );
        }
    }

    /**
     * Prints a row of cards to the console using ASCII art borders.
     * <p>
     * Iterates through the list of cards, extracting their specific properties (points, emojis, costs)
     * and constructs a visual box around each card's description.
     * </p>
     *
     * @param row              A list of {@link CardDTO} representing the row to be printed.
     * @param startIndexOffset An integer offset to properly number the cards (useful for consecutive building rows).
     */
    public void printCardRow(List<CardDTO> row, int startIndexOffset) {
        if (row == null || row.isEmpty()) {
            System.out.println("  [Nessuna carta presente]");
            return;
        }

        StringBuilder topEdge = new StringBuilder();
        StringBuilder middle = new StringBuilder();
        StringBuilder bottomEdge = new StringBuilder();

        for (int i = 0; i < row.size(); i++) {
            CardDTO card = row.get(i);
            String typeName = card.getType();
            String emoji = getCharEmoji(typeName);
            int points = card.getPrestigePoints();
            String icons = getIconEmoji(card.getIcon());
            String costString = card.getShowType().equals("Building") ? " [" + card.getCost() + " Cibo] " : "";
            String evTag = card.getShowType().equals("Event") ? "EV " : "";

            String contentString = String.format(" %d. %s%s %s%s(%d PV)%s ",
                    (startIndexOffset + i + 1), evTag, emoji, typeName, costString, points, icons);

            int width = contentString.length();

            // Construct ASCII box dynamically based on content length
            topEdge.append("┌").append("-".repeat(width)).append("┐  ");
            middle.append("|").append(contentString).append("|  ");
            bottomEdge.append("└").append("-".repeat(width)).append("┘  ");
        }

        System.out.println(topEdge);
        System.out.println(middle);
        System.out.println(bottomEdge);
    }

    /**
     * Maps a character or event card type to a specific Unicode symbol (emoji) for visual representation.
     *
     * @param type The raw string type of the character or event (e.g., "SHAMAN", "HUNTER").
     * @return A {@link String} containing the assigned Unicode symbol. Returns "[B]" as a default fallback.
     */
    public String getCharEmoji(String type) {
        if (type == null) return "[B]";
        String upper = type.toUpperCase();

        if (upper.contains("SHAMAN")) return "Ψ";
        if (upper.contains("GATHERER")) return "♣";
        if (upper.contains("HUNTER")) return "»";
        if (upper.contains("BUILDER")) return "■";
        if (upper.contains("INVENTOR")) return "☼";
        if (upper.contains("ARTIST")) return "§";

        if (upper.contains("HUNTING")) return "X";
        if (upper.contains("RITUAL")) return "Δ";
        if (upper.contains("PAINTING")) return "~";
        if (upper.contains("SUSTENANCE")) return "o";

        return "[B]";
    }

    /**
     * Translates a list of game icons into a string of corresponding symbols.
     *
     * @param icons A list of {@link it.polimi.ingsw.mesosam05.common.enumfile.IconType} representing the icons on a card.
     * @return A formatted {@link String} representing the icons, or an empty string if the list is null or empty.
     */
    public String getIconEmoji(List<it.polimi.ingsw.mesosam05.common.enumfile.IconType> icons) {
        if (icons == null || icons.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (it.polimi.ingsw.mesosam05.common.enumfile.IconType icon : icons) {
            if (icon.name().equals("SHAMANICON")) sb.append("*");
            else if (icon.name().equals("HUNTERICON")) sb.append("+");
            else if (icon.name().startsWith("INVENTOR")) {
                String num = icon.name().replace("INVENTOR", "");
                sb.append("[#").append(num).append("]");
            }
        }
        return sb.length() > 0 ? " " + sb.toString() : "";
    }

    /**
     * Prints a brief summary of all players' current scores and food resources.
     *
     * @param players A list of {@link PlayerDTO} representing the current state of all players.
     */
    public void printGlobalStats(List<PlayerDTO> players) {
        System.out.println("\n--- STATISTICHE ---");
        for (PlayerDTO p : players) {
            System.out.println("👤 " + p.getNickname() + " | 🏆 Punti: " + p.getScore() + " | 🍖 Cibo: " + p.getFood());
        }
    }

    /**
     * Prints the primary rules of the game to the console.
     * This acts as a quick reference guide for the player during the match.
     */
    public void printHelpBox() {
        printSeparator();
        System.out.println("             📜 REGOLE PRINCIPALI DI MESOS             ");

        System.out.println("\n➤ RISOLUZIONE DEGLI EVENTI (A fine round)");
        System.out.println("  • Sostentamento: Paga 1 Cibo per ogni Personaggio (non Edifici). Se non puoi pagare perdi PP. (I Raccoglitori scontano 3 Cibo).");
        System.out.println("  • Caccia: Ottieni 1 Cibo e i PP indicati per ogni Cacciatore.");
        System.out.println("  • Rituale: Chi ha più icone Sciamano ottiene PP, chi ne ha meno li perde.");
        System.out.println("  • Pitture: Pochi Artisti = perdita di PP. Abbastanza Artisti = +PP moltiplicato per il numero di Artisti.");

        System.out.println("  ➤ EDIFICI");
        System.out.println("  Si pagano in Cibo (i Costruttori ne riducono il costo).");
        System.out.println("  Forniscono PP a fine partita e si attivano con effetti speciali (es. sconti o risorse).");

        System.out.println("  ➤ CALCOLO PUNTI PRESTIGIO (PP) FINALI");
        System.out.println("  • Costruttori: Forniscono i PP stampati sulla carta.");
        System.out.println("  • Inventori: (Numero totale di Inventori) moltiplicato per (Numero di icone Invenzione diverse).");
        System.out.println("  • Artisti: 10 PP per ogni COPPIA di Artisti.");
        System.out.println("  • Edifici: PP fissi stampati sulle carte + bonus di fine partita.");
        printSeparator();
    }

    /**
     * Filters the player list to find the current user, then prints a detailed view of their personal board (Tribe).
     * Displays current building discounts, gathered characters, and constructed buildings.
     *
     * @param players    A list of {@link PlayerDTO} representing all players.
     * @param myUsername The username of the client requesting to see their tribe.
     */
    public void printMyTribe(List<PlayerDTO> players, String myUsername) {
        for (PlayerDTO p : players) {
            if (p.getNickname().equals(myUsername)) {
                System.out.println("\n==================================");
                System.out.println("          LA TUA TRIBU'           ");
                System.out.println("==================================");

                System.out.println("  🔨 Sconto Totale Edifici: " + p.getDiscount() + " Cibo");

                List<CardDTO> buildings = new ArrayList<>();
                List<CardDTO> others = new ArrayList<>();

                // Separate buildings from other characters/events
                for (CardDTO c : p.getCards()) {
                    if (c.getType().startsWith("EDIFICIO")) {
                        buildings.add(c);
                    } else {
                        others.add(c);
                    }
                }

                others.sort((c1, c2) -> c1.getType().compareTo(c2.getType()));

                System.out.println("\n--- TRIBÙ E RISORSE ---");
                if (others.isEmpty()) System.out.println("  (Nessun personaggio o evento)");
                for (CardDTO c : others) {
                    System.out.println("  • " + c.getType() + " | Punti: " + c.getPrestigePoints() + getIconEmoji(c.getIcon()));
                }

                System.out.println("\n--- EDIFICI COSTRUITI ---");
                if (buildings.isEmpty()) System.out.println("  (Nessun edificio)");
                for (CardDTO b : buildings) {
                    System.out.println("  • " + b.getType() + " | Punti: " + b.getPrestigePoints());
                }

                System.out.println("-----------------------\n");
            }
        }
    }

    /**
     * Searches for a specific opponent by username in the local cache and prints an aggregate summary of their statistics.
     * Displays their current resources and a count of each specific character type they have collected.
     *
     * @param targetName    The username of the player to inspect.
     * @param cachedPlayers The locally cached list of {@link PlayerDTO} objects.
     */
    public void printPlayerStats(String targetName, List<PlayerDTO> cachedPlayers) {
        if (cachedPlayers == null || cachedPlayers.isEmpty()) {
            System.out.println("⚠️ Dati non ancora disponibili. Aspetta l'inizio della partita.");
            return;
        }

        PlayerDTO target = null;
        for (PlayerDTO p : cachedPlayers) {
            if (p.getNickname().equalsIgnoreCase(targetName)) {
                target = p;
                break;
            }
        }

        if (target == null) {
            System.out.println("❌ Giocatore '" + targetName + "' non trovato. Controlla l'ortografia.");
            return;
        }

        int builders = 0, shamans = 0, hunters = 0, gatherers = 0, inventors = 0, artists = 0, buildings = 0;

        // Categorize and count the opponent's cards
        for (CardDTO c : target.getCards()) {
            String t = c.getType().toUpperCase();
            if (t.startsWith("EDIFICIO")) buildings++;
            else if (t.contains("COSTRUTTORE")) builders++;
            else if (t.contains("SCIAMANO")) shamans++;
            else if (t.contains("CACCIATORE")) hunters++;
            else if (t.contains("RACCOGLITORE")) gatherers++;
            else if (t.contains("INVENTORE")) inventors++;
            else if (t.contains("ARTISTA")) artists++;
        }

        System.out.println("\n📊 --- STATISTICHE: " + target.getNickname().toUpperCase() + " --- 📊");
        System.out.println("  Risorse : " + target.getScore() + " Punti Prestigio | " + target.getFood() + " Cibo");
        System.out.println("  Tribù   : " + shamans + " Sciamani (Ψ) | " + hunters + " Cacciatori (») | " + gatherers + " Raccoglitori (♣)");
        System.out.println("            " + builders + " Costruttori (■) | " + inventors + " Inventori (☼) | " + artists + " Artisti (§)");
        System.out.println("  Edifici : " + buildings + " costruiti");
        printSeparator();
    }

    /**
     * Prints the player leaderboard, displaying each player's username, chosen color, score, and food.
     *
     * @param players A list of {@link PlayerDTO} representing the current state of all players.
     */
    public void printLeaderboard(List<PlayerDTO> players) {
        printSeparator();
        System.out.println("\n--- CLASSIFICA ---");
        for (PlayerDTO p : players) {
            System.out.printf("Giocatore: %s | Colore: %s | Punti Prestigio: %d | Cibo : %d\n",
                    p.getNickname(), p.getColor(), p.getScore(), p.getFood());
        }
        printSeparator();
    }
}