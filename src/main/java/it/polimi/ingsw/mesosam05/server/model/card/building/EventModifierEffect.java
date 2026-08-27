package it.polimi.ingsw.mesosam05.server.model.card.building;

import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.common.enumfile.EventType;
import it.polimi.ingsw.mesosam05.server.model.card.event.Event;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import it.polimi.ingsw.mesosam05.server.model.player.Tribe;

/**
 * A concrete implementation of {@link BuildingEffect} that alters how global events resolve.
 * <p>
 * This class represents the <b>Strategy</b> for buildings that provide passive bonuses or
 * discounts triggered during the resolution of specific game events (e.g., Sustenance, Hunting).
 * <br>
 * <b>Architectural Highlights:</b>
 * <ul>
 * <li><b>Event-Driven Reactivity:</b> Instead of the main game loop checking every player's buildings
 * to see if rules change, the game simply broadcasts the event to the buildings via the {@link #onEvent} hook.
 * This effect evaluates the event type and reacts autonomously.</li>
 * <li><b>Target Filtering:</b> By holding a specific {@code trigger} condition, it instantly drops
 * irrelevant events, ensuring high performance during game loop execution.</li>
 * </ul>
 * </p>
 */
public class EventModifierEffect extends BuildingEffect {

    /**
     * The specific global event (e.g., SUSTENANCE, HUNTING) that triggers this building's effect.
     */
    private EventType trigger;

    /**
     * The character class (e.g., GATHERER, ARTIST) used as a multiplier for the bonus.
     * Can be {@code null} for buildings that modify events without relying on a specific character count
     * (e.g., Buildings 3 and 10 which modify Ritual rules).
     */
    private CharacterType target;

    /**
     * Constructs an Event Modifier Effect.
     *
     * @param id      The unique identifier mapping to the specific rule.
     * @param trigger The {@link EventType} required to activate the effect.
     * @param target  The {@link CharacterType} dictating the scale of the bonus, or {@code null}.
     */
    public EventModifierEffect(String id, EventType trigger, CharacterType target) {
        super(id); // Pass the ID up to the base strategy class
        this.trigger = trigger;
        this.target = target;
    }

    /**
     * Evaluates a broadcasted global event and applies the building's modifier if applicable.
     * <p>
     * <b>Event Logic Evaluated:</b>
     * <ul>
     * <li><b>Sustenance (ID 1):</b> Acts as a discount by refunding 1 Food for every
     * instance of the {@code target} character in the player's tribe.</li>
     * <li><b>Hunting (ID 13):</b> Awards 1 bonus Food and 1 bonus Prestige Point for every Hunter.</li>
     * </ul>
     * </p>
     *
     * @param event The global event currently being resolved by the game.
     * @param p     The player who owns this building.
     * @param era   The current chronological era of the game.
     */

    @Override
    public void onEvent(Event event, Player p, int era) {
        Tribe t = p.getTribe();
        EventType type = event.getEvent();
        if (type != trigger) return;

        switch (type) {
            case SUSTENANCE -> {
                // Buildings 1, 2, 11: Refund food for specific character types
                p.modifyFood(t.numberOfCharacter(target), era);
            }

            case HUNTING -> {
                // Building 13: Bonus food and prestige points based on Hunters
                int hunters = t.numberOfCharacter(CharacterType.HUNTER);
                p.modifyFood(hunters, era);
                p.modifyPoint(hunters);
            }
        }
    }
}
