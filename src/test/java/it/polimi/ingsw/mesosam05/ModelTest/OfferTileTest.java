package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.card.Card;
import it.polimi.ingsw.mesosam05.server.model.board.OfferTile;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

public class OfferTileTest {
    private Player player;
    private OfferTile tile;
    private Board board;

    @BeforeEach
    void setUp() {
        player = new Player("TestPlayer", PlayerColor.RED);

        tile = new OfferTile('A', 2, 1, 1, 2);

        board = null;
    }

    @Test
    void testResolveActionSuccess() {
        tile.setTotemOwner(player);
        int initialFood = player.getFood();

        List<Card> cards = tile.resolveAction(player, board);

        assertEquals(initialFood + 2, player.getFood(), "Il cibo dovrebbe aumentare di 2");
        assertNotNull(cards, "La lista delle carte non dev'essere vuota");
    }

    @Test
    void testResolveActionWrongOwner() {

        Player intruder = new Player("Intruder", PlayerColor.BLUE);
        tile.setTotemOwner(player);

        List<Card> cards = tile.resolveAction(intruder, board);


        assertEquals(0, intruder.getFood(), "Il cibo dell'intruso non deve cambiare");
        assertTrue(cards.isEmpty(), "La lista restituita deve essere vuota se il proprietario è errato");
    }

    @Test
    void testFoodPenalty() {

        tile = new OfferTile('Z', -1, 0, 0, 2);
        tile.setTotemOwner(player);


        int initialPoints = player.getPoint();
        tile.resolveAction(player, board);

        assertEquals(0, player.getFood(), "Il cibo non può essere negativo");
        assertEquals(initialPoints - 2, player.getPoint(), "Il giocatore deve aver perso 2 PP per penalità");
    }
}