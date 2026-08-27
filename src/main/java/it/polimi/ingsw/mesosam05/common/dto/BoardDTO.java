package it.polimi.ingsw.mesosam05.common.dto;

import it.polimi.ingsw.mesosam05.common.enumfile.Era;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Transfer Object (DTO) representing a snapshot of the game board's current state.
 * <p>
 * This class encapsulates all the visible information on the board (the current Era, available cards,
 * and the offer track) so it can be serialized and transmitted securely over the network (via RMI)
 * from the Server to the Clients. By using DTOs, the client receives a lightweight, read-only representation
 * of the board without exposing the complex internal logic or direct object references of the Server's Model.
 * </p>
 */
public class BoardDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Era currentEra;
    private final List<CardDTO> upperRowCards;
    private final List<CardDTO> lowerRowCards;
    private final List<OfferTileDTO> offerTrack;

    private final List<CardDTO> listBuildingsUpper;
    private final List<CardDTO> listBuildingsLower;

    /**
     * Constructs a new BoardDTO with the given board elements.
     * <p>
     * Note: This constructor performs defensive copying (using {@code new ArrayList<>}) for all lists.
     * This ensures that modifications to the original lists on the server side do not accidentally
     * mutate the state of this snapshot while it is being serialized or transmitted.
     * </p>
     *
     * @param currentEra         The current chronological era of the game.
     * @param upperRow           The list of character/event cards currently available in the upper row.
     * @param lowerRow           The list of character/event cards currently available in the lower row.
     * @param offerTrack         The list of offer tiles (Totem track) currently active on the board.
     * @param listBuildingsUpper The list of building cards currently available in the upper row (can be null).
     * @param listBuildingsLower The list of building cards currently available in the lower row (can be null).
     */
    public BoardDTO(Era currentEra, List<CardDTO> upperRow, List<CardDTO> lowerRow,
                    List<OfferTileDTO> offerTrack, List<CardDTO> listBuildingsUpper,
                    List<CardDTO> listBuildingsLower) {
        this.currentEra = currentEra;
        this.upperRowCards = new ArrayList<>(upperRow);
        this.lowerRowCards = new ArrayList<>(lowerRow);
        this.offerTrack = new ArrayList<>(offerTrack);

        // Safe initialization handling potential null values for buildings
        this.listBuildingsUpper = listBuildingsUpper != null ? new ArrayList<>(listBuildingsUpper) : new ArrayList<>();
        this.listBuildingsLower = listBuildingsLower != null ? new ArrayList<>(listBuildingsLower) : new ArrayList<>();
    }

    /**
     * Retrieves the current era of the game board snapshot.
     *
     * @return The {@link Era} enum representing the current stage of the game.
     */
    public Era getCurrentEra() {
        return currentEra;
    }

    /**
     * Retrieves the character and event cards available in the upper draft row.
     *
     * @return A {@link List} of {@link CardDTO} representing the upper row cards.
     */
    public List<CardDTO> getUpperRowCards() {
        return upperRowCards;
    }

    /**
     * Retrieves the character and event cards available in the lower draft row.
     *
     * @return A {@link List} of {@link CardDTO} representing the lower row cards.
     */
    public List<CardDTO> getLowerRowCards() {
        return lowerRowCards;
    }

    /**
     * Retrieves the current state of the Offer Track, including which tiles have totems placed on them.
     *
     * @return A {@link List} of {@link OfferTileDTO} representing the available offer tiles.
     */
    public List<OfferTileDTO> getOfferTrack() {
        return offerTrack;
    }

    /**
     * Retrieves the building cards available to be drafted from the upper row.
     *
     * @return A {@link List} of {@link CardDTO} representing the upper row building cards.
     */
    public List<CardDTO> getListBuildingsUpper() {
        return listBuildingsUpper;
    }

    /**
     * Retrieves the building cards available to be drafted from the lower row.
     *
     * @return A {@link List} of {@link CardDTO} representing the lower row building cards.
     */
    public List<CardDTO> getListBuildingsLower() {
        return listBuildingsLower;
    }
}