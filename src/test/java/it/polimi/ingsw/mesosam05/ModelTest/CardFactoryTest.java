package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.*;
import it.polimi.ingsw.mesosam05.server.model.card.CardFactory;
import it.polimi.ingsw.mesosam05.server.model.card.building.*;
import it.polimi.ingsw.mesosam05.server.model.card.event.*;
import it.polimi.ingsw.mesosam05.server.model.card.character.CharacterCard;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class CardFactoryTest {
    @Test
    void testCreateEventSubtypes() {
        Event ritual = CardFactory.createEvent(Era.ERA1, EventType.RITUAL, "E1");
        assertInstanceOf(RitualEvent.class, ritual);
        Event hunting = CardFactory.createEvent(Era.ERA1, EventType.HUNTING, "E2");
        assertInstanceOf(HuntingEvent.class, hunting);
        Event sustenance = CardFactory.createEvent(Era.ERA1, EventType.SUSTENANCE, "E3");
        assertInstanceOf(SusteinmentEvent.class, sustenance);
    }

    @Test
    void testCreateBuildingEffects() {
        Building b1 = CardFactory.createBuilding(Era.ERA1, 2, 3, "ID1", "1");
        assertNotNull(b1.getEffect());

        Building b4 = CardFactory.createBuilding(Era.ERA1, 2, 3, "ID4", "4");
        // Controlla che non sia nullo (o verifica contro la classe base BuildingEffect)
        assertNotNull(b4.getEffect());

        Building b15 = CardFactory.createBuilding(Era.ERA3, 5, 5, "ID15", "15");
        assertNotNull(b15.getEffect());
    }

    @Test
    void testCreateBuildingDefault() {
        Building bUnknown = CardFactory.createBuilding(Era.ERA1, 0, 0, "ID", "999");
        assertNotNull(bUnknown.getEffect());
        assertEquals("999", bUnknown.getEffect().getEffectId());
    }

    @Test
    void testCreateCharacter() {
        CharacterCard character = CardFactory.createCharacter(
                Era.ERA1, new ArrayList<>(), 2, CharacterType.HUNTER, 5, 0, "C1");
        assertNotNull(character);
        assertEquals(CharacterType.HUNTER, character.getCharacterType());
        assertEquals("C1", character.getId());
    }
}
