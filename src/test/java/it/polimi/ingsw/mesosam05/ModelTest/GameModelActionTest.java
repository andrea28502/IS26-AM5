package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.server.controller.GameController;
import it.polimi.ingsw.mesosam05.server.model.GameModel;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameModelActionTest {

    private GameModel gameModel;
    private GameController gameController;

    @BeforeEach
    void setUp() {
        gameModel = new GameModel();
        gameController = new GameController(gameModel);
    }

    @Test
    void testFullGameFlowAndTotemPlacement() {
        Player p1 = new Player("Alice", PlayerColor.RED);
        Player p2 = new Player("Bob", PlayerColor.BLUE);
        gameController.addPlayerToGame(p1);
        gameController.addPlayerToGame(p2);

        // Avvia la partita (attiva il model setUpGame e popola la board)
        gameController.handleStartRequest();

        assertNotNull(gameModel.getBoard(), "La board deve essere inizializzata");
        assertEquals(1, gameModel.getPhase(), "La fase iniziale deve essere 1 (Totem)");
        assertEquals(p1, gameModel.getCurrentPlayer(), "Alice deve essere il primo giocatore");

        // Alice piazza il totem sulla prima tessera offerta valida (indice 1)
        // Copre i rami di validazione della tessera e l'assegnazione del cibo
        assertDoesNotThrow(() -> {
            gameModel.placeTotem(p1, 1);
        });

        // Ora il turno passa a Bob (Fase 1)
        assertEquals(p2, gameModel.getCurrentPlayer(), "Il turno deve passare a Bob");

        assertDoesNotThrow(() -> {
            gameModel.placeTotem(p2, 2);
        });
    }

    @Test
    void testPrepareNextRoundAndEraTransition() {
        Player p1 = new Player("Alice", PlayerColor.RED);
        Player p2 = new Player("Bob", PlayerColor.BLUE);
        gameModel.setUpGame(List.of(p1, p2));

        // Forza la preparazione del round successivo per coprire i rami del deck e dello shift carte
        assertDoesNotThrow(() -> {
            gameModel.prepareNextRound();
        });

        assertNotNull(gameModel.getCurrentEra(), "L'era corrente deve essere valutabile");
    }
}
