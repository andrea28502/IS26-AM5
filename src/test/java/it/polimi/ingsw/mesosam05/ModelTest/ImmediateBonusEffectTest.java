package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.server.model.card.building.ImmediateBonusEffect;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ImmediateBonusEffectTest {

    @Test
    public void testEffect4NewPair() {
        Player player = new Player("Test4", PlayerColor.YELLOW);
        ImmediateBonusEffect effect = new ImmediateBonusEffect("4");
        assertDoesNotThrow(() -> effect.onAction("NEW_PAIR", player, null));
        assertDoesNotThrow(() -> effect.onAction("WRONG_ACTION", player, null));
    }

    @Test
    public void testEffect5NewSet() {
        Player player = new Player("Test5", PlayerColor.RED);
        ImmediateBonusEffect effect = new ImmediateBonusEffect("5");
        assertDoesNotThrow(() -> effect.onAction("NEW_SET", player, null));
    }

    @Test
    public void testEffect6TotemReturn() {
        Player player = new Player("Test6", PlayerColor.BLUE);
        ImmediateBonusEffect effect = new ImmediateBonusEffect("6");
        assertDoesNotThrow(() -> effect.onAction("TOTEM_RETURN", player, null));
    }

    @Test
    public void testInvalidEffectId() {
        Player player = new Player("TestNone", PlayerColor.RED);
        ImmediateBonusEffect effect = new ImmediateBonusEffect("99");
        assertDoesNotThrow(() -> effect.onAction("NEW_PAIR", player, null));
    }
}
