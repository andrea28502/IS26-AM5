package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import it.polimi.ingsw.mesosam05.server.model.player.Tribe;
import it.polimi.ingsw.mesosam05.server.model.services.ScoreManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ScoreManagerTest {
    private Tribe tribe;
    private Player p1;
    private Player p2;

    @BeforeEach
    void setUp() {
        p1 = new Player("Alpha", PlayerColor.RED);
        p2 = new Player("Beta", PlayerColor.BLUE);
        tribe = p1.getTribe();
    }

    @Test
    void testWinnersRankingAndTieBreak() {
        p1.modifyFood(-p1.getFood(), 0);
        p1.modifyFood(5, 0);
        p2.modifyFood(-p2.getFood(), 0);
        p2.modifyFood(10, 0);
        List<Player> players = new ArrayList<>(List.of(p1, p2));
        List<Player> winners = ScoreManager.calculateWinners(players);
        assertEquals("Beta", winners.get(0).getName());
        assertTrue(winners.get(0).getFood() > winners.get(1).getFood());
    }

    @Test
    void testBuildingPoints() {
        Building b1 = createBuilding("BUILD_01", 3);
        tribe.getBuildings().add(b1);
        assertEquals(3, ScoreManager.calculateBuildingPoints(tribe));
    }

    private Building createBuilding(String id, int pp) {
        return new Building(0, pp, null, Era.ERA1, "TestBuilding", id);
    }
}