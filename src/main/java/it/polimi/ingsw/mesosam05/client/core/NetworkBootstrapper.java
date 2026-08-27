package it.polimi.ingsw.mesosam05.client.core;

import it.polimi.ingsw.mesosam05.client.network.RMIServerConnection;
import it.polimi.ingsw.mesosam05.client.network.ServerConnection;
import it.polimi.ingsw.mesosam05.client.view.View;

import java.net.*;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Handles the initial network setup and lobby connection phase for the client.
 * <p>
 * This bootstrapper is responsible for locating the game server (either automatically via UDP broadcast
 * or through manual IP entry), allowing the user to select their preferred communication protocol
 * (RMI or Socket), and managing the authentication and lobby joining cycle.
 * </p>
 */
public class NetworkBootstrapper {
    private final Scanner scanner;
    private final View cliView;
    private String shortcutGameName = null; // Saves the quick-join choice

    /**
     * Constructs a new NetworkBootstrapper.
     *
     * @param scanner The {@link Scanner} used to read inputs from the standard input (CLI).
     * @param cliView The main {@link View} interface representing the client's User Interface.
     */
    public NetworkBootstrapper(Scanner scanner, View cliView) {
        this.scanner = scanner;
        this.cliView = cliView;
    }

    /**
     * Orchestrates the server connection process.
     * <p>
     * It first attempts to automatically discover a server on the local network. If a server is found,
     * it prompts the user for a quick join and protocol selection. If auto-discovery fails or is skipped,
     * it falls back to a manual configuration menu asking for the server's IP and connection protocol.
     * </p>
     *
     * @return An instantiated {@link ServerConnection} (either RMI or Socket) ready to communicate with the server.
     * @throws Exception If an error occurs during the creation of the RMI registry lookup or Socket connection.
     */
    public ServerConnection setupConnection() throws Exception {
        String ip = "127.0.0.1";

        System.out.println("🔍 Ricerca automatica di un Server nella rete locale in corso...");
        String[] discovery = autoDiscoverServer();

        // CASE A: RADAR SUCCESSFULLY FOUND THE SERVER
        if (discovery != null) {
            String discoveredIP = discovery[0];
            String gamesString = discovery[1];

            System.out.println("\n📡 Trovato un Server Mesos attivo all'IP: " + discoveredIP);

            // If there are active games, propose the quick-join shortcut
            if (!gamesString.isEmpty()) {
                String[] games = gamesString.split(",");
                String firstGame = games[0]; // Propose the first game in the list

                System.out.print("Vuoi unirti direttamente alla partita aperta '" + firstGame + "'? (S/N) [Invio per confermare]: ");
                String ans = scanner.nextLine().trim().toUpperCase();

                if (ans.isEmpty() || ans.equals("S") || ans.equals("Y")) {
                    this.shortcutGameName = firstGame;
                }
            } else {
                System.out.println("  (Nessuna partita attualmente in corso su questo server)");
            }

            System.out.println("✅ Connesso al Server via RMI (Porta 1099)!");
            return new RMIServerConnection(discoveredIP, 1099, cliView);

        } else {
            System.out.println(" Nessun server trovato automaticamente.");
        }

        // CASE B: RADAR FAILED -> MANUAL CONFIGURATION
        System.out.println("\n--- CONFIGURAZIONE MANUALE ---");
        System.out.print("Inserisci l'IP del Server [Invio per 127.0.0.1]: ");
        String manualIp = scanner.nextLine().trim();
        if (!manualIp.isEmpty()) ip = manualIp;

        System.out.println("✅ Trovato il Server RMI (Porta fissa: 1099).");
        return new RMIServerConnection(ip, 1099, cliView);
    }

    /**
     * Automatically scans the Local Area Network (LAN) using UDP broadcast to discover active game servers.
     * <p>
     * It sends a "MESOS_DISCOVER" datagram to port 8888 across all available network interfaces.
     * It then waits for up to 2 seconds to receive "MESOS_SERVER_HERE" responses, avoiding duplicates.
     * If multiple servers are found, it allows the user to select one.
     * </p>
     *
     * @return A {@link String} array of length 2 where index 0 is the Server's IP address and
     * index 1 is a comma-separated string of active lobbies. Returns {@code null} if no server is found,
     * or if the user opts for manual IP insertion.
     */
    public String[] autoDiscoverServer() {
        System.out.println("🔍 Ricerca server Mesos in corso...");
        // Map to handle found servers: Key = Index, Value = {IP, Games}
        Map<Integer, String[]> foundServers = new HashMap<>();
        int count = 0;

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            socket.setSoTimeout(2000); // 2-second listening window

            byte[] request = "MESOS_DISCOVER".getBytes();

            // BROADCAST ACROSS ALL INTERFACES (Fix for Hotspots and University networks)
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (ni.isLoopback() || !ni.isUp()) continue;
                for (InterfaceAddress addr : ni.getInterfaceAddresses()) {
                    InetAddress broadcast = addr.getBroadcast();
                    if (broadcast != null) {
                        socket.send(new DatagramPacket(request, request.length, broadcast, 8888));
                    }
                }
            }

            // GATHER RESPONSES
            while (true) {
                try {
                    byte[] buffer = new byte[1024];
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);

                    String response = new String(packet.getData(), 0, packet.getLength());
                    if (response.startsWith("MESOS_SERVER_HERE")) {
                        String ip = packet.getAddress().getHostAddress();
                        // Split the response "MESOS_SERVER_HERE|Game1,Game2"
                        String[] parts = response.split("\\|");
                        String games = (parts.length > 1) ? parts[1] : "Nessuna partita attiva";

                        // Avoid duplicates if a network card receives the same packet twice
                        boolean alreadyFound = false;
                        for (String[] s : foundServers.values()) {
                            if (s[0].equals(ip)) { alreadyFound = true; break; }
                        }

                        if (!alreadyFound) {
                            count++;
                            foundServers.put(count, new String[]{ip, games});
                            System.out.println("   [" + count + "] Server: " + ip + " | Lobbies: " + games);
                        }
                    }
                } catch (SocketTimeoutException e) {
                    break; // Timeout reached, move to selection
                }
            }
        } catch (Exception e) {
            System.err.println("⚠️ Errore radar: " + e.getMessage());
        }

        // SELECTION OR FALLBACK
        if (foundServers.isEmpty()) {
            System.out.println("⚠️ Nessun server trovato automaticamente.");
            return null; // Triggers "CASE B" in ClientMain (manual entry)
        }

        System.out.print("👉 Seleziona il numero del server (o premi INVIO per inserimento manuale): ");
        String choice = scanner.nextLine().trim();

        try {
            int idx = Integer.parseInt(choice);
            if (foundServers.containsKey(idx)) {
                return foundServers.get(idx); // Returns String[] {IP, Games}
            }
        } catch (NumberFormatException ignored) {}

        return null; // If input is empty or invalid, returns null for Case B
    }

    /**
     * Manages the user interface cycle for selecting a username and joining/creating a game lobby.
     * <p>
     * If the user previously selected a "shortcut" to join a discovered game, this method attempts
     * to connect them immediately. Otherwise, it presents a standard menu asking whether to create a new
     * game or join an existing one. If the server rejects the request (e.g., username already taken),
     * the cycle repeats.
     * </p>
     *
     * @param server The active {@link ServerConnection} used to communicate the join/create request to the server.
     * @return The final, confirmed username accepted by the server.
     */
    public String joinLobbyCycle(ServerConnection server) {
        String username = "";
        boolean inLobby = false;

        while (!inLobby) {
            System.out.print("\nInserisci il tuo Username: ");
            username = scanner.nextLine().trim();
            cliView.setMyUsername(username);

            // SHORTCUT INTERCEPTION: Skip the menu if the user said 'Yes' earlier
            if (shortcutGameName != null) {
                try {
                    server.joinOrCreateGame(username, shortcutGameName, false);
                    inLobby = true;
                    System.out.println("✅ Sei entrato direttamente nella partita '" + shortcutGameName + "'!");
                    System.out.println("👉 Se la partita era già in corso, NON SCRIVERE 'START'!");
                    return username;
                } catch (Exception e) {
                    System.out.println("\n❌ Errore durante l'accesso rapido: " + e.getMessage());
                    System.out.println("🔄 Passaggio al menù manuale...\n");
                    shortcutGameName = null; // Disables shortcut and repeats loop for manual lobby entry
                    continue;
                }
            }

            // CLASSIC MENU
            System.out.println("Vuoi creare una (N)uova partita o (C)aricarne/Unirti a una esistente?");
            System.out.print("> ");
            String scelta = scanner.nextLine().trim().toUpperCase();
            boolean isNew = scelta.equals("N") || scelta.startsWith("N");

            System.out.print("Inserisci il NOME DELLA PARTITA: ");
            String gameName = scanner.nextLine().trim().toLowerCase();

            try {
                server.joinOrCreateGame(username, gameName, isNew);
                inLobby = true;
                System.out.println("⏳ Richiesta di ingresso inviata ed accettata dal Server!");
                if (isNew) System.out.println("👉 Stanza creata/in attesa. Scrivi 'START' quando tutti i giocatori sono entrati.");
                else System.out.println("👉 Sei rientrato. Se la partita era in corso, NON SCRIVERE 'START'!");
            } catch (Exception e) {
                System.out.println("\n❌ " + e.getMessage());
                System.out.println("🔄 Riprova con un nome o un'opzione diversa.\n");
            }
        }
        return username;
    }
}