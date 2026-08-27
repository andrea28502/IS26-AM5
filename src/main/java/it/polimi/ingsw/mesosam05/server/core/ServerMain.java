package it.polimi.ingsw.mesosam05.server.core;

import it.polimi.ingsw.mesosam05.server.network.RMIServerHandler;
import it.polimi.ingsw.mesosam05.server.network.ServerHub;

import java.net.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Enumeration;

/**
 * The primary entry point for the Mesos Server application.
 */
public class ServerMain {

    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("           AVVIO SERVER MESOS             ");
        System.out.println("==========================================");
        System.out.println("⚙️  Protocolli di Rete Attivi:");
        System.out.println("   - RMI    -> in ascolto sulla porta [1099]");
        System.out.println("==========================================\n");

        String serverIP = autoDetectLANIP();
        System.out.println("📡 IP RILEVATO PER GLI AMICI: " + serverIP + "\n");

        try {
            // Force RMI to use the actual LAN IP instead of defaulting to 127.0.0.1
            System.setProperty("java.rmi.server.hostname", serverIP);

            ServerHub hub = new ServerHub();

            // Setup RMI Protocol
            Registry registry = LocateRegistry.createRegistry(1099);
            RMIServerHandler rmiServer = new RMIServerHandler(hub);
            registry.rebind("MesosServer", rmiServer);

            // Setup UDP Auto-Discovery
            startDiscoveryResponder(hub);

            System.out.println("✅ Server Online! In attesa di giocatori...\n");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Advanced "Radar" mechanism to automatically detect the machine's active Local Area Network (LAN) IP.
     * <p>
     * It scans all available network interfaces, deliberately skipping virtual adapters
     * (e.g., WSL, VMWare, VirtualBox), loopback addresses, and inactive interfaces,
     * returning the first valid physical IPv4 address it finds.
     * </p>
     *
     * @return A {@link String} representing the detected IPv4 address, or {@code "127.0.0.1"} as a safe fallback.
     */
    private static String autoDetectLANIP() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface networkInterface = interfaces.nextElement();
                String name = networkInterface.getDisplayName().toLowerCase();

                // SKIP INACTIVE OR VIRTUAL NETWORK CARDS
                if (networkInterface.isLoopback() || !networkInterface.isUp() ||
                        name.contains("virtual") || name.contains("vmware") ||
                        name.contains("wsl") || name.contains("vethernet")) {
                    continue;
                }

                Enumeration<InetAddress> addresses = networkInterface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress address = addresses.nextElement();
                    // We only want IPv4 addresses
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

    /**
     * Starts a background daemon thread that listens for incoming UDP broadcast packets.
     * <p>
     * This acts as an automated discovery responder. When a client broadcasts the string
     * {@code "MESOS_DISCOVER"} across the LAN, this thread intercepts the packet and replies
     * with an acknowledgment ({@code "MESOS_SERVER_HERE"}) along with a serialized list of
     * currently active game rooms. This allows clients to populate their lobby browsers dynamically.
     * </p>
     *
     * @param hub The central {@link ServerHub} used to fetch the list of active games.
     */
    private static void startDiscoveryResponder(ServerHub hub) {
        new Thread(() -> {
            try (DatagramSocket socket = new DatagramSocket(8888)) {
                byte[] buf = new byte[256];
                while (true) {
                    DatagramPacket packet = new DatagramPacket(buf, buf.length);
                    socket.receive(packet);

                    String request = new String(packet.getData(), 0, packet.getLength());
                    if (request.equals("MESOS_DISCOVER")) {
                        // Fetch active rooms and format the reply string
                        String activeGames = String.join(",", hub.getActiveGames());
                        String replyMessage = "MESOS_SERVER_HERE|" + activeGames;

                        byte[] reply = replyMessage.getBytes();
                        DatagramPacket replyPacket = new DatagramPacket(reply, reply.length, packet.getAddress(), packet.getPort());
                        socket.send(replyPacket);
                    }
                }
            } catch (Exception e) {
                // Background thread, exceptions can be silently ignored or logged to a file
            }
        }, "UDP-Discovery-Thread").start();
    }
}