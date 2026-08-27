package it.polimi.ingsw.mesosam05;

import it.polimi.ingsw.mesosam05.client.core.ClientMain;
import it.polimi.ingsw.mesosam05.server.core.ServerMain;

import java.util.Scanner;

/**
 * <p>
 * This class acts as a central router or launcher. Instead of distributing separate
 * executables for the Server, the GUI Client, and the CLI Client, this single class
 * allows the application to be bundled as a single "Fat JAR". It parses command-line
 * arguments or provides an interactive console menu to determine which subsystem
 * the user intends to launch, delegating the execution to the respective {@code main} method.
 * </p>
 */
public class App {

    /**
     * The main execution method.
     * <p>
     * It operates in two modes:
     * <ul>
     * <li><b>Headless/Argument Mode:</b> If command-line arguments are provided (e.g., "server", "gui", "cli"),
     * it immediately routes execution to the requested subsystem without prompting the user.</li>
     * <li><b>Interactive Mode:</b> If no arguments are provided, it falls back to an interactive console
     * menu, asking the user to manually select the desired launch mode via standard input.</li>
     * </ul>
     * </p>
     *
     * @param args Command-line arguments passed to the application at startup.
     */
    public static void main(String[] args) {

        // 1. HEADLESS MODE: Check for command-line arguments first
        if (args.length > 0) {
            switch (args[0].toLowerCase()) {
                case "server":
                    ServerMain.main(args);
                    return;
                case "cli":
                case "tui":
                    ClientMain.main(args);
                    return;
            }
        }

        // 2. INTERACTIVE MODE: Fallback to console menu if no valid arguments are found
        System.out.println("===============================");
        System.out.println("      BENVENUTO IN MESOS!      ");
        System.out.println("===============================");
        System.out.println("Scegli la modalità di avvio:");
        System.out.println("1. Avvia il SERVER");
        System.out.println("2. Avvia il CLIENT (Terminale - TUI)");
        System.out.print("> ");

        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine().trim();

        // Route execution based on user's interactive choice
        switch (choice) {
            case "1":
                System.out.println("Avvio del Server in corso...");
                ServerMain.main(args);
                break;
            case "2":
                System.out.println("Avvio del Terminale...");
                ClientMain.main(args);
                break;
            default:
                System.out.println("Scelta non valida. Chiusura applicazione.");
                break;
        }
    }
}