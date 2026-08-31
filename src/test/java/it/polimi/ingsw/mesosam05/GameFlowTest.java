package it.polimi.ingsw.mesosam05;

import it.polimi.ingsw.mesosam05.server.controller.GameController;
import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.server.model.card.Card;
import it.polimi.ingsw.mesosam05.server.model.card.TribeCard;
import it.polimi.ingsw.mesosam05.server.model.GameModel;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GameFlowTest {

    @Test
    public void gameFlowWithNoErrors(){
        GameModel gameModel = new GameModel();

        // Ridotto a 2 giocatori come da nuova configurazione del gioco
        Player p1 = new Player("P1", PlayerColor.BLUE);
        Player p2 = new Player("P2", PlayerColor.YELLOW);

        List<Player> players = new ArrayList<>();
        players.add(p1);
        players.add(p2);

        GameController gameController = new GameController(gameModel);

        gameController.addPlayerToGame(p1);
        gameController.addPlayerToGame(p2);
        gameController.handleStartRequest();

        // 38 è il totale delle carte del mazzo per 2 giocatori, sottraendo quelle pescate nel setup
        assertEquals(29, gameModel.getDeck().getCards().size(), "mazzo appena creato per "+players.size()+" giocatori");

        for (int i = 0; i < 10; i++) {
            for (Player p : players) {
                List<TribeCard> upper = gameModel.getBoard().getListUp();
                List<TribeCard> lower = gameModel.getBoard().getListLow();

                List<Integer> validIdxUp = new ArrayList<>();
                for (int j = 0; j < upper.size(); j++) {
                    if (upper.get(j).isPickable()) {
                        validIdxUp.add(j + 1);
                    }
                }

                List<Integer> validIdxDown = new ArrayList<>();
                for (int j = 0; j < lower.size(); j++) {
                    if (lower.get(j).isPickable()) {
                        validIdxDown.add(j + 1);
                    }
                }

                Integer idxUp = validIdxUp.isEmpty() ? null : validIdxUp.get(new Random().nextInt(validIdxUp.size()));
                Integer idxDown = validIdxDown.isEmpty() ? null : validIdxDown.get(new Random().nextInt(validIdxDown.size()));

                List<Card> drawnCards = new ArrayList<>();
                try {
                    List<Integer> commands = new ArrayList<>();
                    if (idxUp != null) commands.add(idxUp);
                    if (idxDown != null) commands.add(-idxDown);

                    drawnCards = gameModel.getBoard().pickTribeCard(commands);
                    for (Card card : drawnCards) {
                        p.getTribe().addCardToTribe(card, p);
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println("Salto pesca per " + p.getName() + " causa errore: " + e.getMessage());
                }
            }

            gameModel.nextPhase();
        }

        for (Player p : gameModel.calculateFinalScore())
            System.out.println("winner : "+p.getName());

        assertEquals(11, gameModel.getRound(), "gioco finito");
        assertEquals(0, gameModel.getDeck().getCards().size(), "mazzo vuoto");
    }
}