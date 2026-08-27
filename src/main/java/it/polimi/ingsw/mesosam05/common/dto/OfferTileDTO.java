package it.polimi.ingsw.mesosam05.common.dto;

import java.io.Serializable;

/**
 * Data Transfer Object (DTO) representing a single Offer Tile on the game board's totem track.
 * <p>
 * This class encapsulates the properties of an offer tile, including its resource rewards
 * (food and card draft capacities) and its current occupancy status. Like all DTOs in this architecture,
 * it is strictly immutable (all fields are {@code final}) and implements {@link Serializable}
 * to safely transmit the state of the board across the network without exposing the server's internal model.
 * </p>
 */
public class OfferTileDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int foodAmount;
    private final int cardsFromUpperRow;
    private final int cardsFromLowerRow;
    private final String totemOwnerName; // null if the tile is free
    private final char tileLetter;

    /**
     * Constructs a new immutable OfferTileDTO.
     *
     * @param foodAmount        The amount of food awarded to the player who claims this tile.
     * @param cardsFromUpperRow The number of cards the player is allowed to draft from the upper row.
     * @param cardsFromLowerRow The number of cards the player is allowed to draft from the lower row.
     * @param totemOwnerName    The username of the player who has placed their totem on this tile,
     * or {@code null} if the tile is currently unoccupied.
     * @param tileLetter        The unique character identifier for this tile (often used for visual mapping).
     */
    public OfferTileDTO(int foodAmount, int cardsFromUpperRow, int cardsFromLowerRow, String totemOwnerName, char tileLetter) {
        this.foodAmount = foodAmount;
        this.cardsFromUpperRow = cardsFromUpperRow;
        this.cardsFromLowerRow = cardsFromLowerRow;
        this.totemOwnerName = totemOwnerName;
        this.tileLetter = tileLetter;
    }

    /**
     * Retrieves the amount of food rewarded by this tile.
     *
     * @return The food amount.
     */
    public int getFoodAmount() { return foodAmount; }

    /**
     * Retrieves the number of cards a player can draft from the upper row.
     *
     * @return The number of upper row cards.
     */
    public int getCardsFromUpperRow() { return cardsFromUpperRow; }

    /**
     * Retrieves the number of cards a player can draft from the lower row.
     *
     * @return The number of lower row cards.
     */
    public int getCardsFromLowerRow() { return cardsFromLowerRow; }

    /**
     * Retrieves the username of the player who currently occupies this tile.
     *
     * @return The occupying player's username, or {@code null} if unoccupied.
     */
    public String getTotemOwnerName() { return totemOwnerName; }

    /**
     * Convenience method to check if the tile is currently occupied by a player's totem.
     * <p>
     * This encapsulates the null-check logic, making the client code cleaner and safer.
     * </p>
     *
     * @return {@code true} if a player has placed a totem here, {@code false} otherwise.
     */
    public boolean isOccupied() { return totemOwnerName != null; }

    /**
     * Retrieves the unique character identifier for this tile.
     *
     * @return The character representing this tile type (e.g., 'A', 'B').
     */
    public char getTileLetter() { return tileLetter; }
}