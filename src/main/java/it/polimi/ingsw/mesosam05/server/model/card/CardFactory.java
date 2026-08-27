package it.polimi.ingsw.mesosam05.server.model.card;

import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.EventType;
import it.polimi.ingsw.mesosam05.common.enumfile.IconType;
import it.polimi.ingsw.mesosam05.server.model.card.building.*;
import it.polimi.ingsw.mesosam05.server.model.card.character.CharacterCard;
import it.polimi.ingsw.mesosam05.server.model.card.event.Event;
import it.polimi.ingsw.mesosam05.server.model.card.event.HuntingEvent;
import it.polimi.ingsw.mesosam05.server.model.card.event.RitualEvent;
import it.polimi.ingsw.mesosam05.server.model.card.event.SusteinmentEvent;

import java.util.List;

/**
 * Factory class responsible for the instantiation of different types of cards
 * based on their specific configurations and requirements.
 */
public class CardFactory {

    /**
     * Creates an event card based on its type.
     *
     * @param era  The era the event belongs to.
     * @param type The type of the event.
     * @param id   The unique identifier for the event.
     * @return A new instance of an {@link Event} subclass.
     */
    public static Event createEvent(Era era, EventType type, String id) {
        Event event;
        return switch (type) {
            case EventType.RITUAL -> new RitualEvent(
                    type,
                    "name",
                    era,
                    id
            );
            case EventType.HUNTING -> new HuntingEvent(
                    type,
                    "name",
                    era,
                    id
            );
            case EventType.SUSTENANCE -> new SusteinmentEvent(
                    type,
                    "name",
                    era,
                    id
            );
        };
    }

    /**
     * Creates a building card and assigns the appropriate effect based on the effect ID.
     *
     * @param era      The era the building belongs to.
     * @param pp       The prestige points provided by the building.
     * @param cost     The cost of the building.
     * @param id       The unique identifier for the building.
     * @param effectId The identifier for the building's specific effect logic.
     * @return A new instance of a {@link Building}.
     */
    public static Building createBuilding(Era era, int pp, int cost, String id, String effectId) {

        BuildingEffect effect = switch (effectId) {
            // --- ERA I ---
            case "1" -> new EventModifierEffect("1", EventType.SUSTENANCE, CharacterType.GATHERER);
            case "3" -> new EventModifierEffect("3", EventType.RITUAL, null);
            case "6" -> new ImmediateBonusEffect("6");

            // --- ERA II ---
            case "8" -> new StaticIconEffect("8");
            case "10" -> new EventModifierEffect("10", EventType.RITUAL, null);
            case "13" -> new EventModifierEffect("13", EventType.HUNTING, CharacterType.HUNTER);

            // --- ERA III ---
            case "15" -> new EndGameScoringEffect("15", CharacterType.BUILDER, 4);
            case "16" -> new EndGameScoringEffect("16", null, 25);
            case "17" -> new EndGameScoringEffect("17", CharacterType.GATHERER, 4);
            case "19" -> new EndGameScoringEffect("19", CharacterType.SHAMAN, 4);
            case "20" -> new EndGameScoringEffect("20", CharacterType.HUNTER, 3);

            // Building 12 and 14 are managed in the model
            default -> new BuildingEffect(effectId) {};
        };

        return new Building(cost, pp, effect, era, "", id);
    }

    /**
     * Creates a character card with the specified attributes.
     *
     * @param era       The era the character belongs to.
     * @param icons     The list of icons on the card.
     * @param minPlayer The minimum number of players required for this card.
     * @param type      The character type.
     * @param pp        The prestige points provided.
     * @param d         The discount value.
     * @param id        The unique identifier for the card.
     * @return A new instance of a {@link CharacterCard}.
     */
    public static CharacterCard createCharacter(Era era, List<IconType> icons, int minPlayer, CharacterType type, int pp, int d, String id) {
        return new CharacterCard(
                era,
                id,
                icons,
                minPlayer,
                "bho",
                true,
                pp,
                type,
                d
        );
    }

}