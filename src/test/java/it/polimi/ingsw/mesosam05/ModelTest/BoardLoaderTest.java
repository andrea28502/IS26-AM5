package it.polimi.ingsw.mesosam05.ModelTest;

import it.polimi.ingsw.mesosam05.common.exceptions.GameRuleException;
import it.polimi.ingsw.mesosam05.server.model.board.BoardLoader;
import it.polimi.ingsw.mesosam05.server.model.board.OfferBase;
import it.polimi.ingsw.mesosam05.server.model.board.OfferTile;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class BoardLoaderTest {

    @Test
    void testLoadOfferTrackForTwoPlayers() {
        List<OfferTile> track2 = BoardLoader.loadOfferTrack(2);

        assertNotNull(track2);
        assertFalse(track2.isEmpty(), "La track delle offerte non deve essere vuota");

        // Verifica che le tessere caricate siano compatibili con 2 giocatori
        for (OfferTile t : track2) {
            assertTrue(t.getMinPlayersRequired() <= 2, "Trovata una tessera per 3+ giocatori in una partita a 2!");
        }
    }

    @Test
    void testLoadOfferBaseForTwoPlayers() {
        int numPlayers = 2; // Rigorosamente impostato a 2
        OfferBase base = BoardLoader.loadOfferBase(numPlayers);

        assertNotNull(base, "La base delle offerte deve essere istanziata correttamente");
    }
}
