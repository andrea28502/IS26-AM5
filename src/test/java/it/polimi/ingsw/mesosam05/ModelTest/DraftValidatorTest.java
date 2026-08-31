package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.GameErrorCode;
import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.common.exceptions.GameRuleException;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.board.OfferTile;
import it.polimi.ingsw.mesosam05.server.model.card.CardFactory;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.card.character.CharacterCard;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import it.polimi.ingsw.mesosam05.server.model.services.DraftValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DraftValidatorTest {
    private Board board;
    private Player player;
    private OfferTile tile;

    @BeforeEach
    void setUp() {
        board = new Board();
        player = new Player("TestPlayer", PlayerColor.YELLOW);
        tile = new OfferTile('A', 0, 1, 1, 2);
        tile.setTotemOwner(player);
        board.getOfferTrack().add(tile);
    }

    @Test
    void testValidatePhase() {
        assertDoesNotThrow(() -> DraftValidator.validateAndGetActiveTile(board, player, 2));
        GameRuleException ex = assertThrows(GameRuleException.class, () ->
                DraftValidator.validateAndGetActiveTile(board, player, 1));
        assertEquals(GameErrorCode.PHASE_NOT_VALID, ex.getErrorCode());
    }

    @Test
    void testTooManyPicks() {
        List<Integer> upperPicks = List.of(1, 2);
        List<Integer> lowerPicks = List.of(1);
        GameRuleException ex = assertThrows(GameRuleException.class, () ->
                DraftValidator.validateDraftPicks(board, player, tile, upperPicks, lowerPicks, null));
        assertEquals(GameErrorCode.TOO_MANY_CARDS, ex.getErrorCode());
    }

    @Test
    void testDuplicatePicks() {
        OfferTile specialTile = new OfferTile('Z', 0, 2, 1, 2);
        specialTile.setTotemOwner(player);
        List<Integer> upperPicks = List.of(1, 1);
        List<Integer> lowerPicks = new ArrayList<>();
        GameRuleException ex = assertThrows(GameRuleException.class, () ->
                DraftValidator.validateDraftPicks(board, player, specialTile, upperPicks, lowerPicks, null));
        assertEquals(GameErrorCode.DUPLICATE_PICK, ex.getErrorCode());
    }

    @Test
    void testBuildingAffordability() {
        Building expensiveBuilding = CardFactory.createBuilding(Era.ERA1, 5, 10, "B1", "99");
        board.getListBuildingsUpper().add(expensiveBuilding);
        player.modifyFood(-player.getFood(), 0);
        List<Integer> upperPicks = new ArrayList<>();
        List<Integer> lowerPicks = new ArrayList<>();
        List<Integer> buildingPicks = List.of(1);
        GameRuleException ex = assertThrows(GameRuleException.class, () ->
                DraftValidator.validateDraftPicks(board, player, tile, upperPicks, lowerPicks, buildingPicks));
        assertEquals(GameErrorCode.NOT_ENOUGH_FOOD, ex.getErrorCode());
    }

    //@Test
    void testSpecialBuilding14() {
        Building b14 = CardFactory.createBuilding(Era.ERA1, 2, 2, "14", "14");
        player.getTribe().addCardToTribe(b14, player);
        CharacterCard c1 = CardFactory.createCharacter(Era.ERA1, new ArrayList<>(), 2, CharacterType.HUNTER, 0, 0, "C1");
        CharacterCard c2 = CardFactory.createCharacter(Era.ERA1, new ArrayList<>(), 2, CharacterType.SHAMAN, 0, 0, "C2");
        board.getListUp().add(c1);
        board.getListUp().add(c2);
        List<Integer> upperPicks = List.of(1, 2);
        List<Integer> lowerPicks = new ArrayList<>();
        CharacterCard c3 = CardFactory.createCharacter(Era.ERA1, new ArrayList<>(), 2, CharacterType.GATHERER, 0, 0, "C3");
        board.getListLow().add(c3);
        lowerPicks.add(1);
        assertDoesNotThrow(() ->
                DraftValidator.validateDraftPicks(board, player, tile, upperPicks, lowerPicks, null)
        );
    }

}
