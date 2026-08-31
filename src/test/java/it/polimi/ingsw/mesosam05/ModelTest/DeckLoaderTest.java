package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.server.model.card.building.BuildingSupporter;
import it.polimi.ingsw.mesosam05.server.model.card.character.CharacterSupporter;
import it.polimi.ingsw.mesosam05.server.model.card.event.EventSupporter;
import it.polimi.ingsw.mesosam05.server.model.services.DeckLoader;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DeckLoaderTest {

    @Test
    void testCharacterDeckLoading() {
        // Corretto con il percorso nel classpath
        String charPath = "/json/tribe_deck.json";
        List<CharacterSupporter> deck = DeckLoader.loadCharacterDeck(charPath);
        assertNotNull(deck);
        assertFalse(deck.isEmpty());
        for (CharacterSupporter s : deck) {
            assertNotNull(s.getId());
            assertNotNull(s.getCharacterType());
        }
    }

    @Test
    void testEventDeckLoading() {
        // Corretto con il percorso nel classpath
        String eventPath = "/json/event_deck.json";
        List<EventSupporter> deck = DeckLoader.loadEventDeck(eventPath);
        assertNotNull(deck);
        assertFalse(deck.isEmpty());
        for (EventSupporter s : deck) {
            assertNotNull(s.getId());
            assertNotNull(s.getEvent());
        }
    }

    @Test
    void testBuildingDeckLoading() {
        // Già corretto con la cartella json/
        String buildPath = "/json/building_deck.json";
        List<BuildingSupporter> deck = DeckLoader.loadBuildingDeck(buildPath);
        assertNotNull(deck);
        assertFalse(deck.isEmpty());
        for (BuildingSupporter s : deck) {
            assertNotNull(s.getId());
            assertTrue(s.getCost() >= 0);
        }
    }

    @Test
    void testLoadingWithInvalidPath() {
        // Ci aspettiamo che un percorso non valido lanci un'eccezione (es. IllegalArgumentException o Exception)
        assertThrows(Exception.class, () -> {
            DeckLoader.loadCharacterDeck("/json/invalid/path.json");
        });
    }
}