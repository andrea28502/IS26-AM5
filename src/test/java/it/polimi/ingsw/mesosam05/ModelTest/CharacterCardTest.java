package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.IconType;
import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.card.character.CharacterCard;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CharacterCardTest {

    @Test
    void testFullConstructorAndGetters() {
        List<IconType> icons = List.of(IconType.SHAMANICON, IconType.HUNTERICON);
        CharacterCard card = new CharacterCard(
                Era.ERA1, "C1", icons, 2, "Cacciatore",
                true, 5, CharacterType.HUNTER, 1
        );
        assertEquals(CharacterType.HUNTER, card.getCharacterType());
        assertTrue(card.getIcons().contains(IconType.SHAMANICON));
        assertTrue(card.getIcons().contains(IconType.HUNTERICON));
        assertEquals("Character", card.showTypeOfCard());
    }

    @Test
    void testGetAcquiredBy() {
        Player player = new Player("Tester", PlayerColor.YELLOW);
        Board board = new Board();
        // Sostituito INVENTOR (avanzato) con HUNTER (base)
        CharacterCard card = new CharacterCard(
                Era.ERA1, "C1", new ArrayList<>(), 1, "Test",
                true, 0, CharacterType.HUNTER, 0
        );
        card.getAcquiredBy(player, board);
        assertTrue(player.getTribe().showAllCards().contains(card));
        assertEquals(1, player.getTribe().numberOfCharacter(CharacterType.HUNTER));
        assertTrue(player.getTribe().obtainCharacter(CharacterType.HUNTER).contains(card));
    }
}