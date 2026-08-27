package it.polimi.ingsw.mesosam05.server.model.card.building;

import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;

/**
 * A lightweight Data Transfer Object (DTO) used exclusively for JSON deserialization.
 * <p>
 * The {@code BuildingSupporter} acts as a temporary bridge between the static, flat data
 * stored in {@code building_deck.json} and the complex, behavior-rich {@link Building} domain objects.
 * <br>
 * <b>Architectural Highlights:</b>
 * <ul>
 * <li><b>Separation of Concerns:</b> By mapping the JSON to this intermediate object first,
 * the actual {@link Building} class does not need to be polluted with parsing logic or
 * conflicting Jackson annotations tailored for deck loading.</li>
 * <li><b>Factory Integration:</b> The {@link BuildingDeck} reads lists of these supporters
 * and feeds their raw data into the {@link it.polimi.ingsw.mesosam05.server.model.card.CardFactory},
 * which then assembles the final polymorphic game objects.</li>
 * </ul>
 * </p>
 */
public class BuildingSupporter { //DTO

    /**
     * The unique string identifier for the card, mapped directly from the JSON "id" field.
     */
    @JsonProperty("id")
    private String id;

    /**
     * The chronological Era this building belongs to. Jackson automatically parses
     * the JSON string into the corresponding {@link Era} enum.
     */
    @JsonProperty("era")
    private Era era;

    /**
     * The base food cost required to purchase this building.
     */
    @JsonProperty("cost")
    private int cost;

    /**
     * The base prestige points awarded by this building.
     */
    @JsonProperty("prestigePoint")
    private int prestigePoint;

    /**
     * The numerical ID determining which specific mechanical effect this building will execute.
     */
    @JsonProperty("effectId")
    private int effectId;

    /**
     * Default empty constructor.
     * <p>
     * <b>Important:</b> This is strictly required by the Jackson library. It allows the
     * {@code ObjectMapper} to instantiate the class via reflection before dynamically
     * injecting the properties.
     * </p>
     */
    public BuildingSupporter() {}

    /**
     * Retrieves the unique identifier of the building.
     *
     * @return The string ID.
     */
    public String getId() { return id; }

    /**
     * Sets the unique identifier. Used by Jackson during parsing.
     *
     * @param id The string ID to set.
     */
    public void setId(String id) { this.id = id; }

    /**
     * Retrieves the Era of the building.
     *
     * @return The {@link Era} enum.
     */
    public Era getEra() { return era; }

    /**
     * Sets the Era. Used by Jackson during parsing.
     *
     * @param era The {@link Era} to set.
     */
    public void setEra(Era era) { this.era = era; }

    /**
     * Retrieves the base food cost.
     *
     * @return The cost as an integer.
     */
    public int getCost() { return cost; }

    /**
     * Sets the base food cost. Used by Jackson during parsing.
     *
     * @param cost The food cost to set.
     */
    public void setCost(int cost) { this.cost = cost; }

    /**
     * Retrieves the base prestige points of the building.
     *
     * @return The prestige points as an integer.
     */
    public int getPrestigePoint() { return prestigePoint; }

    /**
     * Sets the base prestige points. Used by Jackson during parsing.
     *
     * @param prestigePoint The points to set.
     */
    public void setPrestigePoint(int prestigePoint) { this.prestigePoint = prestigePoint; }

    /**
     * Retrieves the effect identifier linking this data to executable logic.
     *
     * @return The effect ID as an integer.
     */
    public int getEffectId() { return effectId; }

    /**
     * Sets the effect identifier. Used by Jackson during parsing.
     *
     * @param effectId The effect ID to set.
     */
    public void setEffectId(int effectId) { this.effectId = effectId; }
}