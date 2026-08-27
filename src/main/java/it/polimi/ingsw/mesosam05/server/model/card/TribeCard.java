package it.polimi.ingsw.mesosam05.server.model.card;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.IconType;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.io.Serializable;
import java.util.List;

/**
 * Represents a card that can be part of a player's tribe.
 * Extends the abstract {@link Card} class and provides additional attributes
 * related to character types and playability requirements.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class TribeCard extends Card implements Serializable {

    /**
     * The character type associated with this card.
     */
    private CharacterType typeC;

    /**
     * The minimum number of players required for this card to be present in the game.
     */
    private int minPlayer;

    /**
     * Indicates whether the card is currently available to be picked.
     */
    private boolean isPickable;

    /**
     * Constructs a TribeCard with an identifier and prestige points.
     *
     * @param id The unique identifier of the card.
     * @param pp The prestige points value.
     */
    public TribeCard(String id, int pp){
        super(id, pp);
    }

    /**
     * Default constructor for serialization.
     */
    public TribeCard(){}

    /**
     * Constructs a fully initialized TribeCard.
     *
     * @param isPickable    Indicates if the card is pickable.
     * @param minPlayer     The minimum number of players required.
     * @param typeC         The character type.
     * @param era           The era of the card.
     * @param id            The unique identifier of the card.
     * @param name          The name of the card.
     * @param prestigePoint The prestige points value.
     */
    public TribeCard(boolean isPickable, int minPlayer, CharacterType typeC, Era era, String id, String name, int prestigePoint) {
        super(era, id, name, prestigePoint);
        this.typeC = typeC;
        this.minPlayer = minPlayer;
        this.isPickable = isPickable;
    }

    /**
     * Gets the minimum player requirement.
     *
     * @return The minimum number of players.
     */
    public int getMinPlayer() {
        return minPlayer;
    }

    /**
     * Returns the type description of the card.
     *
     * @return A string representing the type.
     */
    @Override
    public String showType() { return ""; };

    /**
     * Performs logic at the end of a round.
     *
     * @param players The list of players in the game.
     */
    public void onRoundEnd(List<Player> players){

    }

    /**
     * Gets the character type associated with this card.
     *
     * @return The {@link CharacterType}.
     */
    public CharacterType getCharacterType() {
        return this.typeC;
    }

    /**
     * Checks if the card is pickable.
     *
     * @return True if the card can be picked, false otherwise.
     */
    public boolean isPickable() {
        return isPickable;
    }

    /**
     * Defines logic for when the card is acquired by a player.
     *
     * @param player The player acquiring the card.
     * @param board  The game board.
     */
    @Override
    public void getAcquiredBy(Player player, Board board) { }

    /**
     * Gets the list of icons associated with the card.
     *
     * @return A list of {@link IconType}s, or null.
     */
    public List<IconType> getIcons(){
        return null;
    }
}
