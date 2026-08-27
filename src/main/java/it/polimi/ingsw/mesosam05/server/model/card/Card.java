package it.polimi.ingsw.mesosam05.server.model.card;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.IconType;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.card.character.CharacterCard;
import it.polimi.ingsw.mesosam05.server.model.card.event.Event;
import it.polimi.ingsw.mesosam05.server.model.card.event.HuntingEvent;
import it.polimi.ingsw.mesosam05.server.model.card.event.RitualEvent;
import it.polimi.ingsw.mesosam05.server.model.card.event.SusteinmentEvent;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class representing all cards within the game.
 * Uses Jackson polymorphic serialization to handle different card subtypes.
 */
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type",
        visible = true)
@JsonSubTypes({
        @JsonSubTypes.Type(value = TribeCard.class, name = "Tribe"),
        @JsonSubTypes.Type(value = Building.class, name = "Building"),
        @JsonSubTypes.Type(value = Event.class, name = "Event"),
        @JsonSubTypes.Type(value = HuntingEvent.class, name = "HuntingEvent"),
        @JsonSubTypes.Type(value = SusteinmentEvent.class, name = "SusteinmentEvent"),
        @JsonSubTypes.Type(value = RitualEvent.class, name = "RitualEvent"),
        @JsonSubTypes.Type(value = CharacterCard.class, name = "CharacterCard"),
})
public abstract class Card implements Serializable {

    private Era era;
    private String id;
    private String name;
    private int prestigePoint;

    /**
     * Default constructor for serialization purposes.
     */
    public Card(){}

    /**
     * Constructs a card with an identifier and prestige points.
     *
     * @param id The unique identifier of the card.
     * @param pp The prestige points value.
     */
    public Card(String id, int pp){
        this.id = id;
        this.prestigePoint = pp;
    }

    /**
     * Constructs a fully initialized card.
     *
     * @param era           The era of the card.
     * @param id            The unique identifier of the card.
     * @param name          The name of the card.
     * @param prestigePoint The prestige points value.
     */
    public Card(Era era, String id, String name, int prestigePoint) {
        this.era = era;
        this.id = id;
        this.name = name;
        this.prestigePoint = prestigePoint;
    }

    /**
     * Gets the numerical value of the era.
     *
     * @return The era value as an integer.
     */
    public int getEra() { return era.getValue(); }

    /**
     * Gets the prestige points of the card.
     *
     * @return The prestige points.
     */
    public int getPrestigePoint() { return prestigePoint; }

    /**
     * Returns the type of the card as a string.
     *
     * @return The card type identifier.
     */
    public String showTypeOfCard() { return ""; }

    /**
     * Gets the unique identifier of the card.
     *
     * @return The ID as a string.
     */
    public String getId() {
        return id;
    }

    /**
     * Sets the era of the card.
     *
     * @param era The era to set.
     */
    public void setEra(Era era) { this.era = era; }

    /**
     * Sets the unique identifier of the card.
     *
     * @param id The ID to set.
     */
    public void setId(String id) { this.id = id; }

    /**
     * Sets the name of the card.
     *
     * @param name The name to set.
     */
    public void setName(String name) { this.name = name; }

    /**
     * Sets the prestige points of the card.
     *
     * @param prestigePoint The prestige points to set.
     */
    public void setPrestigePoint(int prestigePoint) { this.prestigePoint = prestigePoint; }

    /**
     * Defines the logic for acquiring the card.
     *
     * @param player The player acquiring the card.
     * @param board  The game board.
     */
    public abstract void getAcquiredBy(Player player, Board board);

    /**
     * Returns a string representation of the card's specific type or effect.
     *
     * @return A description of the card type.
     */
    public abstract String showType();

    /**
     * Gets the list of icons present on the card. Defaults to an empty list.
     *
     * @return A list of {@link IconType}s.
     */
    public List<IconType> getIcons(){
        return new ArrayList<>();
    }
}

