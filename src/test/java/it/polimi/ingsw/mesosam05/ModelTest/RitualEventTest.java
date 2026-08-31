package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.EventType;
import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.server.model.card.event.RitualEvent;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import org.junit.jupiter.api.Test;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class RitualEventTest {
    @Test
    void testRitualCalculations() {
        Player p1 = new Player("SciamanoTop", PlayerColor.YELLOW);
        Player p2 = new Player("SciamanoScarso", PlayerColor.RED);
        List<Player> players = List.of(p1, p2);
        RitualEvent ritual = new RitualEvent(EventType.RITUAL, "Rituale", Era.ERA1, "R1");
        assertDoesNotThrow(() -> ritual.onRoundEnd(players));
    }

    @Test
    void testBuildingModifiers() {
        Player p1 = new Player("TestEdifici", PlayerColor.BLUE);
        RitualEvent ritual = new RitualEvent(EventType.RITUAL, "Rituale", Era.ERA1, "R1");
        assertDoesNotThrow(() -> ritual.onRoundEnd(List.of(p1)));
    }
}
