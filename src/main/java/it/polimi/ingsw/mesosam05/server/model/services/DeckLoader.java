package it.polimi.ingsw.mesosam05.server.model.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import it.polimi.ingsw.mesosam05.server.model.card.building.BuildingSupporter;
import it.polimi.ingsw.mesosam05.server.model.card.character.CharacterSupporter;
import it.polimi.ingsw.mesosam05.server.model.card.event.EventSupporter;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/**
 * Utility class used to load card configurations from external JSON files.
 */
public class DeckLoader {

    /**
     * Loads a list of character card configurations from a specified JSON file path.
     *
     * @param filePath The path to the character JSON file.
     * @return A list of {@link CharacterSupporter} objects, or an empty list if loading fails.
     */
    public static List<CharacterSupporter> loadCharacterDeck(String filePath) {
        InputStream is = DeckLoader.class.getResourceAsStream(filePath);
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(
                    is,
                    new TypeReference<List<CharacterSupporter>>(){}
            );
        } catch (IOException e) {
            System.err.println("❌ Errore critico: impossibile leggere il file dei Personaggi -> " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Loads a list of event card configurations from a specified JSON file path.
     *
     * @param filePath The path to the event JSON file.
     * @return A list of {@link EventSupporter} objects, or an empty list if loading fails.
     */
    public static List<EventSupporter> loadEventDeck(String filePath) {
        InputStream is = DeckLoader.class.getResourceAsStream(filePath);
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(
                    is,
                    new TypeReference<List<EventSupporter>>(){}
            );
        } catch (IOException e) {
            System.err.println("❌ Errore critico: impossibile leggere il file degli Eventi -> " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Loads a list of building card configurations from a specified JSON file path.
     *
     * @param filePath The path to the building JSON file.
     * @return A list of {@link BuildingSupporter} objects, or an empty list if loading fails.
     */
    public static List<BuildingSupporter> loadBuildingDeck(String filePath) {
        InputStream is = DeckLoader.class.getResourceAsStream(filePath);
        ObjectMapper mapper = new ObjectMapper();
        try {
            return mapper.readValue(
                    is,
                    new TypeReference<List<BuildingSupporter>>(){}
            );
        } catch (IOException e) {
            System.err.println("❌ Errore critico: impossibile leggere il file degli Edifici -> " + e.getMessage());
            return List.of();
        }
    }
}
