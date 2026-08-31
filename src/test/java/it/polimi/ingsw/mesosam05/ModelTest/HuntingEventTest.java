package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.EventType;
import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.server.model.card.event.HuntingEvent;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import org.junit.jupiter.api.Test;

import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class HuntingEventTest {
    @Test
    void testHuntingExecution() {
        Player player = new Player("HunterTest", PlayerColor.RED);
        List<Player> players = List.of(player);
        HuntingEvent huntingEvent = new HuntingEvent(EventType.HUNTING, "Caccia Grossa", Era.ERA1, "H1");
        assertDoesNotThrow(() -> huntingEvent.onRoundEnd(players));
    }

    @Test
    void testHuntingWithEmptyPlayerList() {
        HuntingEvent huntingEvent = new HuntingEvent(EventType.HUNTING, "Caccia", Era.ERA1, "H1");
        assertDoesNotThrow(() -> huntingEvent.onRoundEnd(List.of()));
    }
}
