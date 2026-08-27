package it.polimi.ingsw.mesosam05.server.model.card.building;

import it.polimi.ingsw.mesosam05.server.model.card.Card;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import it.polimi.ingsw.mesosam05.server.model.player.Tribe;

/**
 * A concrete implementation of {@link BuildingEffect} that awards immediate resource bonuses.
 * <p>
 * This class represents the <b>Strategy</b> for Era I buildings that provide instant bursts
 * of Food in response to specific micro-actions taken by the player during their turn.
 * <br>
 * <b>Architectural Highlights:</b>
 * <ul>
 * <li><b>Reactive Hook:</b> By overriding the {@link #onAction(String, Player, Card)} method,
 * this effect acts as an observer. It listens for specific action triggers broadcasted by the
 * player's {@link Tribe} or the game controller, decoupling the building's logic from the core turn sequence.</li>
 * <li><b>Era-Independent Modifications:</b> Uses Era {@code 0} when calling {@code modifyFood}
 * to signal to the core model that this is an immediate, out-of-phase resource injection.</li>
 * </ul>
 * </p>
 */
public class ImmediateBonusEffect extends BuildingEffect {

    /**
     * Constructs an Immediate Bonus Effect.
     *
     * @param id The unique identifier mapping to the specific rule (e.g., "4", "5", "6").
     */
    public ImmediateBonusEffect(String id) {
        super(id); // Passes the ID up to the base strategy class for reference
    }

    /**
     * Evaluates a broadcasted micro-action and injects immediate resources if the
     * action matches the building's specific trigger condition.
     * <p>
     * <b>Action Logic Evaluated:</b>
     * <ul>
     * <li><b>Building 6 (Trigger: "TOTEM_RETURN"):</b> Awards 1 Food instantly whenever the
     * player's Totem returns to the Turn Order track from a bonus space.</li>
     * </ul>
     * </p>
     *
     * @param actionType A standardized string indicating what action just occurred.
     * @param p          The player who owns this building and performed the action.
     * @param card       The specific card drafted that triggered the action (can be null if inapplicable).
     */

    @Override
    public void onAction(String actionType, Player p, Card card) {
        if (effectId.equals("6")) {
            if (actionType.equals("TOTEM_RETURN")) {
                p.modifyFood(1, 0); // Era 0 signifies an immediate bonus
            }
        }
    }
}