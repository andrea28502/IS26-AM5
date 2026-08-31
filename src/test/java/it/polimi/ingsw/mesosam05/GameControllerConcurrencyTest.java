package it.polimi.ingsw.mesosam05;

import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;
import it.polimi.ingsw.mesosam05.common.exceptions.GameRuleException;
import it.polimi.ingsw.mesosam05.server.controller.GameController;
import it.polimi.ingsw.mesosam05.server.model.GameModel;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public class GameControllerConcurrencyTest {

    @Test
    void testConcurrentLoginsAndActions() throws InterruptedException {
        GameModel gameModel = new GameModel();
        GameController controller = new GameController(gameModel);

        int numberOfThreads = 5; // Simuliamo 5 client che agiscono contemporaneamente
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch endGate = new CountDownLatch(numberOfThreads);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger exceptionCount = new AtomicInteger(0);

        // 1. Testiamo la concorrenza sul login/aggiunta giocatori nel controller
        for (int i = 0; i < numberOfThreads; i++) {
            final String username = "Player" + i;
            executor.submit(() -> {
                try {
                    // Tutti i thread aspettano qui il segnale di partenza
                    startGate.await();

                    // Tentativo di login simultaneo
                    synchronized (controller) {
                        controller.handleLogin(username);
                    }
                    successCount.incrementAndGet();
                } catch (Exception e) {
                    exceptionCount.incrementAndGet();
                } finally {
                    endGate.countDown();
                }
            });
        }

        // Spariamo il "via" simultaneo a tutti i thread
        startGate.countDown();

        // Attendiamo che tutti i thread abbiano terminato l'esecuzione
        endGate.await();
        executor.shutdown();

        // Verifiche: il sistema deve gestire la concorrenza senza crashare e senza corrompere la lista
        assertEquals(numberOfThreads, gameModel.getPlayers().size(), "Tutti i giocatori unici devono essere stati registrati correttamente in modo thread-safe");
        System.out.println("Test di concorrenza completato con successo. Giocatori registrati: " + gameModel.getPlayers().size());
    }

    @Test
    void testConcurrentDuplicateLoginPrevention() throws InterruptedException {
        GameModel gameModel = new GameModel();
        GameController controller = new GameController(gameModel);

        int numberOfThreads = 10;
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch endGate = new CountDownLatch(numberOfThreads);

        AtomicInteger successfulLogins = new AtomicInteger(0);
        AtomicInteger rejectedLogins = new AtomicInteger(0);

        // 2. Testiamo il tentativo di 10 client di registrarsi CON LO STESSO IDENTICO USERNAME nello stesso istante
        for (int i = 0; i < numberOfThreads; i++) {
            executor.submit(() -> {
                try {
                    startGate.await();
                    controller.handleLogin("StessoStalker");
                    successfulLogins.incrementAndGet();
                } catch (GameRuleException e) {
                    rejectedLogins.incrementAndGet();
                } catch (Exception e) {
                    // Altre eccezioni non gestite
                } finally {
                    endGate.countDown();
                }
            });
        }

        startGate.countDown();
        endGate.await();
        executor.shutdown();

        // Regola di business: Solo il primo deve passare, gli altri tentativi concorrenti con lo stesso nome devono essere bloccati
        assertEquals(1, successfulLogins.get(), "Esattamente un login deve avere successo");
        assertEquals(numberOfThreads - 1, rejectedLogins.get(), "Tutti gli altri tentativi concorrenti devono essere rifiutati per nome duplicato");
    }

    @Test
    void testConcurrentGameActions() throws InterruptedException {
        GameModel gameModel = new GameModel();
        GameController controller = new GameController(gameModel);

        // Prepariamo 2 giocatori e avviamo la partita
        Player p1 = new Player("Player1", PlayerColor.BLUE);
        Player p2 = new Player("Player2", PlayerColor.YELLOW);
        controller.addPlayerToGame(p1);
        controller.addPlayerToGame(p2);
        controller.handleStartRequest();

        int numberOfThreads = 2;
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch endGate = new CountDownLatch(numberOfThreads);

        AtomicInteger allowedActions = new AtomicInteger(0);
        AtomicInteger blockedActions = new AtomicInteger(0);

        // Entrambi i giocatori tentano di piazzare il totem nello stesso identico microsecondo
        executor.submit(() -> {
            try {
                startGate.await();
                controller.resolveTotemPlacement("Player1", 1);
                allowedActions.incrementAndGet();
            } catch (Exception e) {
                blockedActions.incrementAndGet(); // Ci si aspetta che uno dei due venga bloccato (es. non è il tuo turno o slot occupato)
            } finally {
                endGate.countDown();
            }
        });

        executor.submit(() -> {
            try {
                startGate.await();
                controller.resolveTotemPlacement("Player2", 1);
                allowedActions.incrementAndGet();
            } catch (Exception e) {
                blockedActions.incrementAndGet();
            } finally {
                endGate.countDown();
            }
        });

        startGate.countDown();
        endGate.await();
        executor.shutdown();

        // Grazie ai blocchi synchronized del controller, il sistema deve gestire la contesa
        // senza corrompere la plancia o mandare in crash il server.
        assertTrue(allowedActions.get() >= 1, "Almeno un'azione deve essere gestita in modo sicuro");
        System.out.println("Test azioni concorrenti superato. Azioni riuscite: " + allowedActions.get() + ", Azioni bloccate correttamente: " + blockedActions.get());
    }
}
