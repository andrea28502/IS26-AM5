package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.*;
import it.polimi.ingsw.mesosam05.server.model.*;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.card.CardFactory;
import it.polimi.ingsw.mesosam05.server.model.card.TribeCard;
import it.polimi.ingsw.mesosam05.server.model.interfaces.ModelListener;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import it.polimi.ingsw.mesosam05.server.model.player.Tribe;
import it.polimi.ingsw.mesosam05.server.model.services.EventManager;
import org.junit.jupiter.api.Test;
import it.polimi.ingsw.mesosam05.common.exceptions.GameRuleException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameModelTest implements ModelListener {
    private String errorMessage;

    @Test
    void testSingleWinnerByPoints() {
        GameModel gameModel = new GameModel();
        gameModel = twoPlayerXYPointsXYFoods(5, 11, 6, 10);
        assertEquals(gameModel.getPlayers().get(1).getName(), gameModel.calculateFinalScore().getFirst().getName(), "Il vincitore deve essere Player2");
    }

    @Test
    void testSingleWinnerByFood() {
        GameModel gameModel = new GameModel();
        gameModel = twoPlayerXYPointsXYFoods(5, 10, 5, 5);
        assertEquals(gameModel.getPlayers().get(1).getName(), gameModel.calculateFinalScore().getFirst().getName(), "Il vincitore deve essere Player2");
    }

    @Test
    void testSingleWinnersByTie() {
        GameModel gameModel = new GameModel();
        gameModel = twoPlayerXYPointsXYFoods(10, 10, 5, 5);
        assertEquals(2, gameModel.calculateFinalScore().size(), "La lista deve contenere entrambi i giocatori");
    }

    private GameModel twoPlayerXYPointsXYFoods(int food1, int food2, int points1, int points2){
        GameModel gameModel = new GameModel();
        Player player1 = new Player("P1", PlayerColor.YELLOW);
        Player player2 = new Player("P2", PlayerColor.RED);

        List<Player> playerList = new ArrayList<>();
        playerList.add(player1);
        playerList.add(player2);

        gameModel.setPlayers(playerList);

        Tribe tribeP1 = player1.getTribe();
        Tribe tribeP2 = player2.getTribe();

        // Sostituito ARTIST (avanzato) con HUNTER (base) per simulare i punti
        for(int i = 0; i < points1; i++){
            tribeP1.addCardToTribe(CardFactory.createCharacter(Era.ERA1, List.of(), 1, CharacterType.HUNTER, 0, 0, "0"), player1);
        }

        for(int i = 0; i < points2; i++){
            tribeP2.addCardToTribe(CardFactory.createCharacter(Era.ERA1, List.of(), 1, CharacterType.HUNTER, 0, 0, "0"), player2);
        }

        player2.modifyFood(food2, 0);
        player1.modifyFood(food1, 0);

        return gameModel;
    }

    @Test
    void testSetUpGameNoErrors(){
        GameModel gameModel = new GameModel();
        Player p1 = new Player("P1", PlayerColor.YELLOW);
        Player p2 = new Player("P2", PlayerColor.RED);

        List<Player> playerList = new ArrayList<>();
        playerList.add(p1);
        playerList.add(p2);
        gameModel.setUpGame(playerList);

        assertEquals(29, gameModel.getDeck().getCards().size(), "Mazzo per due giocatori");
    }

    @Test
    void testSetUpGameWithErrors(){
        GameModel gameModel = new GameModel();
        Player p1 = new Player("P1", PlayerColor.YELLOW);

        List<Player> playerList = new ArrayList<>();
        playerList.add(p1);

        gameModel.addModelListener(this);
        Exception exception = assertThrows(GameRuleException.class, () -> {
            gameModel.setUpGame(playerList);
        });

        assertEquals(GameErrorCode.INVALID_PLAYER_COUNT, ((GameRuleException) exception).getErrorCode());
    }

    @Override
    public void onIllegalMove(String message){
        this.errorMessage = message;
    }
}