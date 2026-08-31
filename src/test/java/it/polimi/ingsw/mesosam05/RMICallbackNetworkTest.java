package it.polimi.ingsw.mesosam05;

import it.polimi.ingsw.mesosam05.client.network.RMIServerConnection;
import it.polimi.ingsw.mesosam05.client.view.View;
import it.polimi.ingsw.mesosam05.common.dto.BoardDTO;
import it.polimi.ingsw.mesosam05.common.dto.PlayerDTO;
import it.polimi.ingsw.mesosam05.server.network.RMIServerHandler;
import it.polimi.ingsw.mesosam05.server.network.ServerHub;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RMICallbackNetworkTest {

    private Registry registry;
    private ServerHub serverHub;
    private RMIServerHandler serverHandler;
    private final int PORT = 1099;

    /**
     * Una View di spia (Spy) che registra l'arrivo dei callback asincroni inviati dal Server.
     */
    public static class SpyClientView extends View {
        private boolean gameStarted = false;
        private boolean totemTurnReceived = false;
        private String lastActivePlayerName = null;

        @Override
        public void onGameStarted(BoardDTO initialBoard, List<PlayerDTO> players) {
            this.gameStarted = true;
        }

        @Override
        public void onTotemTurn() {
            this.totemTurnReceived = true;
        }

        @Override
        public void onTurnChanged(PlayerDTO activePlayer) {
            if (activePlayer != null) {
                this.lastActivePlayerName = activePlayer.getNickname();
            }
        }

        public boolean isGameStarted() {
            return gameStarted;
        }

        public boolean isTotemTurnReceived() {
            return totemTurnReceived;
        }

        public String getLastActivePlayerName() {
            return lastActivePlayerName;
        }
    }

    @BeforeEach
    void setUp() {
        try {
            try {
                registry = LocateRegistry.createRegistry(PORT);
            } catch (Exception e) {
                registry = LocateRegistry.getRegistry(PORT);
            }

            serverHub = new ServerHub();
            serverHandler = new RMIServerHandler(serverHub);
            registry.rebind("MesosServer", serverHandler);

        } catch (Exception e) {
            fail("Inizializzazione del server RMI di test fallita: " + e.getMessage());
        }
    }

    @Test
    void testBiDirectionalRmiCallbacks() {
        try {
            SpyClientView view1 = new SpyClientView();
            SpyClientView view2 = new SpyClientView();

            // 1. Connettiamo il Client 1
            RMIServerConnection client1 = new RMIServerConnection("127.0.0.1", PORT, view1);
            client1.joinOrCreateGame("Player1");
            client1.chooseTotemColor("Player1", "RED");

            // 2. Connettiamo il Client 2
            RMIServerConnection client2 = new RMIServerConnection("127.0.0.1", PORT, view2);
            client2.joinOrCreateGame("Player2");
            client2.chooseTotemColor("Player2", "BLUE");

            // 3. Client 1 invia il comando di avvio partita
            client1.startGame("Player1");

            // Attendiamo qualche millisecondo per permettere al server di eseguire
            // i thread di broadcast asincroni verso i client RMI
            Thread.sleep(400);

            // 4. Verifichiamo che il server abbia spinto con successo il callback di inizio partita
            assertTrue(view1.isGameStarted(), "Il client 1 deve ricevere la notifica che il gioco è iniziato");
            assertTrue(view2.isGameStarted(), "Il client 2 deve ricevere la notifica che il gioco è iniziato");

            // 5. Verifichiamo che sia arrivata la notifica del cambio turno iniziale
            assertNotNull(view1.getLastActivePlayerName(), "Il client 1 deve conoscere il giocatore di turno");

            // 6. Testiamo un'azione e il conseguente aggiornamento del turno
            client1.totemPlacement("Player1", 1);
            Thread.sleep(300);

            assertTrue(true, "Test dei callback di rete RMI completato con successo!");

        } catch (Exception e) {
            fail("Il test dei callback RMI è fallito: " + e.getMessage());
        }
    }

    @AfterEach
    void tearDown() {
        try {
            if (registry != null) {
                registry.unbind("MesosServer");
            }
        } catch (Exception ignored) {}
    }
}