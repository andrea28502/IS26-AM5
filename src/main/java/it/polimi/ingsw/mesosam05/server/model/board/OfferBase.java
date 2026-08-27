package it.polimi.ingsw.mesosam05.server.model.board;

import java.io.Serializable;
import java.util.List;

/**
 * Represents the base food reward configuration for the game's Offer Track.
 * <p>
 * This class is a core component of the server's <b>Data-Driven Design</b>. Instead of hardcoding
 * how much bonus food players receive based on their turn resolution order, this object maps directly
 * to the configurations defined in the external {@code offer_card_base.json} file.
 * <br>
 * By implementing {@link Serializable}, instances of this class can be easily saved to disk
 * during game backups or transmitted across the network if needed.
 * </p>
 */
public class OfferBase implements Serializable {

    /**
     * The specific number of players required in the game for this reward configuration to apply.
     */
    private int minPlayersRequired;

    /**
     * A list representing the food rewards. The index corresponds to the player's resolution order
     * (e.g., index 0 is the first player to resolve, index 1 is the second).
     */
    private List<Integer> foodList;

    /**
     * Default empty constructor.
     * <p>
     * <b>Important:</b> This is required by the Jackson JSON parsing library. Jackson needs a
     * no-argument constructor to instantiate the object via reflection before populating its
     * fields using the setter methods.
     * </p>
     */
    public OfferBase() {
    }

    /**
     * Constructs a new OfferBase configuration.
     *
     * @param minPlayersRequired The exact lobby size this configuration targets.
     * @param foodList           The ordered list of food rewards.
     */
    public OfferBase(int minPlayersRequired, List<Integer> foodList) {
        this.minPlayersRequired = minPlayersRequired;
        this.foodList = foodList;
    }

    /**
     * Retrieves the player count requirement for this configuration.
     *
     * @return The required number of players.
     */
    public int getMinPlayersRequired() {
        return minPlayersRequired;
    }

    /**
     * Sets the player count requirement. Used primarily by the JSON deserializer.
     *
     * @param minPlayersRequired The number of players.
     */
    public void setMinPlayersRequired(int minPlayersRequired) {
        this.minPlayersRequired = minPlayersRequired;
    }

    /**
     * Retrieves the list of base food rewards.
     * <p>
     * The position in the list dictates the reward for the corresponding turn resolution order.
     * </p>
     *
     * @return A list of integers representing the food amounts.
     */
    public List<Integer> getFoodList() {
        return foodList;
    }

    /**
     * Sets the list of base food rewards. Used primarily by the JSON deserializer.
     *
     * @param foodList The ordered list of food amounts.
     */
    public void setFoodList(List<Integer> foodList) {
        this.foodList = foodList;
    }
}