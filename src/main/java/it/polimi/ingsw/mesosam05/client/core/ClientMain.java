package it.polimi.ingsw.mesosam05.client.core;

import it.polimi.ingsw.mesosam05.client.network.ServerConnection;
import it.polimi.ingsw.mesosam05.client.view.cli.CLIView;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;
import java.util.List;
import java.util.Scanner;

/**
 * Main entry point for the client application.
 * <p>
 * This class is responsible for initializing the client environment, establishing a
 * connection to the server through the {@link NetworkBootstrapper}, and managing the
 * main game loop. It continuously listens for user input from the Command Line Interface (CLI),
 * parses the commands, and delegates the respective actions to the server.
 * </p>
 */

public class ClientMain {

    /**
     * The main method that starts the client application.
     * <p>
     * It performs the following sequential operations:
     * 1. Detects and exposes the real LAN IP address for RMI connections.
     * 2. Initializes the CLI view and input scanner.
     * 3. Delegates network setup and username registration to the bootstrapper.
     * 4. Enters an infinite loop to parse and execute game commands (e.g., START, TOTEM, DRAFT).
     * </p>
     *
     * @param args command-line arguments passed to the application (currently unused).
     */

    public static void main(String[] args) {

        // The Client exposes its REAL IP
        System.setProperty("java.rmi.server.hostname", autoDetectLANIP());

        try {
            System.out.println("=== BENVENUTO IN MESOS ===");
            Scanner scanner = new Scanner(System.in);
            CLIView cliView = new CLIView();

            // 1. Delegate Network Setup and Login
            NetworkBootstrapper bootstrapper = new NetworkBootstrapper(scanner, cliView);
            ServerConnection server = bootstrapper.setupConnection();
            String username = bootstrapper.joinLobbyCycle(server);

            // 2. Main Game Loop
            while (true) {
                String comando = scanner.nextLine().trim().toUpperCase();

                try {
                    if (comando.equals("START")) {
                        server.startGame(username);
                    }
                    else if (comando.startsWith("TOTEM")) {
                        int index = InputParsing.parseTotemCommand(comando);
                        if (index == -1) {
                            System.out.println("Formato errato. Usa: TOTEM <numero_tessera>");
                        } else {
                            server.totemPlacement(username, index);
                        }
                    }
                    else if (comando.startsWith("DRAFT")) {
                        String[] parti = comando.split(" ");
                        if (parti.length < 4) {
                            System.out.println("Formato errato! Usa: DRAFT <sopra> <sotto> <edifici>");
                            continue;
                        }
                        List<Integer> upper = InputParsing.parseDraftList(parti[1]);
                        List<Integer> lower = InputParsing.parseDraftList(parti[2]);
                        List<Integer> buildings = InputParsing.parseDraftList(parti[3]);

                        server.resolveTileDraft(username, upper, lower, buildings);
                    }
                    else if (comando.equals("HELP")) {
                        cliView.printHelpBox();
                    }
                    else if (comando.startsWith("STATS ")) {
                        String target = comando.substring(6).trim();
                        cliView.printPlayerStats(target);
                    }
                    else {
                        System.out.println("❌ Comando non riconosciuto. Comandi validi: START, TOTEM <num>, DRAFT <up> <low> <build>, HELP");
                    }
                } catch (Exception e) {
                    System.out.println("❌ Errore comando: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Errore critico nel Client: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Automatically detects the machine's Local Area Network (LAN) IPv4 address.
     * <p>
     * This method acts as a "Radar", scanning all available network interfaces.
     * It intentionally filters out loopback addresses, inactive interfaces, and virtual
     * adapters (such as WSL, VMWare, VirtualBox) to retrieve the physical IP address required
     * for a stable remote connection.
     * </p>
     *
     * @return a {@link String} representing the detected IPv4 address, or {@code "127.0.0.1"}
     * as a fallback if the scan fails or no suitable interface is found.
     */
    private static String autoDetectLANIP() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();
                String name = networkInterface.getDisplayName().toLowerCase();

                // SKIP OFF OR VIRTUAL INTERFACES (WSL, VMWare, VirtualBox, etc.)
                if (networkInterface.isLoopback() || !networkInterface.isUp() ||
                        name.contains("virtual") || name.contains("vmware") ||
                        name.contains("wsl") || name.contains("vethernet")) {
                    continue;
                }

                Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();
                    if (address instanceof Inet4Address) {
                        return address.getHostAddress();
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Impossibile scansionare la rete. Uso localhost di default.");
        }
        return "127.0.0.1";
    }
}