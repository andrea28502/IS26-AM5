package it.polimi.ingsw.mesosam05.client.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class responsible for parsing and validating user inputs from the Command Line Interface (CLI).
 * <p>
 * This class provides static methods to extract numerical arguments from raw command strings,
 * handling potential formatting errors and standardizing the input data before it is sent to the server.
 * </p>
 */
public class InputParsing {

    /**
     * Parses the "TOTEM" command to extract the target tile index.
     * <p>
     * Expects a command in the format "TOTEM &lt;number&gt;". It safely handles missing arguments
     * or non-numeric inputs by catching {@link NumberFormatException}.
     * </p>
     *
     * @param comando The raw command string entered by the user.
     * @return The parsed integer representing the tile index, or {@code -1} if the command format is invalid.
     */
    public static int parseTotemCommand(String comando) {
        String[] parti = comando.split(" ");
        if (parti.length < 2) return -1;
        try {
            return Integer.parseInt(parti[1]);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Parses a string representing a sequence of card choices into a list of integers.
     * <p>
     * This method standardizes the input by replacing commas with spaces and splitting by whitespace.
     * It automatically filters out empty tokens, non-numeric strings, and the number {@code 0}
     * (which is typically used to indicate "no choice" or an empty selection in the CLI).
     * </p>
     *
     * @param input The raw string containing the chosen numbers (e.g., "1, 2, 3" or "1 2 3").
     * @return A {@link List} of parsed integers. Returns an empty list if the input is null, empty, or exactly "0".
     */
    public static List<Integer> parseDraftList(String input) {
        List<Integer> list = new ArrayList<>();
        if (input == null || input.trim().isEmpty() || input.equals("0")) {
            return list;
        }

        // Replaces commas with spaces to standardize the input format
        String[] tokens = input.replace(",", " ").trim().split("\\s+");
        for (String token : tokens) {
            if (token.isEmpty()) continue;
            try {
                int val = Integer.parseInt(token);
                if (val != 0) list.add(val);
            } catch (NumberFormatException ignored) {}
        }
        return list;
    }
}