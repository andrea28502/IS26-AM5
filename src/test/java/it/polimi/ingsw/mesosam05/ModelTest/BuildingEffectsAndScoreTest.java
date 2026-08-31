package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.IconType;
import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.server.model.card.CardFactory;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.card.character.CharacterCard;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import it.polimi.ingsw.mesosam05.server.model.services.ScoreManager;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BuildingEffectsAndScoreTest {

    @Test
    void testBuildingEffectDescriptionsAndBonuses() {
        // Copre i rami dello switch nel metodo getDescription() di BuildingEffect
        Building b1 = CardFactory.createBuilding(Era.ERA1, 2, 1, "b1", "1");
        Building b12 = CardFactory.createBuilding(Era.ERA2, 4, 3, "b12", "12");
        Building b16 = CardFactory.createBuilding(Era.ERA3, 0, 5, "b16", "16");
        Building unknown = CardFactory.createBuilding(Era.ERA1, 0, 0, "b99", "999");

        assertNotNull(b1.getEffect().getDescription());
        assertNotNull(b12.getEffect().getDescription());
        assertNotNull(b16.getEffect().getDescription());
        assertEquals("Effetto non trovato.", unknown.getEffect().getDescription());
    }

    @Test
    void testScoreManagerWithBuildingMultipliers() {
        Player player = new Player("BuilderKing", PlayerColor.PURPLE);
        player.modifyFood(10, 0);

        // Aggiungiamo un edificio di Era II con effetto ID "12" (Raddoppia i punti dei Costruttori)
        Building buildingDoubleBuilders = CardFactory.createBuilding(Era.ERA2, 5, 2, "12", "12");

        // Aggiungiamo un edificio di Era III con effetto ID "16" (Fornisce 25 punti fissi)
        Building buildingFlatPoints = CardFactory.createBuilding(Era.ERA3, 0, 4, "b16", "16");

        // Aggiungiamo un Costruttore con 3 punti prestigio
        CharacterCard builder = CardFactory.createCharacter(
                Era.ERA1, List.of(IconType.NONE), 2, CharacterType.BUILDER, 3, 1, "c1"
        );

        player.getTribe().addCardToTribe(buildingDoubleBuilders, player);
        player.getTribe().addCardToTribe(buildingFlatPoints, player);
        player.getTribe().addCardToTribe(builder, player);

        // Calcolo Punti Costruttori: 3 punti * 2 (grazie all'edificio 12) = 6 punti
        int builderPoints = ScoreManager.calculateBuilderPoints(player.getTribe());
        assertEquals(6, builderPoints, "I punti dei costruttori devono essere raddoppiati dall'edificio 12");

        // Calcolo Punti Edifici: 5 (base b12) + 0 (effetto 12) + 0 (base b16) + 25 (effetto flat 16) = 30 punti
        int buildingPoints = ScoreManager.calculateBuildingPoints(player.getTribe());
        assertEquals(30, buildingPoints, "Il calcolo dei punti edificio con bonus ed effetti deve essere corretto");

        // Calcolo Finale Totale
        int finalScore = ScoreManager.calculateFinalPoints(player);
        assertTrue(finalScore > 0, "Il punteggio finale complessivo deve essere calcolato correttamente");
    }
}