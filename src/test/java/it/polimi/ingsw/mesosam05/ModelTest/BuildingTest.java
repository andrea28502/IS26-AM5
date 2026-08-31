package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.*;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.card.CardFactory;
import it.polimi.ingsw.mesosam05.server.model.card.character.CharacterCard;
import it.polimi.ingsw.mesosam05.server.model.card.event.SusteinmentEvent;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import it.polimi.ingsw.mesosam05.server.model.services.ScoreManager;
import it.polimi.ingsw.mesosam05.server.model.player.Tribe;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BuildingTest {

    private Player player;
    private Tribe tribe;

    @BeforeEach
    public void setUp() {
        player = new Player("TestPlayer", PlayerColor.RED);
        tribe = player.getTribe();
    }

    @Test
    void testImmediateBonusBuilding6() {
        // Edificio 6: 1 cibo ogni volta che il totem rientra [cite: 315]
        Building b6 = CardFactory.createBuilding(Era.ERA1, 0, 0, "6", "6");
        tribe.addCardToTribe(b6, player);

        // Simuliamo il ritorno del totem che innesca l'azione "TOTEM_RETURN" [cite: 128, 392]
        b6.getEffect().onAction("TOTEM_RETURN", player, null);

        assertEquals(1, player.getFood(), "L'edificio 6 deve fornire 1 cibo al ritorno del totem");
    }

    @Test
    void testEventModifierBuilding1() {
        // Edificio 1: I Raccoglitori non costano cibo durante il Sostentamento [cite: 310, 469]
        // Nota: Nel tuo codice, l'edificio fornisce cibo pari al numero di target durante l'evento
        Building b1 = CardFactory.createBuilding(Era.ERA1, 0, 0, "1", "1");
        tribe.addCardToTribe(b1, player);

        // Aggiungiamo 2 Raccoglitori
        CharacterCard g1 = CardFactory.createCharacter(Era.ERA1, new ArrayList<>(), 1, CharacterType.GATHERER, 0, 0,"0");
        CharacterCard g2 = CardFactory.createCharacter(Era.ERA1, new ArrayList<>(), 1, CharacterType.GATHERER, 0, 0,"0");
        tribe.addCardToTribe(g1, player);
        tribe.addCardToTribe(g2, player);

        SusteinmentEvent event = new SusteinmentEvent(EventType.SUSTENANCE, "Sostentamento", Era.ERA1, "E1");

        // L'evento chiama onEvent su tutti gli edifici [cite: 467]
        b1.getEffect().onEvent(event, player, 1);

        assertEquals(2, player.getFood(), "L'edificio 1 deve fornire cibo extra per ogni Raccoglitore durante il Sostentamento");
    }

    @Test
    void testEndGameScoringBuilding15() {
        // Edificio 15: 4 punti extra per ogni Costruttore a fine partita [cite: 324, 376]
        Building b15 = CardFactory.createBuilding(Era.ERA3, 0, 0, "15", "15");
        tribe.addCardToTribe(b15, player);

        // Aggiungiamo 2 Costruttori
        tribe.addCardToTribe(CardFactory.createCharacter(Era.ERA1, new ArrayList<>(), 1, CharacterType.BUILDER, 0, 0,"0"), player);
        tribe.addCardToTribe(CardFactory.createCharacter(Era.ERA1, new ArrayList<>(), 1, CharacterType.BUILDER, 0, 0,"0"), player);

        // Calcoliamo i punti tramite lo ScoreManager [cite: 195]
        int points = ScoreManager.calculateBuildingPoints(tribe);

        assertEquals(8, points, "L'edificio 15 deve dare 4 punti per ognuno dei 2 costruttori (totale 8)");
    }

    @Test
    void testStaticIconBuilding8() {
        // Edificio 8: Fornisce 3 icone Sciamano permanenti [cite: 317, 395]
        Building b8 = CardFactory.createBuilding(Era.ERA2, 0, 0, "8", "8");
        tribe.addCardToTribe(b8, player);

        int shamanIcons = tribe.numberOfIcon(IconType.SHAMANICON);

        assertEquals(3, shamanIcons, "L'edificio 8 deve aggiungere 3 icone sciamano al conteggio della tribù");
    }
}
