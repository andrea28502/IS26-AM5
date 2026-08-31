package it.polimi.ingsw.mesosam05.ControllerTest;

import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.common.exceptions.GameRuleException;
import it.polimi.ingsw.mesosam05.server.controller.GameController;
import it.polimi.ingsw.mesosam05.server.model.GameModel;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameControllerTest {
    private GameModel model;
    private GameController controller;
    private List<Player> players;

    @BeforeEach
    public void setUp() {
        players = new ArrayList<>();
        Player p1 = new Player("Player1", PlayerColor.RED);
        Player p2 = new Player("Player2", PlayerColor.BLUE);
        players.add(p1);
        players.add(p2);

        model = new GameModel();
        controller = new GameController(model);

        controller.addPlayerToGame(p1);
        controller.addPlayerToGame(p2);
    }

    @Test
    void testInitialization() {
        assertDoesNotThrow(() -> controller.handleStartRequest());

        // VERIFICA CRITICA: La board deve avere tessere disponibili
        assertNotNull(model.getBoard().getOfferTrack());
        assertFalse(model.getBoard().getOfferTrack().isEmpty(), "La board deve essere popolata con le tessere dopo lo start!");

        assertEquals("Player1", model.getCurrentPlayer().getName());
        assertEquals(1, controller.getPhase());
    }

    @Test
    void testNextPhase() {
        assertDoesNotThrow(() -> controller.handleStartRequest());
        assertEquals(1, controller.getPhase());

        assertDoesNotThrow(() -> controller.resolveTotemPlacement("Player1", 1));
        assertDoesNotThrow(() -> controller.resolveTotemPlacement("Player2", 2));

        if (controller.getPhase() == 1) {
            controller.nextPhase();
        }

        assertEquals(2, controller.getPhase());
    }

    @Test
    void testResolveTotemPlacementSuccess() {
        assertDoesNotThrow(() -> controller.handleStartRequest());

        assertDoesNotThrow(() -> controller.resolveTotemPlacement("Player1", 1));
        assertEquals("Player1", model.getBoard().getOfferTrack().get(0).getTotemOwner().getName());
        assertEquals("Player2", model.getCurrentPlayer().getName());
    }

    @Test
    void testResolveTotemPlacementIllegalTurn() {
        assertDoesNotThrow(() -> controller.handleStartRequest());

        assertThrows(GameRuleException.class, () -> {
            controller.resolveTotemPlacement("Player2", 0);
        });

        assertNull(model.getBoard().getOfferTrack().get(0).getTotemOwner());
    }

    //@Test
    void testResolveTileDraft() {
            assertDoesNotThrow(() -> controller.handleStartRequest());

            assertDoesNotThrow(() -> controller.resolveTotemPlacement("Player1", 1));
            assertDoesNotThrow(() -> controller.resolveTotemPlacement("Player2", 2));

            assertEquals(2, controller.getPhase());

            var tileP1 = model.getBoard().getOfferTrack().get(0);
            int requiredUpper = tileP1.getCardsFromUpperRow();
            int requiredLower = tileP1.getCardsFromLowerRow();

            List<Integer> upper = new ArrayList<>();
            for(int i = 0; i < requiredUpper; i++) upper.add(i);

            List<Integer> lower = new ArrayList<>();
            for(int i = 0; i < requiredLower; i++) lower.add(i);

            List<Integer> buildings = new ArrayList<>();

            assertDoesNotThrow(() -> controller.resolveTileDraft("Player1", upper, lower, buildings));
    }

    @Test
    void testPlayerNotFound() {
        assertDoesNotThrow(() -> controller.handleStartRequest());

        assertThrows(GameRuleException.class, () -> {
            controller.resolveTotemPlacement("Ghost", 0);
        });
    }

    @Test
    void testHandleStartRequestWithTooFewPlayers() {
        GameModel emptyModel = new GameModel();
        GameController emptyController = new GameController(emptyModel);
        emptyController.addPlayerToGame(new Player("Solo", PlayerColor.RED));

        assertThrows(GameRuleException.class, () -> {
            emptyController.handleStartRequest();
        });
    }



    @Test
    void testCalculateFinalScoreAndEnd() {
        assertDoesNotThrow(() -> controller.handleStartRequest());
        assertDoesNotThrow(() -> controller.calculateFinalScore());
        assertDoesNotThrow(() -> controller.endGame());
    }
}