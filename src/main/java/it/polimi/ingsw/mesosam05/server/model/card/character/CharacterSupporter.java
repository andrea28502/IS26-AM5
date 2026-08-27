package it.polimi.ingsw.mesosam05.server.model.card.character;

import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.IconType;

import java.util.List;

/**
 * A data transfer object used to facilitate the loading and deserialization
 * of character card data from external configurations.
 */
public class CharacterSupporter { //DTO
    private Era era;
    private int prestigePoint;
    private CharacterType characterType;
    private List<IconType> icons;
    private int discount;
    private int minPlayer;
    private String id;

    /**
     * Constructs a new CharacterSupporter with the specified attributes.
     *
     * @param era           The era associated with the character card.
     * @param icons         The list of icons present on the character card.
     * @param minPlayer     The minimum number of players required for this card to be used.
     * @param prestigePoint The prestige points awarded by this character card.
     * @param type          The specific character type.
     * @param discount      The discount value provided by this character card.
     * @param id            The unique string identifier for the card.
     */
    public CharacterSupporter(Era era, List<IconType> icons, int minPlayer, int prestigePoint, CharacterType type, int discount, String id) {
        this.era = era;
        this.icons = icons;
        this.prestigePoint = prestigePoint;
        this.characterType = type;
        this.discount = discount;
        this.minPlayer = minPlayer;
        this.id = id;
    }

    /**
     * Default constructor required for serialization and deserialization frameworks.
     */
    public CharacterSupporter() {}

    /**
     * Retrieves the era of the character card.
     *
     * @return The {@link Era} enum value.
     */
    public Era getEra() {
        return era;
    }

    /**
     * Retrieves the discount value provided by the character card.
     *
     * @return The discount value as an integer.
     */
    public int getDiscount() {
        return discount;
    }

    /**
     * Retrieves the prestige points awarded by the character card.
     *
     * @return The prestige points as an integer.
     */
    public int getPrestigePoint() {
        return prestigePoint;
    }

    /**
     * Retrieves the specific character type.
     *
     * @return The {@link CharacterType} enum value.
     */
    public CharacterType getCharacterType() {
        return characterType;
    }

    /**
     * Retrieves the list of icons associated with the character card.
     *
     * @return A list of {@link IconType}s.
     */
    public List<IconType> getIcons() {
        return icons;
    }

    /**
     * Retrieves the minimum number of players required for this card.
     *
     * @return The minimum player count as an integer.
     */
    public int getMinPlayer() {
        return minPlayer;
    }

    /**
     * Retrieves the unique identifier of the character card.
     *
     * @return The string ID.
     */
    public String getId(){
        return id;
    }

    /**
     * Sets the era of the character card.
     *
     * @param era The {@link Era} to set.
     */
    public void setEra(Era era) {
        this.era = era;
    }

    /**
     * Sets the prestige points awarded by the character card.
     *
     * @param prestigePoint The prestige points to set.
     */
    public void setPrestigePoint(int prestigePoint) {
        this.prestigePoint = prestigePoint;
    }

    /**
     * Sets the specific character type.
     *
     * @param characterType The {@link CharacterType} to set.
     */
    public void setCharacterType(CharacterType characterType) {
        this.characterType = characterType;
    }

    /**
     * Sets the list of icons associated with the character card.
     *
     * @param icons The list of {@link IconType}s to set.
     */
    public void setIcons(List<IconType> icons) {
        this.icons = icons;
    }

    /**
     * Sets the discount value provided by the character card.
     *
     * @param discount The discount value to set.
     */
    public void setDiscount(int discount) {
        this.discount = discount;
    }

    /**
     * Sets the minimum number of players required for this card.
     *
     * @param minPlayer The minimum player count to set.
     */
    public void setMinPlayer(int minPlayer) {
        this.minPlayer = minPlayer;
    }

    /**
     * Sets the unique identifier of the character card.
     *
     * @param id The string ID to set.
     */
    public void setId(String id) {
        this.id = id;
    }
}

