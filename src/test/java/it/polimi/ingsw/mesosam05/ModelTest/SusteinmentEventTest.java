package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.EventType;
import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.server.model.card.event.SusteinmentEvent;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import org.junit.jupiter.api.Test;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class SusteinmentEventTest {
    @Test
    void testSufficientFood() {
        Player player = new Player("RichPlayer", PlayerColor.YELLOW);
        player.modifyFood(10, 0); // Iniziamo con 10 unità di cibo
        SusteinmentEvent event = new SusteinmentEvent(EventType.SUSTENANCE, "Sostentamento", Era.ERA1, "S1");
        assertDoesNotThrow(() -> event.onRoundEnd(List.of(player)));
    }

    @Test
    void testStarvationPenalty() {
        Player player = new Player("PoorPlayer", PlayerColor.RED);
        player.modifyFood(0, 0); // 0 cibo
        SusteinmentEvent event = new SusteinmentEvent(EventType.SUSTENANCE, "Sostentamento", Era.ERA1, "S1");
        assertDoesNotThrow(() -> event.onRoundEnd(List.of(player)));
    }

    @Test
    void testGatherersReduction() {
        Player player = new Player("Farmer", PlayerColor.YELLOW);
        player.modifyFood(0, 0);
        SusteinmentEvent event = new SusteinmentEvent(EventType.SUSTENANCE, "Sostentamento", Era.ERA1, "S1");
        assertDoesNotThrow(() -> event.onRoundEnd(List.of(player)));
    }
}
