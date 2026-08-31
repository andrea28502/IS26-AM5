package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.EventType;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.card.CardFactory;
import it.polimi.ingsw.mesosam05.server.model.card.TribeCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BoardTest {
    private Board board;

    @BeforeEach
    public void setUp() {
        board = new Board();

        // Riempimento ListUp (Carte Base)
        List<TribeCard> tribeCards = new ArrayList<>();
        for(int i = 0; i < 5; i++) {
            // Sostituito ARTIST (Avanzato) con GATHERER (Base)
            tribeCards.add(CardFactory.createCharacter(Era.ERA1, List.of(), 1, CharacterType.GATHERER, 0, 0, "0"));
        }
        tribeCards.add(CardFactory.createEvent(Era.ERA1, EventType.HUNTING, "0"));
        // Sostituito PAINTING (Avanzato) con RITUAL (Base)
        tribeCards.add(CardFactory.createEvent(Era.ERA1, EventType.RITUAL, "0"));

        board.setListUp(tribeCards);

        // Riempimento ListLow (Carte Base)
        List<TribeCard> tribeCardsLow = new ArrayList<>();
        for(int i = 0; i < 3; i++) {
            // Sostituito ARTIST (Avanzato) con GATHERER (Base)
            tribeCardsLow.add(CardFactory.createCharacter(Era.ERA1, List.of(), 1, CharacterType.GATHERER, 0, 0, "0"));
        }
        tribeCardsLow.add(CardFactory.createEvent(Era.ERA1, EventType.RITUAL, "0"));
        tribeCardsLow.add(CardFactory.createEvent(Era.ERA1, EventType.SUSTENANCE, "0"));

        board.setListLow(tribeCardsLow);
    }

    @Test
    public void testPickTribeCardActionWithNoError(){
        assertEquals(7, board.getListUp().size(), "ListUp before picking a card");
        assertEquals(5, board.getListLow().size(), "ListLow before picking a card");

        List<Integer> position = new ArrayList<>();
        position.add(1);
        position.add(-1);
        board.pickTribeCard(position);

        assertEquals(6, board.getListUp().size(), "ListUp after picking a card");
        assertEquals(4, board.getListLow().size(), "ListLow after picking a card");
    }

    @Test
    public void testPickTribeCardActionWithError(){
        assertEquals(7, board.getListUp().size(), "ListUp before picking a card");
        assertEquals(5, board.getListLow().size(), "ListLow before picking a card");

        List<Integer> position = new ArrayList<>();
        position.add(8);
        assertThrows(IllegalArgumentException.class, () -> board.pickTribeCard(position), "Event not pickable");

        position.clear();
        position.add(-9);
        assertThrows(IllegalArgumentException.class, () -> board.pickTribeCard(position), "Out of bound up");

        position.clear();
        position.add(10);
        assertThrows(IllegalArgumentException.class, () -> board.pickTribeCard(position), "Out of bound down");

        position.clear();
        assertEquals(7, board.getListUp().size(), "ListUp after picking a card");
        assertEquals(5, board.getListLow().size(), "ListLow after picking a card");

        position.add(1);
        board.pickTribeCard(position);

        assertEquals(6, board.getListUp().size(), "ListUp after picking a card");
        assertEquals(5, board.getListLow().size(), "ListLow after picking a card");
    }
}