package it.polimi.ingsw.mesosam05.server.model.card.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.EventType;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.card.TribeCard;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.util.List;

/**
 * Represents an Event card in the game.
 * Extends {@link TribeCard} and defines the logic for triggering event effects
 * at the end of a round.
 */
public class Event extends TribeCard {

    /**
     * The type of the event.
     */
    @JsonProperty("event")
    private EventType event;

    /**
     * Default constructor for serialization and deserialization.
     */
    public Event(){
        super();
    }

    /**
     * Constructs a new Event with the specified type, name, era, and identifier.
     *
     * @param event The type of the event.
     * @param name  The name of the event.
     * @param era   The era this event belongs to.
     * @param id    The unique identifier of the event.
     */
    public Event(EventType event, String name, Era era, String id) {
        super(false, 0, null, era, id, name, 0);
        this.event = event;
    }

    /**
     * Executes the event logic for all players at the end of a round.
     * Iterates through all players and their buildings, triggering any event-related effects.
     *
     * @param players The list of players in the game.
     */
    @Override
    public void onRoundEnd(List<Player> players){
        for (Player player : players) {
            for (Building b : player.getTribe().getBuildings()) {
                b.getEffect().onEvent(this, player, getEra());
            }
        }
    }

    /**
     * Gets the type of the event.
     *
     * @return The {@link EventType} of the event.
     */
    public EventType getEvent() { return event; }

    /**
     * Defines behavior when acquired by a player.
     * Event cards are typically not acquired in the same way as other cards.
     *
     * @param player The player acquiring the card.
     * @param board  The game board.
     */
    @Override
    public void getAcquiredBy(Player player, Board board) { }

    /**
     * Prints the type of the event to the console.
     */
    public void getType(){
        System.out.println("type" + this.event);
    }

    /**
     * Sets the type of the event.
     *
     * @param event The {@link EventType} to set.
     */
    @JsonProperty("event")
    public void setEvent(EventType event){
        this.event = event;
    }

    /**
     * Returns a formatted string representing the event description.
     *
     * @return A string describing the event.
     */
    @Override
    public String showType() {
        String name = switch (this.event) {
            case SUSTENANCE -> "SOSTENTAMENTO";
            case HUNTING -> "CACCIA";
            case RITUAL -> "RITUALE";
        };
        return "EVENTO: " + name;
    }

    /**
     * Returns the general category type of this card.
     *
     * @return The string "Event".
     */
    @Override
    public String showTypeOfCard(){
        return "Event";
    }
}