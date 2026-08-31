package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.card.CardFactory;
import it.polimi.ingsw.mesosam05.server.model.card.TribeCard;
import it.polimi.ingsw.mesosam05.server.model.GameModel;
import it.polimi.ingsw.mesosam05.server.model.board.OfferTile;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DraftingAndEconomyTest {

    private GameModel model;
    private Player p1;
    private OfferTile testTile;

    @BeforeEach
    public void setUp() {
        model = new GameModel();
        p1 = new Player("Player1", PlayerColor.RED);
        Player p2 = new Player("Player2", PlayerColor.BLUE);

        List<Player> players = new ArrayList<>();
        players.add(p1);
        players.add(p2);

        // Inizializza il gioco (assegna automaticamente 2 cibo a p1 come 1° giocatore)
        model.setUpGame(players);

        Board board = model.getBoard();

        testTile = new OfferTile('A', 0, 1, 1, 1);
        List<OfferTile> track = new ArrayList<>();
        track.add(testTile);
        board.setOfferTrack(track);

        testTile.setTotemOwner(p1);
        model.nextPhase();
    }

    @Test
    void testStandardBuildingPurchase() {
        p1.modifyFood(10, 0); // 2 iniziali + 10 = 12 cibo totale

        Building expensiveBuilding = CardFactory.createBuilding(Era.ERA1, 0, 5, "99", "0");
        model.getBoard().getListBuildingsUpper().add(expensiveBuilding);
        model.getBoard().getListBuildingsLower().add(expensiveBuilding);

        expensiveBuilding.getAcquiredBy(p1, model.getBoard());

        // 12 - 5 = 7 cibo rimanente
        assertEquals(7, p1.getFood(), "Il giocatore deve aver speso esattamente 5 cibo dai 12 totali");
        assertTrue(p1.getTribe().getBuildings().contains(expensiveBuilding), "L'edificio deve essere nella tribù");
    }

    @Test
    void testBuilderDiscountApplied() {
        p1.modifyFood(5, 0); // 2 iniziali + 5 = 7 cibo totale

        TribeCard builder = CardFactory.createCharacter(Era.ERA1, List.of(), 1, CharacterType.BUILDER, 0, -2, "0");
        p1.getTribe().addCardToTribe(builder, p1);

        Building building = CardFactory.createBuilding(Era.ERA1, 0, 5, "100", "0");
        building.getAcquiredBy(p1, model.getBoard());

        // Costo = 5 - 2 (sconto) = 3. Cibo residuo: 7 - 3 = 4.
        assertEquals(4, p1.getFood(), "Lo sconto del Costruttore deve essere applicato (7 - 3 = 4 cibo residuo)");
        assertTrue(p1.getTribe().getBuildings().contains(building));
    }

    @Test
    void testInsufficientFoodPurchaseBlocked() {
        p1.modifyFood(2, 0); // 2 iniziali + 2 = 4 cibo totale

        Building expensiveBuilding = CardFactory.createBuilding(Era.ERA1, 0, 5, "101", "0");
        expensiveBuilding.getAcquiredBy(p1, model.getBoard());

        // Avendo 4 cibo ed essendo il costo 5, l'acquisto fallisce e il cibo rimane invariato a 4
        assertEquals(4, p1.getFood(), "Il cibo non deve cambiare");
        assertFalse(p1.getTribe().getBuildings().contains(expensiveBuilding), "L'edificio NON deve essere stato aggiunto");
    }
}