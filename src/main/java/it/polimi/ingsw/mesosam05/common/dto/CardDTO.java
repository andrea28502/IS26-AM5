package it.polimi.ingsw.mesosam05.common.dto;

import it.polimi.ingsw.mesosam05.common.enumfile.IconType;

import java.io.Serializable;
import java.util.List;

/**
 * Data Transfer Object (DTO) representing a single card in the game.
 * <p>
 * This class encapsulates all the public attributes of a game card (such as cost, prestige points,
 * type, and icons) so it can be safely serialized and transmitted over the network.
 * Because all fields are marked as {@code final}, instances of this class are strictly immutable.
 * This ensures thread safety and prevents the client from altering the game state locally.
 * </p>
 */
public class CardDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final int prestigePoints;
    private final String type;
    private final List<IconType> icon;
    private final int cost;
    private final String showType;
    private final int discount;

    /**
     * Constructs a new immutable CardDTO with the specified attributes.
     *
     * @param id             The unique identifier of the card, often used by the GUI to fetch the corresponding image asset.
     * @param prestigePoints The base victory points granted by this card.
     * @param type           The specific classification of the card (e.g., "SHAMAN", "HUNTER").
     * @param icon           A list of {@link IconType} representing the special symbols printed on the card.
     * @param cost           The amount of food required to draft or construct this card.
     * @param showType       The general category of the card used for display and sorting purposes (e.g., "Event", "Building").
     * @param discount       The resource discount this card provides to the player (if applicable).
     */
    public CardDTO(String id, int prestigePoints, String type, List<IconType> icon, int cost, String showType, int discount) {
        this.id = id;
        this.prestigePoints = prestigePoints;
        this.type = type;
        this.icon = icon;
        this.cost = cost;
        this.showType = showType;
        this.discount = discount;
    }

    /**
     * Retrieves the unique identifier of the card.
     *
     * @return The card ID as a {@link String}.
     */
    public String getId() { return id; }

    /**
     * Retrieves the base prestige (victory) points awarded by this card.
     *
     * @return The number of prestige points.
     */
    public int getPrestigePoints() { return prestigePoints; }

    /**
     * Retrieves the food cost required to play or build this card.
     *
     * @return The cost as an integer.
     */
    public int getCost() { return cost; }

    /**
     * Retrieves the specific textual type of the card.
     *
     * @return The card type as a {@link String}.
     */
    public String getType() { return type; }

    /**
     * Retrieves the list of special icons associated with this card.
     *
     * @return A {@link List} of {@link IconType}.
     */
    public List<IconType> getIcon() { return icon; }

    /**
     * Retrieves the general display category of the card.
     *
     * @return The display type as a {@link String} (e.g., "Event", "Building").
     */
    public String getShowType() { return showType; }

    /**
     * Retrieves the discount value provided by this card.
     *
     * @return The discount amount as an integer.
     */
    public int getDiscount() { return discount; }
}