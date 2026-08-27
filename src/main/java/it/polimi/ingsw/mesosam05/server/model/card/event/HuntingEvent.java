package it.polimi.ingsw.mesosam05.server.model.card.event;

import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.EventType;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.util.List;

/**
 * Represents a Hunting event card.
 * Extends {@link Event} and provides specific logic for resolving hunting events,
 * rewarding players based on the number of hunters in their tribe.
 */
public class HuntingEvent extends Event {

    /**
     * Default constructor for serialization.
     */
    public HuntingEvent() {}

    /**
     * Constructs a new HuntingEvent with the specified type, name, era, and identifier.
     *
     * @param event The type of the event.
     * @param name  The name of the event.
     * @param era   The era this event belongs to.
     * @param id    The unique identifier of the event.
     */
    public HuntingEvent(EventType event, String name, Era era, String id) {
        super(event, name, era, id);
    }

    /**
     * Executes the hunting event logic for all players at the end of a round.
     * Rewards food and prestige points based on the count of hunters in the player's tribe
     * and triggers any event-related building effects.
     *
     * @param players The list of players in the game.
     */
    @Override
    public void onRoundEnd(List<Player> players) {
        for (Player player : players) {
            int hunterCount = player.getTribe().numberOfCharacter(CharacterType.HUNTER);
            for (Building b : player.getTribe().getBuildings()) {
                b.getEffect().onEvent(this, player, getEra());
            }

            // Modify player resources based on the number of hunters
            player.modifyFood(hunterCount, getEra());
            player.modifyPoint(hunterCount * getEra());
        }
    }
}
