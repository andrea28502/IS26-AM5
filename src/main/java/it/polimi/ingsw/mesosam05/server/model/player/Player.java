package it.polimi.ingsw.mesosam05.server.model.player;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;

import java.io.Serializable;

/**
 * Represents a player in the game, managing their resources, prestige points,
 * tribe composition, and connection status.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class Player implements Serializable {
    private String name;
    private int point;
    private int food;
    private PlayerColor color;
    private Tribe tribe;
    private boolean online = true;

    /**
     * Default constructor for serialization.
     */
    public Player(){}

    /**
     * Constructs a new player with a name and color, initializing their tribe and starting resources.
     *
     * @param name  The player's name.
     * @param color The player's assigned color.
     */
    public Player(String name, PlayerColor color){
        this.name = name;
        this.color = color;
        this.tribe = new Tribe();
        this.point = 0;
        this.food = 0;
    }

    /**
     * Gets the player's name.
     *
     * @return The name of the player.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the player's name.
     *
     * @param name The name to set.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the player's current prestige points.
     *
     * @return The current prestige points.
     */
    public int getPoint() {
        return point;
    }

    /**
     * Sets the player's prestige points.
     *
     * @param point The points to set.
     */
    public void setPoint(int point) {
        this.point = point;
    }

    /**
     * Gets the player's current food resource count.
     *
     * @return The current food count.
     */
    public int getFood() {
        return this.food;
    }

    /**
     * Sets the player's food resource count.
     *
     * @param food The food count to set.
     */
    public void setFood(int food) {
        this.food = food;
    }

    /**
     * Gets the player's color.
     *
     * @return The {@link PlayerColor}.
     */
    public PlayerColor getColor() {
        return color;
    }

    /**
     * Sets the player's color.
     *
     * @param color The color to set.
     */
    public void setColor(PlayerColor color) {
        this.color = color;
    }

    /**
     * Gets the player's tribe.
     *
     * @return The {@link Tribe} instance.
     */
    public Tribe getTribe() {
        return tribe;
    }

    /**
     * Sets the player's tribe.
     *
     * @param tribe The tribe to set.
     */
    public void setTribe(Tribe tribe) {
        this.tribe = tribe;
    }

    /**
     * Checks if the player is currently online.
     *
     * @return True if online, false otherwise.
     */
    public boolean isOnline() {
        return online;
    }

    /**
     * Sets the player's online status.
     *
     * @param online The online status to set.
     */
    public void setOnline(boolean online) {
        this.online = online;
    }

    /**
     * Modifies the player's food resources. If the modification results in a negative value,
     * the deficiency is converted into a penalty deducted from the player's prestige points.
     *
     * @param amount  The amount of food to modify (positive or negative).
     * @param penalty The penalty value per missing unit of food.
     */
    public void modifyFood (int amount, int penalty) {
        if(this.food + amount < 0){
            amount = amount - this.food;
            this.point += penalty * amount;
            this.food = 0;
        }
        else{
            this.food += amount;
        }
    }

    /**
     * Modifies the player's prestige points.
     *
     * @param amount The number of points to add or remove.
     */
    public void modifyPoint(int amount) {
        this.point += amount;
    }

    /**
     * Checks equality based on player name.
     *
     * @param o The object to compare with.
     * @return True if the objects are equal, false otherwise.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Player player = (Player) o;
        return name != null && name.equals(player.name);
    }

    /**
     * Generates a hash code for the player based on their name.
     *
     * @return The hash code.
     */
    @Override
    public int hashCode() {
        return name != null ? name.hashCode() : 0;
    }
}