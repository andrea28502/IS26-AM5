package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PlayerTest {

    @Test
    public void penaltyPointsForNotEnoughFood(){
        Player player1 = new Player("P1", PlayerColor.YELLOW);
        player1.modifyFood(-1,2);

        assertEquals(-2, player1.getPoint(), "Il punteggio dovrebbe essere negativo");
    }
}
