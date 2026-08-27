package it.polimi.ingsw.mesosam05.server.model.board;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.mesosam05.server.model.card.Card;
import it.polimi.ingsw.mesosam05.server.model.card.TribeCard;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.interfaces.ModelInterface;
import it.polimi.ingsw.mesosam05.server.model.interfaces.ModelListener;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents the central shared game board within the Server's Domain Model.
 * <p>
 * The {@code Board} is the central repository of all publicly available drafted resources
 * during a game round. It holds the upper and lower rows of Tribe and Building cards,
 * the Totem Offer Track, and calculates the turn resolution order.
 * <br>
 * <b>Architectural Highlights:</b>
 * <ul>
 * <li><b>Persistence Ready:</b> It implements {@link Serializable} and uses Jackson annotations
 * ({@code @JsonIgnoreProperties}) to ensure the board state can be safely serialized to disk
 * for server crash recovery without breaking on missing or updated fields.</li>
 * <li><b>Unified State Management:</b> By concentrating all board mutations (drafting, shifting,
 * clearing) here, it ensures that when the controller triggers a change, the model remains strictly consistent.</li>
 * </ul>
 * </p>
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Board implements ModelInterface, ModelListener, Serializable {
    private List<TribeCard> listUp;
    private List<OfferTile> offerTrack;
    private List<TribeCard> listLow;
    private List<Building> listBuildings;
    private List<Player> turnOrderTile;
    private List<Building> listBuildingsLower;
    private List<Building> listBuildingsUpper;
    private OfferBase offerBase;

    /**
     * Constructs a new empty game board.
     * <p>
     * Initializes all lists to prevent {@link NullPointerException}s during game setup,
     * ensuring the persistence engine and the game controller have safe, initialized references.
     * </p>
     */
    public Board() {
        this.listUp = new ArrayList<>();
        this.offerTrack = new ArrayList<>();
        this.listLow = new ArrayList<>();
        this.listBuildings = new ArrayList<>();
        this.turnOrderTile = new ArrayList<>();
        this.listBuildingsLower = new ArrayList<>();
        this.listBuildingsUpper = new ArrayList<>();
        this.offerBase = new OfferBase();
    }

    /**
     * Extracts a list of selected Tribe cards from the board based on a unified indexing protocol.
     * <p>
     * <b>Indexing Protocol:</b> The client sends a 1-based index where:
     * <ul>
     * <li>Positive integers (1, 2, 3...) represent cards in the Upper Row.</li>
     * <li>Negative integers (-1, -2, -3...) represent cards in the Lower Row.</li>
     * </ul>
     * This provides a clean way to transmit a single list of choices over the network
     * while internally routing the drafts to the correct sub-lists.
     * </p>
     *
     * @param position A list of integers representing the chosen card locations.
     * @return A list of the physically removed {@link Card} objects.
     * @throws IllegalArgumentException If an index is out of bounds or if the targeted card is not legally pickable.
     */
    @Override
    public List<Card> pickTribeCard(List<Integer> position) throws IllegalArgumentException {
        List<Card> tmp = new ArrayList<>();

        for(Integer i:position){
            if(i>listUp.size() || -1*i>listLow.size()) throw new IllegalArgumentException();
            if(i>0){
                if (!listUp.get(i - 1).isPickable()) {
                    throw new IllegalArgumentException("Attento, non la puoi pescare! Pescane un'altra.");
                }
                tmp.add(listUp.get(i-1));
            }
            else if(i<0){
                if(!listLow.get(-1*i-1).isPickable()) throw new IllegalArgumentException();
                tmp.add(listLow.get(-1*i-1));
            }
        }

        // Physically remove the successfully drafted cards from the board rows
        for (Card card : tmp) {
            listUp.remove(card);
            listLow.remove(card);
        }
        return tmp;
    }

    /**
     * Extracts a list of selected Building cards from the board.
     * <p>
     * <b>Virtual Abstraction:</b> To simplify the client's indexing request, this method
     * temporarily merges the upper and lower building rows into a single virtual list.
     * The client can simply request index 1, 2, 3, etc., without needing to know which
     * physical row the building resides in.
     * </p>
     *
     * @param position A list of 1-based integers representing the chosen buildings.
     * @return A list of the drafted {@link Card} objects.
     */
    @Override
    public List<Card> pickBuildingCard(List<Integer> position) {
        List<Card> tmp = new ArrayList<>();

        // Create a unified virtual list to easily map the client's requested index
        List<Building> availableBuildings = new ArrayList<>();
        availableBuildings.addAll(listBuildingsUpper);
        availableBuildings.addAll(listBuildingsLower);

        for (Integer i : position) {
            if (i > 0 && i <= availableBuildings.size()) {
                tmp.add(availableBuildings.get(i - 1));
            }
        }

        // The physical removal of the building from the board array is handled
        // internally by the Building.getAcquiredBy() logic during resolution.
        return tmp;
    }

    /**
     * Shifts the remaining tribe cards downwards at the end of a round.
     * <p>
     * The remaining cards in the Upper Row drop down to form the new Lower Row,
     * while a fresh batch of cards (provided as a parameter) populates the Upper Row.
     * </p>
     *
     * @param cards The new list of Tribe cards drawn from the deck to populate the upper row.
     */
    public void shiftCards(List<TribeCard> cards) {
        setListLow(new ArrayList<>(getListUp()));
        setListUp(new ArrayList<>(cards));
    }

    /**
     * Resolves a single offer tile, recording the player's turn order for the next round
     * and awarding any base food bonuses.
     *
     * @param t The {@link OfferTile} being resolved.
     * @return The amount of bonus food awarded (>0 if it was a bonus space, 0 otherwise).
     */
    public int nextPlayerTurn(OfferTile t){
        turnOrderTile.add(t.getTotemOwner());
        int index = turnOrderTile.size() - 1;
        int maxIndex = offerBase.getFoodList().size();
        int foodToAdd = (index < maxIndex) ? offerBase.getFoodList().get(index) : 0;

        t.getTotemOwner().modifyFood(foodToAdd, 2);
        t.setTotemOwner(null);

        return foodToAdd;
    }

    /**
     * Sweeps the entire offer track at the end of the placement phase, resolving all
     * occupied tiles to establish the final drafting order and award bonuses.
     */
    public void processAllPlayerTurns() {
        for (OfferTile t : this.offerTrack) {
            if (!t.isAvailable()) {
                this.nextPlayerTurn(t);
            }
        }
    }

    /**
     * Calculates the number of valid, pickable cards currently in the upper row.
     *
     * @return The count of available upper cards.
     */
    public int NumOfPickableUpCard(){
        int count = 0;
        for(TribeCard card : listUp) if(card.isPickable()) count++;
        return count;
    }

    /**
     * Calculates the number of valid, pickable cards currently in the lower row.
     *
     * @return The count of available lower cards.
     */
    public int NumOfPickableLowCard(){
        int count = 0;
        for(TribeCard card : listLow) if(card.isPickable()) count++;
        return count;
    }

    public void setOfferTrack(List<OfferTile> offerTrack) { this.offerTrack = offerTrack; }

    public void setOfferBase(OfferBase offerBase) { this.offerBase = offerBase; }

    public List<Player> getTurnOrderTile() { return this.turnOrderTile; }

    public List<Building> getListBuildingsLower(){ return this.listBuildingsLower; }

    public List<Building> getListBuildingsUpper(){
        return this.listBuildingsUpper;
    }

    public void setListBuildings(List<Building> listBuildings) {
        this.listBuildings = listBuildings;
    }

    public List<TribeCard> getListUp(){ return this.listUp; }

    public List<TribeCard> getListLow(){ return this.listLow; }

    public void setListUp(List<TribeCard> listUp) { this.listUp = listUp; }

    public void setListLow(List<TribeCard> listLow) { this.listLow = listLow; }

    public List<OfferTile> getOfferTrack() { return this.offerTrack; }

    public void setTurnOrderTile(List<Player> players){ this.turnOrderTile = players; }

    /**
     * Clears the recorded turn order list to prepare for a new round.
     */
    public void resetTurnOrder() {
        this.turnOrderTile.clear();
    }
}