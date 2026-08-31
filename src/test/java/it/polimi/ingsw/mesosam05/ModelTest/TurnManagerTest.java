package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.server.model.GameModel;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.board.OfferTile;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import it.polimi.ingsw.mesosam05.server.model.services.TurnManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TurnManagerTest {
    private TurnManager turnManager;
    private GameModel model;
    private Board board;
    private Player p1, p2;

    @BeforeEach
    void setUp() {
        model = new GameModel();
        p1 = new Player("A", PlayerColor.RED);
        p2 = new Player("B", PlayerColor.BLUE);

        List<Player> players = new ArrayList<>(List.of(p1, p2));

        // Inizializzazione standard del gioco che configura model, board e turnManager
        model.setUpGame(players);

        board = model.getBoard();
        turnManager = model.getTurnManager();
    }

    @Test
    void testInitialState() {
        assertEquals(1, turnManager.getRound());
        assertEquals(1, turnManager.getPhase());
        assertEquals(p1, turnManager.getCurrentPlayer());
    }

    @Test
    void testNextPlayerPhase1() {
        OfferTile tile = new OfferTile('A', 1, 1, 1, 1);
        tile.setTotemOwner(p1); // P1 ha messo un totem
        board.getOfferTrack().add(tile);
        turnManager.nextPlayer(board, model);
        assertEquals(p2, turnManager.getCurrentPlayer());
        turnManager.nextPlayer(board, model);
        assertEquals(2, turnManager.getPhase());
    }

    @Test
    void testPhase2SequenceBasedOnTotems() {
        turnManager.setPhase(2);
        OfferTile t1 = new OfferTile('A', 1, 1, 1, 1);
        OfferTile t2 = new OfferTile('B', 2, 1, 1, 1);
        t1.setTotemOwner(p2);
        t2.setTotemOwner(p1);

        board.getOfferTrack().add(t1);
        board.getOfferTrack().add(t2);

        turnManager.nextPlayer(board, model);
        assertEquals(p2, turnManager.getCurrentPlayer(), "In Fase 2 deve giocare chi ha il totem più a sinistra");
    }

    @Test
    void testNextRoundAndReordering() {
        turnManager.setPhase(2);
        board.getTurnOrderTile().add(p2);
        board.getTurnOrderTile().add(p1);
        turnManager.nextPhase(board, model);

        assertEquals(1, turnManager.getPhase());
        assertEquals(2, turnManager.getRound());

        assertEquals(p2, model.getPlayers().get(0), "L'ordine dei giocatori non è stato aggiornato correttamente");
        assertEquals(p2, turnManager.getCurrentPlayer(), "Il nuovo round deve iniziare con il nuovo primo giocatore");
    }

    @Test
    void testMaxRoundGameOver() {
        turnManager.setRound(10);
        turnManager.setPhase(2);
        assertDoesNotThrow(() -> turnManager.nextPhase(board, model));
    }
}