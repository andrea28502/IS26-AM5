package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.server.model.card.building.BuildingEffect;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BuldingEffectTest {

    @Test
    void testGetDescriptionValidId () {
        BuildingEffect e1 = new BuildingEffect("1");
        assertEquals("Sconto di 1 Cibo per ogni Raccoglitore durante il Sostentamento.", e1.getDescription());

        BuildingEffect e10 = new BuildingEffect("10");
        assertEquals("Raddoppia i PP ottenuti o persi durante il Rituale Sciamanico.", e10.getDescription());

        // NOTA: Rimossa la verifica dell'ID 21 (Inventore) in quanto appartenente alle regole avanzate
    }

    @Test
    void testGetDescriptionEdgeCases() {
        BuildingEffect nullIdEffect = new BuildingEffect(null);
        assertEquals("", nullIdEffect.getDescription());

        BuildingEffect invalidIdEffect = new BuildingEffect("999");
        assertEquals("Effetto non trovato.", invalidIdEffect.getDescription());
    }

    @Test
    void testDefaultMethods(){
        BuildingEffect effect = new BuildingEffect("1");
        assertEquals(0, effect.getEndGamePoints(null));
        assertEquals(0, effect.getIconBonus(null));
    }

    @Test
    void testMethodsExe() {
        BuildingEffect effect = new BuildingEffect("1");
        assertDoesNotThrow(() -> effect.onEvent(null, null, 1));
        assertDoesNotThrow(() -> effect.onAction("TEST_ACTION", null, null));
    }
}