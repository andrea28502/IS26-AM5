package it.polimi.ingsw.mesosam05.server.model.card.character;

import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.IconType;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.card.TribeCard;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.util.List;

/**
 * Represents a Character card in the game.
 * Extends {@link TribeCard} to include character-specific attributes such as
 * character type, associated icons, and discount values.
 */
public class CharacterCard extends TribeCard {

    /**
     * The specific type of the character.
     */
    private CharacterType characterType;

    /**
     * The list of icons associated with this character card.
     */
    private List<IconType> icons;

    /**
     * The discount value provided by this character card.
     */
    private int discountValue;

    /**
     * Default constructor for serialization and deserialization purposes.
     */
    public CharacterCard() {
    }

    /*public CharacterCard(@JsonProperty("id") String id,
                         @JsonProperty("prestigePoint") int prestigePoint,
                         @JsonProperty("characterType") CharacterType characterType,
                         @JsonProperty("icons") List<IconType> icons,
                         @JsonProperty("discountValue") int discountValue) {
        super(id, prestigePoint);
        this.characterType = characterType;
        this.icons = icons;
        this.discountValue = discountValue;
    }*/

    /**
     * Constructs a new CharacterCard with the specified attributes.
     *
     * @param era           The era this card belongs to.
     * @param id            The unique identifier of the card.
     * @param icons         The list of icons present on the card.
     * @param minPlayer     The minimum number of players required to use this card.
     * @param name          The name of the card.
     * @param isPickable    Indicates if the card can currently be picked.
     * @param prestigePoint The prestige points awarded by this card.
     * @param type          The character type of the card.
     * @param discountValue The discount value provided by this card.
     */
    public CharacterCard(Era era, String id, List<IconType> icons, int minPlayer, String name, boolean isPickable, int prestigePoint, CharacterType type, int discountValue) {
        super(isPickable, minPlayer, type, era, id, name, prestigePoint);
        this.characterType = type;
        this.icons = icons;
        this.discountValue = discountValue;
    }

    /**
     * Defines the behavior when this card is acquired by a player.
     * Adds the card to the player's tribe.
     *
     * @param player The player acquiring the card.
     * @param board  The game board from which the card is acquired.
     */
    @Override
    public void getAcquiredBy(Player player, Board board) {
        player.getTribe().addCardToTribe(this, player);
    }

    /**
     * Gets the character type of this card.
     *
     * @return The {@link CharacterType} of the card.
     */
    public CharacterType getCharacterType() {
        return characterType;
    }

    /**
     * Gets the discount value provided by this card.
     *
     * @return The discount value.
     */
    public int getDiscount() {
        return this.discountValue;
    }

    /**
     * Gets an unmodifiable list of icons associated with this card.
     *
     * @return A list of {@link IconType}s.
     */
    @Override
    public List<IconType> getIcons() {
        return java.util.Collections.unmodifiableList(this.icons);
    }

    /**
     * Returns a formatted string representing the specific character type and its related bonus or discount.
     *
     * @return A string describing the character type.
     */
    @Override
    public String showType() {
        String name = switch (this.characterType) {
            case BUILDER -> "COSTRUTTORE (Sconto: " + this.discountValue + ")";
            case GATHERER -> "RACCOGLITORE (Sconto Cibo: 3)";
            case HUNTER -> "CACCIATORE";
            case SHAMAN -> "SCIAMANO";
        };
        return "PERSONAGGIO: " + name;
    }

    /**
     * Returns the general category type of this card.
     *
     * @return The string "Character".
     */
    @Override
    public String showTypeOfCard() {
        return "Character";
    }
}