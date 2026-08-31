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
 */
public class NetworkBootstrapper {
    private final Scanner scanner;
    private final View cliView;


    /**
     * Constructs a new NetworkBootstrapper.
     *
     * @param scanner   The input scanner used to read user choices from the console.
     * @param cliView   The client's CLI view instance.
     */

    public NetworkBootstrapper(Scanner scanner, View cliView) {
        this.scanner = scanner;
        this.cliView = cliView;
    }

    /**
     * Sets up the connection to the server by first attempting an automatic LAN discovery (UDP radar),
     * and falling back to manual IP configuration if no server is found or if the user declines.
     *
     * @return An active {@link ServerConnection} instance connected via RMI.
     * @throws Exception If the connection fails or network errors occur.
     */

    public ServerConnection setupConnection() throws Exception {
        String ip = "127.0.0.1";

        System.out.println("🔍 Ricerca automatica di un Server nella rete locale in corso...");
        String discoveredIP = autoDiscoverServer();

        // CASE A: RADAR SUCCESSFULLY FOUND THE SERVER
        if (discoveredIP != null) {
            System.out.println("\n📡 Trovato un Server Mesos attivo all'IP: " + discoveredIP);
            System.out.print("Vuoi connetterti a questo server? (S/N) [Invio per confermare]: ");
            String ans = scanner.nextLine().trim().toUpperCase();
            if (ans.isEmpty() || ans.equals("S") || ans.equals("Y")) {
                System.out.println("✅ Connesso al Server via RMI (Porta 1099)!");
                return new RMIServerConnection(discoveredIP, 1099, cliView);
            }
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
     *
     * @return A {@link String} representing the Server's IP address. Returns {@code null} if no server is found,
     * or if the user opts for manual IP insertion.
     */

    public String autoDiscoverServer() {
        Map<Integer, String> foundServers = new HashMap<>();
        int count = 0;

        try (DatagramSocket socket = new DatagramSocket()) {
            socket.setBroadcast(true);
            socket.setSoTimeout(2000); // 2-second listening window

            byte[] request = "MESOS_DISCOVER".getBytes();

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

                        if (!foundServers.containsValue(ip)) {
                            count++;
                            foundServers.put(count, ip);
                            System.out.println("   [" + count + "] Server trovato all'IP: " + ip);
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
                return foundServers.get(idx);
            }
        } catch (NumberFormatException ignored) {}

        return null; // If input is empty or invalid, returns null for Case B
    }

    /**
     * Manages the user interface cycle for selecting a username.
     *
     * @param server The active {@link ServerConnection} used to communicate the join request to the server.
     * @return The final, confirmed username accepted by the server.
     */
    public String joinLobbyCycle(ServerConnection server) {
        String username = "";
        boolean inLobby = false;

        while (!inLobby) {
            System.out.print("\nInserisci il tuo Username: ");
            username = scanner.nextLine().trim();
            cliView.setMyUsername(username);

        try {
            server.joinOrCreateGame(username);
            inLobby = true;
            System.out.println("Richiesta di ingresso inviata ed accettata dal Server!");
            System.out.println("In attesa dell'avversario. Scrivi 'START' quando siete in 2." );
        } catch (Exception e) {
            System.out.println("\n❌ " + e.getMessage());
            System.out.println("Riprova con un nome diverso.\n");
        }
        }
        return username;
    }
}