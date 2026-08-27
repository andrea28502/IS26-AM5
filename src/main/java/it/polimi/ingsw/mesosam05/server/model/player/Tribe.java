package it.polimi.ingsw.mesosam05.server.model.player;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.common.enumfile.IconType;
import it.polimi.ingsw.mesosam05.server.model.card.Card;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.card.character.CharacterCard;

import java.io.Serializable;
import java.util.*;

import static it.polimi.ingsw.mesosam05.common.enumfile.IconType.HUNTERICON;

/**
 * Represents the player's tribe, managing collections of character cards and buildings.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Tribe implements Serializable {
    private Map<CharacterType, List<Card>> character;
    private List<Building> buildings;

    /**
     * Initializes the tribe with empty character mappings and building list.
     */
    public Tribe(){
        this.character = new EnumMap<>(CharacterType.class);
        for (CharacterType type : CharacterType.values()){
            this.character.put(type, new ArrayList<>());
        }
        this.buildings = new ArrayList<>();
    }

    /**
     * Retrieves all character cards in the tribe.
     *
     * @return A list containing all character cards.
     */
    public List<Card> getCharacters() {
        List<Card> allChars = new ArrayList<>();
        for (List<Card> list : character.values()) {
            allChars.addAll(list);
        }
        return allChars;
    }

    /**
     * Adds a character card to the tribe's collection.
     *
     * @param card The character card to add.
     */
    public void addCharacterDirectly(CharacterCard card) {
        this.character.get(card.getCharacterType()).add(card);
    }

    /**
     * Calculates the total number of a specific icon type across all tribe members and buildings.
     *
     * @param type The {@link IconType} to count.
     * @return The total count of the specified icon.
     */
    public int numberOfIcon(IconType type){
        int count = 0;
        for (List<Card> list : character.values()){
            for (Card c : list){
                if (c instanceof CharacterCard characterCard){
                    for (IconType icon : characterCard.getIcons()){
                        if (icon == type){
                            count++;
                        }
                    }
                }
            }
        }

        for (Building b : buildings) {
            if (b.getEffect() != null) {
                count += b.getEffect().getIconBonus(type); //Star building
            }
        }
        return count;
    }

    /**
     * Retrieves the number of characters of a specific type in the tribe.
     *
     * @param type The {@link CharacterType} to check.
     * @return The number of characters of the specified type.
     */
    public int numberOfCharacter(CharacterType type){
        return character.get(type).size();
    }

    /**
     * Retrieves the list of buildings in the tribe.
     *
     * @return A list of {@link Building} cards.
     */
    public List<Building> getBuildings() {
        return this.buildings;
    }

    /**
     * Checks if the tribe owns a building with a specific ID.
     *
     * @param targetCardId The ID of the building to search for.
     * @return True if the building is found, false otherwise.
     */
    public boolean hasBuilding(String targetCardId) {
        if (buildings == null) return false;

        for (Building b : buildings) {
            if (b.getId() != null && b.getId().equals(targetCardId)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Calculates the total discount provided by all Builder characters in the tribe.
     *
     * @return The total discount value.
     */
    public int discountOfBuildings(){
        int totalDiscount = 0;
        List<Card> builders = character.get(CharacterType.BUILDER);
        if (builders != null){
            for (Card card : builders){
                if (card instanceof CharacterCard characterCard) {
                    totalDiscount += characterCard.getDiscount();
                }
            }
        }
        return totalDiscount;
    }

    /**
     * Adds a card to the tribe and triggers associated building effects.
     *
     * @param newCard The card to add.
     * @param owner   The owner of the tribe.
     */
    public void addCardToTribe (Card newCard, Player owner) {
        if (newCard instanceof Building building) {
            buildings.add(building);
        }
        else if (newCard instanceof CharacterCard card){
            character.get(card.getCharacterType()).add(card);

            if (card.getCharacterType() == CharacterType.HUNTER && card.getIcons().contains(HUNTERICON)) {
                int currentHunters = character.get(CharacterType.HUNTER).size();
                owner.modifyFood(currentHunters, 0);
            }

            for (Building b : buildings) {
                if (b.getEffect() != null) {
                    b.getEffect().onAction("CHARACTER_ADDED", owner, card);
                }
            }
        }
    }

    /**
     * Returns a list of all cards contained within the tribe.
     *
     * @return A list containing all character cards and buildings.
     */
    public List<Card> showAllCards(){
        List<Card> allCards = new ArrayList<>();
        for (List<Card> charList : character.values()) {
            allCards.addAll(charList);
        }
        allCards.addAll(buildings);
        return allCards;
    }

    /**
     * Retrieves all characters of a specific type in the tribe.
     *
     * @param type The {@link CharacterType} to retrieve.
     * @return A list of cards of the specified type.
     */
    public List<Card> obtainCharacter(CharacterType type) {
        return character.get(type);
    }
}