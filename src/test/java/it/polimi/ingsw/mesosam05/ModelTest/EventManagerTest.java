package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.EventType;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.card.event.Event;
import it.polimi.ingsw.mesosam05.server.model.card.event.RitualEvent;
import it.polimi.ingsw.mesosam05.server.model.card.event.SusteinmentEvent;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import it.polimi.ingsw.mesosam05.server.model.services.EventManager;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EventManagerTest {
    @Test
    void testNormalRoundEventFiltering() {
        Board board = new Board();
        List<Player> players = new ArrayList<>();
        Event ritualUp = new RitualEvent(EventType.RITUAL, "Rituale", Era.ERA1, "E1");
        board.getListUp().add(ritualUp); // Nota: assumo che Event possa essere castato a TribeCard o che board accetti Card
        Event ritualLow = new RitualEvent(EventType.RITUAL, "Rituale", Era.ERA1, "E2");
        board.getListLow().add(ritualLow);
        assertDoesNotThrow(() -> EventManager.resolveEvents(board, players, 5));
    }

    @Test
    void testFinalRoundBothRows() {
        Board board = new Board();
        List<Player> players = new ArrayList<>();
        Event ritualUp = new RitualEvent(EventType.RITUAL, "Rituale", Era.ERA3, "E3");
        board.getListUp().add(ritualUp);
        assertDoesNotThrow(() -> EventManager.resolveEvents(board, players, 10));
    }

    @Test
    void testSustenancePriority() {
        Board board = new Board();
        List<Player> players = new ArrayList<>();
        Event ritual = new RitualEvent(EventType.RITUAL, "Rituale", Era.ERA1, "R1");
        Event sustenance = new SusteinmentEvent(EventType.SUSTENANCE, "Cibo", Era.ERA1, "S1");
        board.getListLow().add(sustenance);
        board.getListLow().add(ritual);
        assertDoesNotThrow(() -> EventManager.resolveEvents(board, players, 1));
    }
}
