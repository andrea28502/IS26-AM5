package it.polimi.ingsw.mesosam05.server.model.card.building;

import it.polimi.ingsw.mesosam05.common.enumfile.IconType;

/**
 * A concrete implementation of {@link BuildingEffect} that provides permanent, passive resource icons.
 * <p>
 * This class represents the <b>Strategy</b> for buildings (specifically Building ID 8 from Era II)
 * that grant virtual icons used for majority calculations during events.
 * <br>
 * <b>Architectural Highlights:</b>
 * <ul>
 * <li><b>Passive Hook Injection:</b> Rather than modifying the player's physical card collection,
 * this effect intercepts requests from the game engine during the Shamanic Ritual. It seamlessly
 * injects extra icons into the calculation without polluting the player's actual {@code Tribe} inventory.</li>
 * </ul>
 * </p>
 */
public class StaticIconEffect extends BuildingEffect {

    /**
     * Constructs a Static Icon Effect.
     *
     * @param id The unique identifier mapping to the specific rule (typically "8").
     */
    public StaticIconEffect(String id) {
        super(id);
    }

    @Override
    public int getIconBonus(IconType type) {
        // Intercepts the request for Shaman icons and injects the +3 bonus
        if (type == IconType.SHAMANICON) {
            return 3;
        }

        // Ignored for any other icon type (e.g., Builder icons, Gatherer icons)
        return 0;
    }
}