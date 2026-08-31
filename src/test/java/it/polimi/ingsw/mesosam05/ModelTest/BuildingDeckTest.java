package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.card.building.BuildingDeck;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class BuildingDeckTest {
    private BuildingDeck deck;

    @BeforeEach
    void setUp() {
        assertDoesNotThrow(() -> {
            deck = new BuildingDeck();
        });
    }

    @Test
    void testDeckInitialization() {
        assertNotNull(deck.getBEra1());
        assertNotNull(deck.getBEra2());
        assertNotNull(deck.getBEra3());
        assertEquals(1, deck.getEra());
    }

    @Test
    void testEraTransitions() {
        Board mockBoard = new Board();
        deck.drawFromEra(Era.ERA2, mockBoard);
        assertEquals (2, deck.getEra());
        deck.drawFromEra(Era.ERA3, mockBoard);
        assertEquals (3, deck.getEra());
        assertFalse(mockBoard.getListBuildingsLower().isEmpty());
    }

    @Test
    void testBuildingEffectAssign() {
        // CORRETTO: Adattato a 2 giocatori in accordo con le specifiche base
        List<Building> selected = deck.buildDeck(2);
        for (Building b : selected) {
            assertNotNull(b.getEffect());
            assertNotNull(b.getEffect().getDescription());
        }
    }
}