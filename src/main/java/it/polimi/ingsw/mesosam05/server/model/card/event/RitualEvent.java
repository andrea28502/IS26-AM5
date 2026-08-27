package it.polimi.ingsw.mesosam05.server.model.card.event;

import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.EventType;
import it.polimi.ingsw.mesosam05.common.enumfile.IconType;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.util.List;

/**
 * Represents a Ritual event card.
 * Extends {@link Event} and implements the specific logic for Shamanic Rituals,
 * evaluating prestige points and penalties based on the number of Shaman icons
 * compared among all players.
 */
public class RitualEvent extends Event {

    /**
     * Default constructor for serialization.
     */
    public RitualEvent(){}

    /**
     * The type of this event.
     */
    private final EventType event = EventType.RITUAL;

    /**
     * Constructs a new RitualEvent with the specified type, name, era, and identifier.
     *
     * @param event The type of the event.
     * @param name  The name of the event.
     * @param era   The era this event belongs to.
     * @param id    The unique identifier of the event.
     */
    public RitualEvent(EventType event, String name, Era era, String id) {
        super(event, name, era, id);
    }

    /**
     * Executes the ritual event logic for all players at the end of a round.
     * Determines the maximum and minimum number of Shaman icons across all players,
     * awards prestige points to leaders, applies penalties to those with the fewest icons,
     * and triggers any relevant event-related building effects.
     *
     * @param players The list of players in the game.
     */
    @Override
    public void onRoundEnd(List<Player> players) {

        int maxShamanIcons = -1;
        int minShamanIcons = 10;
        if (this.event == EventType.RITUAL) {
            for (Player p : players) {
                int maxCount = p.getTribe().numberOfIcon(IconType.SHAMANICON);
                int minCount = p.getTribe().numberOfIcon(IconType.SHAMANICON);
                if (minCount < minShamanIcons) minShamanIcons = minCount;
                if (maxCount > maxShamanIcons) maxShamanIcons = maxCount;
            }
        }

        for (Player player : players) {
            int[] result = new int[2];
            int shamanCount = player.getTribe().numberOfIcon(IconType.SHAMANICON);
            for (Building b : player.getTribe().getBuildings()) {
                b.getEffect().onEvent(this, player, getEra());
            }

            if (shamanCount == maxShamanIcons && maxShamanIcons > 0) {
                int plusPoint = switch (getEra()) {
                    case 1 -> 5;
                    case 2 -> 10;
                    case 3, 4 -> 15;
                    default -> 0;
                };
                if (player.getTribe().hasBuilding("106"))
                    plusPoint = plusPoint * 2;
                player.modifyPoint(plusPoint);

            }
            if (shamanCount == minShamanIcons && minShamanIcons >= 0) {
                int penalty = switch (getEra()) {
                    case 1 -> -3;
                    case 2 -> -5;
                    case 3, 4 -> -7;
                    default -> 0;
                };
                // Building 3 exception
                if (player.getTribe().hasBuilding("99"))
                    penalty = 0;
                player.modifyPoint(penalty);
            }
        }
    }
}