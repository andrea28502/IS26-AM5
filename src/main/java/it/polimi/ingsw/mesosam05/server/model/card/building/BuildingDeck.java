package it.polimi.ingsw.mesosam05.server.model.card.building;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.GameErrorCode;
import it.polimi.ingsw.mesosam05.common.exceptions.GameRuleException;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.card.CardFactory;
import it.polimi.ingsw.mesosam05.server.model.services.DeckLoader;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages the lifecycle, generation, and distribution of Building Cards throughout a game session.
 * <p>
 * The {@code BuildingDeck} acts as the specialized dealer for Buildings. Because Buildings are
 * introduced progressively across three distinct Eras and scale dynamically based on the number
 * of players, this class encapsulates all the initialization and deployment logic.
 * <br>
 * <b>Architectural Highlights:</b>
 * <ul>
 * <li><b>Factory & DTO Pattern:</b> It reads flat, static data from a JSON file into temporary
 * {@link BuildingSupporter} objects. It then passes this data to the {@link CardFactory}, which
 * dynamically binds the correct executable Java logic (the specific {@link BuildingEffect})
 * based on the card's ID.</li>
 * <li><b>Rule Encapsulation:</b> The rigid rules regarding deck sizes and the complex shifting
 * mechanics of the building market during Era transitions are strictly contained within this class.</li>
 * </ul>
 * </p>
 */
public class BuildingDeck {
    private List<Building> bEra1;
    private List<Building> bEra2;
    private List<Building> bEra3;
    private int currentEra = 1;

    /**
     * Initializes the Building Deck manager.
     * <p>
     * Immediately triggers the JSON parsing routine to populate the three internal Era-specific
     * stacks with the complete, unfiltered set of available buildings.
     * </p>
     */
    public BuildingDeck() {
        this.bEra1 = new ArrayList<>();
        this.bEra2 = new ArrayList<>();
        this.bEra3 = new ArrayList<>();
        loadDeckFromJson("/json/building_deck.json");
    }

    /**
     * Reads the building configurations from the JSON resource and instantiates the domain objects.
     *
     * @param filePath The classpath-relative path to the JSON resource file.
     */
    private void loadDeckFromJson(String filePath) {
        InputStream is = DeckLoader.class.getResourceAsStream(filePath);
        ObjectMapper mapper = new ObjectMapper();
        try {
            List<BuildingSupporter> supporters = mapper.readValue(
                    is,
                    new TypeReference<List<BuildingSupporter>>(){}
            );

            for (BuildingSupporter b : supporters) {
                Building building = CardFactory.createBuilding(
                        b.getEra(), b.getPrestigePoint(), b.getCost(),
                        b.getId(), String.valueOf(b.getEffectId())
                );

                if (b.getEra() == Era.ERA1) bEra1.add(building);
                else if (b.getEra() == Era.ERA2) bEra2.add(building);
                else if (b.getEra() == Era.ERA3) bEra3.add(building);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Retrieves the numerical value of the current Era.
     *
     * @return The current Era (1, 2, or 3).
     */
    public int getEra() {
        return this.currentEra;
    }

    /**
     * Shuffles and scales the building decks to match the 2-player game requirement.
     * <p>
     * <b>Scaling Rules (Simplified Version):</b>
     * The game is strictly limited to 2 players.
     * Era 1 retains 1 building, Era 2 retains 2 buildings, and Era 3 retains 3 buildings.
     * The rest are permanently discarded from the game.
     * </p>
     *
     * @param numPlayer The total number of players in the game (must be strictly 2).
     * @return A consolidated list containing the final, scaled selection of all buildings for the match.
     * @throws GameRuleException If the provided player count is not exactly 2.
     */

    public List<Building> buildDeck(int numPlayer) throws IllegalArgumentException {
        //partite per 2 giocatori
        if (numPlayer != 2) {
            throw new GameRuleException(GameErrorCode.INVALID_PLAYER_COUNT);
        }

        Collections.shuffle(bEra1);
        Collections.shuffle(bEra2);
        Collections.shuffle(bEra3);

        int q1 = 1;
        int q2 = 2;
        int q3 = 3;

        keepRequiredBuildings(bEra1, q1);
        keepRequiredBuildings(bEra2, q2);
        keepRequiredBuildings(bEra3, q3);

        List<Building> finalSelectedCards = new ArrayList<>();
        finalSelectedCards.addAll(bEra1);
        finalSelectedCards.addAll(bEra2);
        finalSelectedCards.addAll(bEra3);

        return finalSelectedCards;
    }

    /**
     * Helper method that truncates a shuffled deck to the exact size required for the game.
     *
     * @param deck  The list of buildings to truncate.
     * @param count The required maximum size of the deck.
     */
    private void keepRequiredBuildings(List<Building> deck, int count) {
        while (deck.size() > count) {
            deck.remove(deck.size() - 1);
        }
    }

    /**
     * Executes the mechanical transition of the building market when entering a new Era.
     * <p>
     * <b>Market Shift Rules:</b>
     * <ol>
     * <li>If entering Era 3, the entire lower row is permanently discarded.</li>
     * <li>Any unpurchased buildings currently in the Upper Row slide down to form the new Lower Row.</li>
     * <li>The now-empty Upper Row is completely refilled using the deck from the newly started Era.</li>
     * </ol>
     * </p>
     *
     * @param era   The new {@link Era} the game is transitioning into.
     * @param board The central game {@link Board} to be updated.
     */
    public void drawFromEra(Era era, Board board) {
        if (era == Era.ERA2){
            this.currentEra = 2;
        } else if (era == Era.ERA3){
            this.currentEra = 3;
        }

        if (era == Era.ERA3){
            board.getListBuildingsLower().clear();
        }
        List<Building> remainingTop = board.getListBuildingsUpper();
        board.getListBuildingsLower().addAll(remainingTop);
        remainingTop.clear();

        List<Building> nextEraStack = (era == Era.ERA2) ? bEra2 : bEra3;
        board.getListBuildingsUpper().addAll(nextEraStack);
        nextEraStack.clear();
    }

    public List<Building> getBEra1() { return bEra1; }
    public List<Building> getBEra2() { return bEra2; }
    public List<Building> getBEra3() { return bEra3; }
}