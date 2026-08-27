package it.polimi.ingsw.mesosam05.server.model.card.building;

import it.polimi.ingsw.mesosam05.common.enumfile.IconType;
import it.polimi.ingsw.mesosam05.server.model.card.Card;
import it.polimi.ingsw.mesosam05.server.model.card.event.Event;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import it.polimi.ingsw.mesosam05.server.model.player.Tribe;

/**
 * Base class encapsulating the specific mechanical behaviors of Building Cards.
 * <p>
 * <b>Architectural Highlights:</b>
 * <ul>
 * <li><b>Composition over Inheritance:</b> Instead of creating 21 different subclasses of {@code Building}
 * for every unique effect, the game uses composition. A {@code Building} simply "has-a" {@code BuildingEffect}.</li>
 * <li><b>Strategy Pattern & Hook Methods:</b> This class acts as a baseline Strategy. It provides empty
 * "Hook" methods (e.g., {@code onEvent}, {@code getEndGamePoints}). Specific implementations generated
 * by the Card Factory will override only the specific hooks they need, ignoring the rest.</li>
 * </ul>
 * </p>
 */
public class BuildingEffect {

    /**
     * The unique identifier determining which specific logic this effect applies.
     * This directly maps to the JSON configuration files and eliminates the need for extensive class hierarchies.
     */
    protected String effectId;

    /**
     * Constructs a baseline Building Effect with a specified ID.
     *
     * @param effectId The string identifier for the effect.
     */
    public BuildingEffect(String effectId) {
        this.effectId = effectId;
    }

    /**
     * Retrieves the identifier of this specific effect.
     *
     * @return The effect ID.
     */
    public String getEffectId() {
        return this.effectId;
    }

    /**
     * Hook method triggered during global Event resolutions (HUNTING, RITUAL, SUSTENANCE).
     * <p>
     * Overridden by effects like ID 1 and 13 to alter how events impact the player.
     * </p>
     *
     * @param event The global event currently being resolved.
     * @param p     The player who owns this building.
     * @param era   The current chronological era of the game.
     */

    public void onEvent(Event event, Player p, int era) {}

    /**
     * Hook method triggered during the final game scoring phase.
     * <p>
     * Overridden by Era II and Era III buildings (like ID 7, 12, 15-21) to calculate massive
     * point bonuses based on the player's tribe composition.
     * </p>
     *
     * @param t The player's current Tribe containing all their drafted cards.
     * @return The number of extra victory points to award. Defaults to 0.
     */
    public int getEndGamePoints(Tribe t) { return 0; }

    /**
     * Hook method for calculating passive static bonuses.
     * <p>
     * Specifically used by Building ID 8 to inject extra, invisible Shaman icons into the player's
     * tribe when resolving Ritual majorities.
     * </p>
     *
     * @param type The specific type of icon being queried.
     * @return The amount of bonus icons provided by this building. Defaults to 0.
     */
    public int getIconBonus(IconType type) { return 0; }

    /**
     * Hook method triggered reactively by specific immediate actions during gameplay.
     * <p>
     * Overridden by Era I buildings (ID 4, 5, 6) to instantly award resources when the player
     * drafts specific card combinations or places their totem.
     * </p>
     *
     * @param actionType A string detailing what action just occurred (e.g., "PAIR_CREATED").
     * @param p          The player who performed the action.
     * @param addedCard  The specific card that was drafted (can be null if irrelevant to the action).
     */
    public void onAction(String actionType, Player p, Card addedCard) {}

    /**
     * Provides the localized UI description detailing what this building does.
     * <p>
     * This method acts as a centralized dictionary for all building effects in the game,
     * ensuring that the client UI always displays the correct tooltip based on the JSON ID.
     * </p>
     *
     * @return A formatted String containing the rulebook explanation of the effect.
     */
    public String getDescription() {
        if (this.effectId == null) return "";
        return switch (this.effectId) {
            case "1" -> "Sconto di 1 Cibo per ogni Raccoglitore durante il Sostentamento.";
            case "3" -> "Durante il Rituale Sciamanico non perdi PP se hai meno icone degli altri.";
            case "6" -> "Ottieni 1 Cibo extra se piazzi il Totem su uno spazio bonus Cibo.";

            // --- ERA II ---
            case "8" -> "La tua tribù possiede 3 icone Stella aggiuntive per il Rituale.";
            case "10" -> "Raddoppia i PP ottenuti o persi durante il Rituale Sciamanico.";
            case "12" -> "A fine partita, raddoppia i PP indicati sulle tue carte Costruttore.";
            case "13" -> "Durante la Caccia, prendi 1 Cibo e 1 PP extra per ogni tuo Cacciatore.";

            // --- ERA III ---
            case "14" -> "A fine round, puoi prendere 1 carta dalla fila superiore pagandone il costo.";
            case "15" -> "A fine partita, ottieni 4 PP per ogni tua carta Costruttore.";
            case "16" -> "A fine partita, guadagni 25 Punti Prestigio.";
            case "17" -> "A fine partita, ottieni 4 PP per ogni tua carta Raccoglitore.";
            case "19" -> "A fine partita, ottieni 4 PP per ogni tua carta Sciamano.";
            case "20" -> "A fine partita, ottieni 3 PP per ogni tua carta Cacciatore.";

            default -> "Effetto non trovato.";
        };
    }
}


