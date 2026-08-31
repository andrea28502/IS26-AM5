package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.server.model.services.Deck;
import it.polimi.ingsw.mesosam05.server.model.card.TribeCard;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DeckTest {

    @Test
    void testBuildDeckForTwoPlayersWithEvents() {
        int numPlayers = 2;
        int expectedCards = 38;

        Deck deck = new Deck();
        List<TribeCard> result = deck.buildDeck(numPlayers).getCards();

        assertEquals(expectedCards, result.size(), "Il mazzo per 2 giocatori dovrebbe avere " + expectedCards + " carte");
    }

    @Test
    void testBuildDeckForTwoPlayersWithDetails() {
        int numPlayers = 2;
        Deck deck = new Deck();
        List<TribeCard> result = deck.buildDeck(numPlayers).getCards();

        long era1Count = result.stream().filter(c -> c.getEra() == 1).count();
        long era2Count = result.stream().filter(c -> c.getEra() == 2).count();
        long era3Count = result.stream().filter(c -> c.getEra() == 3).count();
        long eventsCount = result.stream().filter(c -> "Event".equals(c.showTypeOfCard())).count();

        System.out.println("--- DETTAGLIO MAZZO 2 GIOCATORI ---");
        System.out.println("Totale carte: " + result.size());
        System.out.println("Carte Era I: " + era1Count);
        System.out.println("Carte Era II: " + era2Count);
        System.out.println("Carte Era III: " + era3Count);
        System.out.println("Di cui Eventi: " + eventsCount);

        assertEquals(38, result.size());
    }


}