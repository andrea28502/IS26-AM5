package it.polimi.ingsw.mesosam05.server.model.board;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.mesosam05.server.model.services.DeckLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility factory class responsible for loading and configuring the game board's initial state.
 * <p>
 * This class implements a <b>Data-Driven Design</b> approach. Instead of hardcoding the available
 * offer tiles and food bonuses based on the player count, it reads these configurations dynamically
 * from external JSON resources (using the Jackson library). This scales the board correctly
 * whether there are 2, 3, 4, or 5 players in the lobby.
 * </p>
 */
public class BoardLoader implements Serializable {

    /**
     * Dynamically loads and filters the Totem Offer Track based on the current player count.
     * <p>
     * It reads the {@code /json/offer_tile.json} resource file, which contains all possible tiles.
     * It then filters this list, only returning the tiles where the {@code minPlayersRequired}
     * property is less than or equal to the actual number of players in the game. This ensures
     * that smaller games have fewer tiles, keeping the drafting phase competitive.
     * </p>
     *
     * @param numPlayers The total number of players currently in the game lobby.
     * @return A dynamically scaled {@link List} of {@link OfferTile} objects ready to be placed on the board.
     */
    public static List<OfferTile> loadOfferTrack(int numPlayers) {
        ObjectMapper mapper = new ObjectMapper();
        List<OfferTile> track = new ArrayList<>();
        InputStream is = DeckLoader.class.getResourceAsStream("/json/offer_tile.json");
        try {
            List<OfferTile> allTiles = mapper.readValue(
                    is,
                    new TypeReference<List<OfferTile>>(){}
            );
            for (OfferTile t : allTiles) {
                if (numPlayers >= t.getMinPlayersRequired()) {
                    track.add(t);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return track;
    }

    /**
     * Loads the base food rewards associated with the Offer Track for the specific player count.
     * <p>
     * It reads the {@code /json/offer_card_base.json} resource file. Unlike the offer track which
     * accumulates tiles, this method searches for the single, specific {@link OfferBase} configuration
     * that exactly matches the current player count.
     * </p>
     *
     * @param numPlayers The total number of players currently in the game lobby.
     * @return The specific {@link OfferBase} containing the food reward logic for this game size,
     * or an empty fallback {@link OfferBase} if the JSON file cannot be read.
     */
    public static OfferBase loadOfferBase(int numPlayers) {
        InputStream is = DeckLoader.class.getResourceAsStream("/json/offer_card_base.json");
        ObjectMapper mapper = new ObjectMapper();
        try {
            List<OfferBase> bases = mapper.readValue(
                    is,
                    new TypeReference<List<OfferBase>>(){}
            );
            for (OfferBase base : bases) {
                if (base.getMinPlayersRequired() == numPlayers) {
                    return base;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        // Defensive return to prevent NullPointerExceptions if the file is missing or corrupted
        return new OfferBase();
    }
}