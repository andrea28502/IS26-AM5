package it.polimi.ingsw.mesosam05.server.model.card.event;

import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.EventType;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.util.List;

/**
 * Represents a Sustenance event card.
 * Extends {@link Event} and implements the specific logic for feeding the tribe,
 * calculating food costs based on character counts and applying penalties for insufficient food.
 */
public class SusteinmentEvent extends Event {

    /**
     * Default constructor for serialization.
     */
    public SusteinmentEvent() {}

    /**
     * Constructs a new SusteinmentEvent with the specified type, name, era, and identifier.
     *
     * @param event The type of the event.
     * @param name  The name of the event.
     * @param era   The era this event belongs to.
     * @param id    The unique identifier of the event.
     */
    public SusteinmentEvent(EventType event, String name, Era era, String id) {
        super(event, name, era, id);
    }

    /**
     * Executes the sustenance event logic for all players at the end of a round.
     * Calculates the total food cost required to maintain the tribe, applies discounts,
     * deducts available food, and penalizes players with prestige points if they cannot
     * afford the sustenance cost.
     *
     * @param players The list of players in the game.
     */
    @Override
    public void onRoundEnd(List<Player> players) {
        for (Player player : players) {
            // Trigger any event-related effects from the player's buildings
            for (Building b : player.getTribe().getBuildings()) {
                if (b.getEffect() != null) b.getEffect().onEvent(this, player, getEra());
            }

            int totalCharacters = 0;
            for (CharacterType type : CharacterType.values()) {
                totalCharacters += player.getTribe().numberOfCharacter(type);
            }

            int gatherers = player.getTribe().numberOfCharacter(CharacterType.GATHERER);
            int finalCost = Math.max(0, totalCharacters - (gatherers * 3));
            int multiplier = Math.min(getEra(), 3);

            if (player.getFood() >= finalCost) {
                player.modifyFood(-finalCost, 0);
            } else {
                int foodAvailable = player.getFood();
                int unfed = finalCost - foodAvailable;
                player.modifyFood(-foodAvailable, 0); // Paga tutto il cibo che ha
                player.modifyPoint(-unfed * multiplier);
            }
        }
    }
}