package it.polimi.ingsw.mesosam05.server.model.board;

import com.fasterxml.jackson.annotation.JsonIgnore;
import it.polimi.ingsw.mesosam05.server.model.card.Card;
import it.polimi.ingsw.mesosam05.server.model.interfaces.ModelInterface;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a single drafting slot (Offer Tile) on the game board's Offer Track.
 * <p>
 * During the Totem Placement phase, players claim an {@code OfferTile} by placing their totem on it.
 * This tile dictates how many cards the player can draft from the upper and lower rows,
 * as well as any immediate food bonuses they receive.
 * <br>
 * <b>Architectural Highlights (Serialization Strategy):</b>
 * <br>
 * To prevent catastrophic infinite recursion during JSON serialization (Board contains OfferTile,
 * OfferTile contains Player, Player contains Tribe, Tribe contains etc.), this class employs a
 * <b>Foreign Key Pattern</b>. The actual {@link Player} reference is masked from Jackson using
 * {@code @JsonIgnore}. Instead, the network serializer only sends the {@code totemOwnerName} (a lightweight String).
 * </p>
 */
public class OfferTile implements ModelInterface, Serializable {

    /**
     * The physical reference to the player currently occupying this tile.
     * Ignored by the JSON mapper to prevent circular dependency loops.
     */
    @JsonIgnore
    private Player totemOwner = null;

    /**
     * The unique identifier (foreign key) of the occupying player.
     * This is the field actually serialized and sent over the network.
     */
    private String totemOwnerName = null;

    private char tileLetter;
    private int cardsFromUpperRow;
    private int cardsFromLowerRow;
    private int foodAmount;
    private int minPlayersRequired;

    /**
     * Retrieves the physical reference to the occupying player.
     *
     * @return The {@link Player} who placed their totem here, or {@code null} if empty.
     */
    @JsonIgnore
    public Player getTotemOwner() {
        return this.totemOwner;
    }

    /**
     * Assigns a player to this tile, dynamically updating the foreign key name reference.
     *
     * @param p The {@link Player} claiming the tile, or {@code null} to clear it.
     */
    @JsonIgnore
    public void setTotemOwner(Player p) {
        this.totemOwner = p;
        if (p != null) {
            this.totemOwnerName = p.getName();
        } else {
            this.totemOwnerName = null;
        }
    }

    /**
     * Checks if this offer tile is currently unoccupied.
     *
     * @return {@code true} if no player has placed a totem here, {@code false} otherwise.
     */
    @JsonIgnore
    public boolean isAvailable() {
        return this.totemOwner == null;
    }

    /**
     * Retrieves the immediate food bonus granted by this tile upon resolution.
     *
     * @return The amount of food.
     */
    public int getFoodAmount() {
        return foodAmount;
    }

    public void setFoodAmount(int food) {
        this.foodAmount = food;
    }

    /**
     * Retrieves the number of cards the occupying player is allowed to draft from the upper row.
     *
     * @return The upper row draft limit.
     */
    public int getCardsFromUpperRow() {
        return cardsFromUpperRow;
    }

    public void setCardsFromUpperRow(int card) {
        this.cardsFromUpperRow = card;
    }

    /**
     * Retrieves the number of cards the occupying player is allowed to draft from the lower row.
     *
     * @return The lower row draft limit.
     */
    public int getCardsFromLowerRow() {
        return cardsFromLowerRow;
    }

    public void setCardsFromLowerRow(int card) {
        this.cardsFromLowerRow = card;
    }

    /**
     * Retrieves the minimum lobby size required for this tile to be included in the game.
     *
     * @return The minimum number of players.
     */
    public int getMinPlayersRequired() {
        return minPlayersRequired;
    }

    public void setMinPlayersRequired(int minPlayersRequired) {
        this.minPlayersRequired = minPlayersRequired;
    }

    /**
     * Retrieves the alphabetic identifier of this tile used for visual sorting/rendering.
     *
     * @return The tile's letter identifier.
     */
    public char getTileLetter() {
        return tileLetter;
    }

    public void setTileLetter(char tileLetter) {
        this.tileLetter = tileLetter;
    }

    /**
     * Default empty constructor.
     * <p>
     * <b>Important:</b> Required by the Jackson library to deserialize the object from a JSON file.
     * </p>
     */
    public OfferTile() {
    }

    /**
     * Retrieves the serialized name of the occupying player.
     *
     * @return The username as a {@link String}, or {@code null} if unoccupied.
     */
    public String getTotemOwnerName() {
        return this.totemOwnerName;
    }

    /**
     * Constructs a new OfferTile with the specified configuration.
     *
     * @param letter     The alphabetical identifier (e.g., 'A', 'B').
     * @param food       The immediate food bonus granted upon resolution.
     * @param upper      The number of cards allowed from the upper row.
     * @param lower      The number of cards allowed from the lower row.
     * @param minPlayers The minimum number of players required for this tile to be used.
     */
    public OfferTile(char letter, int food, int upper, int lower, int minPlayers) {
        this.tileLetter = letter;
        this.foodAmount = food;
        this.cardsFromUpperRow = upper;
        this.cardsFromLowerRow = lower;
        this.minPlayersRequired = minPlayers;
    }

    /**
     * Resolves the immediate effects of this offer tile for the occupying player.
     * <p>
     * Specifically, it grants the tile's native food bonus to the player's supply.
     * The actual drafting of cards is managed by the central {@link Board} class to ensure
     * row states remain synchronized.
     * </p>
     *
     * @param p The player executing the action.
     * @param b The central game board.
     * @return An empty list (card acquisition is delegated to the board).
     */
    @Override
    public List<Card> resolveAction(Player p, Board b) {
        if (p == null || p != this.totemOwner) {
            return new ArrayList<>();
        }
        if (this.foodAmount != 0) {
            p.modifyFood(this.foodAmount, 2);
        }
        List<Card> cardsAcquired = new ArrayList<>();
        return cardsAcquired;
    }
}

