package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.server.model.player.Tribe;
import it.polimi.ingsw.mesosam05.server.model.card.building.EndGameScoringEffect; // IMPORT FONDAMENTALE
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class EndGameScoringEffectTest {
    @Test
    void testScoringLogic() {
        Tribe tribe = new Tribe();
        EndGameScoringEffect effect16 = new EndGameScoringEffect("16", null, 0);
        assertEquals(25, effect16.getEndGamePoints(tribe));
        EndGameScoringEffect effect7 = new EndGameScoringEffect("7", null, 0);
        assertEquals(0, effect7.getEndGamePoints(tribe));
        EndGameScoringEffect effectTarget = new EndGameScoringEffect("15", CharacterType.BUILDER, 4);
        assertEquals(0, effectTarget.getEndGamePoints(tribe));
    }

    @Test
    void testNullTarget() {
        Tribe tribe = new Tribe();
        EndGameScoringEffect effectNull = new EndGameScoringEffect("99", null, 0);
        assertEquals(0, effectNull.getEndGamePoints(tribe));
    }
}
