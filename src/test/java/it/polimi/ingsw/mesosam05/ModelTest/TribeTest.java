package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.IconType;
import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.server.model.card.CardFactory;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import it.polimi.ingsw.mesosam05.server.model.services.ScoreManager;
import it.polimi.ingsw.mesosam05.server.model.player.Tribe;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TribeTest {

    @Test
    public void testPointsForBuilders(){
        Player p = new Player("P1", PlayerColor.YELLOW);
        int k = 2;
        int number = 5;
        Tribe tribe = newXCards(CharacterType.BUILDER, number, p, k);

        assertEquals(k * number, ScoreManager.calculateBuilderPoints(tribe));
    }

    @Test
    public void testBuildingDiscount() {
        Tribe tribe = new Tribe();
        Player p = new Player("P1", PlayerColor.YELLOW);
        tribe.addCardToTribe(CardFactory.createCharacter(Era.ERA1, List.of(), 1, CharacterType.BUILDER, 5, 2, "0"), p);
        tribe.addCardToTribe(CardFactory.createCharacter(Era.ERA1, List.of(), 1, CharacterType.BUILDER, 3, 1, "0"), p);

        assertEquals(3, tribe.discountOfBuildings());
    }

    @Test
    public void testHunterFoodGain(){
        Player p = new Player("P1", PlayerColor.YELLOW);
        Tribe tribe = p.getTribe();
        tribe.addCardToTribe(CardFactory.createCharacter(Era.ERA1, List.of(), 1, CharacterType.HUNTER, 0, 0, "0"), p);
        assertEquals(0, p.getFood());

        tribe.addCardToTribe(CardFactory.createCharacter(Era.ERA1, List.of(IconType.HUNTERICON), 1, CharacterType.HUNTER, 0, 0, "0"), p);
        assertEquals(2, p.getFood());
    }

    @Test
    public void testShamanIconCounting() {
        Tribe tribe = new Tribe();
        Player p = new Player("P1", PlayerColor.YELLOW);

        tribe.addCardToTribe(CardFactory.createCharacter(Era.ERA1, List.of(IconType.SHAMANICON, IconType.SHAMANICON), 1, CharacterType.SHAMAN, 0, 0, "0"), p);
        assertEquals(2, tribe.numberOfIcon(IconType.SHAMANICON));
    }

    private Tribe newXCards(CharacterType type, int number, Player p, int k){
        for (int i = 0; i < number; i++) {
            p.getTribe().addCardToTribe(CardFactory.createCharacter(Era.ERA1, List.of(), 1, type, k, 0, "0"), p);
        }
        return p.getTribe();
    }
}