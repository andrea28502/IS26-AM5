package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.EventType;
import it.polimi.ingsw.mesosam05.common.enumfile.IconType;
import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.server.model.card.CardFactory;
import it.polimi.ingsw.mesosam05.server.model.card.event.HuntingEvent;
import it.polimi.ingsw.mesosam05.server.model.card.event.RitualEvent;
import it.polimi.ingsw.mesosam05.server.model.card.event.SusteinmentEvent;
import it.polimi.ingsw.mesosam05.server.model.card.TribeCard;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class EventTest {

    private Player p1;
    private Player p2;
    private List<Player> players;

    @BeforeEach
    public void setUp() {
        p1 = new Player("Player1", PlayerColor.RED);
        p2 = new Player("Player2", PlayerColor.BLUE);
        players = new ArrayList<>();
        players.add(p1);
        players.add(p2);
    }

    @Test
    void testSusteinmentEventLogic() {
        // P1: Ha 2 personaggi in totale, 0 raccoglitori. Costo = 2. Cibo = 1.
        // Risultato atteso: Paga 1 cibo, gli manca 1 cibo -> perde punti in base all'Era (Era 1 = -1 punto).
        p1.modifyFood(1, 0);
        addDummyCharacter(p1, CharacterType.HUNTER, 2);

        // P2: Ha 4 personaggi in totale, di cui 1 Raccoglitore. Costo = 4 - (1*3) = 1. Cibo = 2.
        // Risultato atteso: Paga 1 cibo, gli avanza 1 cibo. Punti intatti.
        p2.modifyFood(2, 0);
        addDummyCharacter(p2, CharacterType.HUNTER, 3);
        addDummyCharacter(p2, CharacterType.GATHERER, 1);

        SusteinmentEvent event = new SusteinmentEvent(EventType.SUSTENANCE, "Sostentamento", Era.ERA1, "E1");
        event.onRoundEnd(players);

        assertEquals(0, p1.getFood(), "P1 deve aver esaurito il cibo");
        assertEquals(-1, p1.getPoint(), "P1 deve aver perso 1 punto per la fame");

        assertEquals(1, p2.getFood(), "P2 deve avere 1 cibo rimanente");
        assertEquals(0, p2.getPoint(), "P2 non deve aver perso punti");
    }

    @Test
    void testHuntingEventLogic() {
        // Era 3.
        // P1: Ha 2 Cacciatori. Prende cibo e punti in base alle regole di caccia.
        addDummyCharacter(p1, CharacterType.HUNTER, 2);

        HuntingEvent event = new HuntingEvent(EventType.HUNTING, "Caccia", Era.ERA3, "E3");
        event.onRoundEnd(players);

        // Verifica che l'evento di caccia sia andato a buon fine sui cacciatori base
        assertEquals(6, p1.getPoint(), "P1 deve aver ricevuto i punti dell'evento di caccia");
    }

    @Test
    void testRitualEventLogic() {
        // Era 1. Punti: +5 (Max) / -3 (Min)
        // P1: Ha 3 icone Sciamano.
        addDummyCharacterWithIcons(p1, CharacterType.SHAMAN, IconType.SHAMANICON, 3);

        // P2: Ha 1 icona Sciamano.
        addDummyCharacterWithIcons(p2, CharacterType.SHAMAN, IconType.SHAMANICON, 1);

        RitualEvent event = new RitualEvent(EventType.RITUAL, "Rituale", Era.ERA1, "E4");
        event.onRoundEnd(players);

        assertEquals(5, p1.getPoint(), "P1 è primo in maggioranza, deve prendere i punti massimi");
        assertEquals(-3, p2.getPoint(), "P2 è ultimo in maggioranza, deve subire la penalità");
    }

    private void addDummyCharacter(Player p, CharacterType type, int count) {
        for (int i = 0; i < count; i++) {
            TribeCard card = CardFactory.createCharacter(Era.ERA1, new ArrayList<>(), 1, type, 0, 0,"0");
            p.getTribe().addCardToTribe(card, p);
        }
    }

    private void addDummyCharacterWithIcons(Player p, CharacterType type, IconType icon, int count) {
        for (int i = 0; i < count; i++) {
            TribeCard card = CardFactory.createCharacter(Era.ERA1, List.of(icon), 1, type, 0, 0,"0");
            p.getTribe().addCardToTribe(card, p);
        }
    }
}