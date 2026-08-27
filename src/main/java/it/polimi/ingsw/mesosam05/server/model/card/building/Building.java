package it.polimi.ingsw.mesosam05.server.model.card.building;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.card.Card;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.io.Serializable;

/**
 * Represents a Building Card in the game.
 * <p>
 * Unlike standard Tribe cards, Buildings have a specific food cost to acquire and provide
 * powerful unique effects ranging from immediate bonuses to end-game scoring multipliers.
 * <br>
 * <b>Architectural Highlights:</b>
 * <ul>
 * <li><b>Polymorphism:</b> Overrides the {@link #getAcquiredBy(Player, Board)} method to enforce
 * building-specific acquisition rules (like applying discounts and checking food balances).</li>
 * <li><b>Serialization Strategy:</b> The complex behavioral {@code effect} is marked with
 * {@code @JsonIgnore} to prevent the persistence engine from trying to serialize behavioral logic.</li>
 * </ul>
 * </p>
 *
 * <b>Available Building Effects (Simplified Rules Version):</b>
 * <ul>
 * <li><b>Era I:</b>
 *   <ul>
 *     <li>Sustenance Modifiers (e.g., Gatherers cost 0 food).</li>
 *     <li>Ritual Modifier (Nullifies Prestige penalty for losing the Shamanic Ritual).</li>
 *     <li>Turn Order Hook (Grants 1 food when the Totem returns to the Turn Order track).</li>
 *   </ul>
 * </li>
 * <li><b>Era II:</b>
 *   <ul>
 *     <li>Final Scoring (e.g., Doubling Builder points).</li>
 *     <li>Static Bonus (Provides 3 permanent Shaman icons for Ritual majorities).</li>
 *     <li>Event Modifiers (Activates Hunting event bonuses).</li>
 *     <li>Ritual Modifier (Doubles Prestige points won/lost during Rituals).</li>
 *   </ul>
 * </li>
 * <li><b>Era III:</b>
 *   <ul>
 *     <li>Special Rule (Allows drawing from the Upper Row regardless of Offer Tile restrictions).</li>
 *     <li>Massive Final Scoring (Flat 25 points, or multiplier points for specific owned classes).</li>
 *   </ul>
 * </li>
 * </ul>
 */

@JsonIgnoreProperties(ignoreUnknown = true)
public class Building extends Card implements Serializable {

    /**
     * The base amount of food required to acquire this building.
     */
    private int cost;

    /**
     * The base prestige points awarded simply for building this structure.
     */
    int prestigePoint;

    /**
     * The specific mechanical effect tied to this building.
     * Ignored during JSON serialization to maintain a clean data-only backup schema.
     */
    @JsonIgnore
    private BuildingEffect effect;

    /**
     * Default empty constructor.
     * <p>
     * <b>Important:</b> Required by the Jackson JSON parsing library to instantiate
     * the object before dynamically populating its fields during server recovery.
     * </p>
     */
    public Building(){}

    /**
     * Constructs a fully initialized Building Card.
     *
     * @param cost          The base food cost.
     * @param prestigePoint The base prestige points awarded.
     * @param effect        The behavioral effect implementation.
     * @param era           The chronological Era this card belongs to.
     * @param name          The thematic name of the building.
     * @param id            The unique string identifier mapping to its specific effect logic.
     */
    public Building(int cost, int prestigePoint, BuildingEffect effect, Era era, String name, String id) {
        super(era, id, name, prestigePoint);
        this.cost = cost;
        this.effect = effect;
    }

    /**
     * Executes the acquisition protocol when a player drafts this building.
     * <p>
     * <b>Domain Logic Enforcement:</b>
     * <ol>
     * <li>Calculates the true cost by applying any discounts the player's Tribe might have.</li>
     * <li>Uses {@code Math.max(0, ...)} to ensure costs never drop below zero.</li>
     * <li>Verifies the player has sufficient food.</li>
     * <li>Deducts the food, adds the card to the player's Tribe, and safely removes it from the board.</li>
     * </ol>
     * </p>
     *
     * @param player The player attempting to acquire the building.
     * @param board  The central game board containing the card rows.
     */
    @Override
    public void getAcquiredBy(Player player, Board board) {
        int currentCost = this.getCost();
        int discount = player.getTribe().discountOfBuildings();
        int finalCost = Math.max(0, currentCost + discount);

        if (player.getFood() >= finalCost) {
            player.modifyFood(-finalCost, 0);
            player.getTribe().addCardToTribe(this, player);

            if (board != null) {
                board.getListBuildingsUpper().remove(this);
                board.getListBuildingsLower().remove(this);
            }
        } else {
            System.out.println("[WARNING] Cibo insufficiente per l'edificio.");
        }
    }

    /**
     * Retrieves the base food cost of the building.
     *
     * @return The cost as an integer.
     */
    public int getCost() {
        return cost;
    }

    public void setCost(int cost) { this.cost = cost; }

    /**
     * Retrieves the specific mechanical effect bound to this building.
     *
     * @return The {@link BuildingEffect} interface implementation.
     */
    public BuildingEffect getEffect() {
        return effect;
    }

    /**
     * Generates a descriptive string for the client UI containing the building's effect.
     *
     * @return A formatted string describing the effect, or "Nessun effetto" if none exists.
     */
    @Override
    public String showType() {
        String desc = (this.effect != null) ? this.effect.getDescription() : "Nessun effetto";
        return "EDIFICIO: " + desc;
    }

    /**
     * Provides a standardized identifier used by the DTO Mapper to categorize the card type.
     *
     * @return The literal string "Building".
     */
    @Override
    public String showTypeOfCard(){
        return "Building";
    }
}