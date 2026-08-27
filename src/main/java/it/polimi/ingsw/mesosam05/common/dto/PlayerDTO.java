package it.polimi.ingsw.mesosam05.common.dto;

import it.polimi.ingsw.mesosam05.common.enumfile.PlayerColor;

import java.io.Serializable;
import java.util.List;

/**
 * Data Transfer Object (DTO) representing the state of a specific player.
 * <p>
 * This class encapsulates all the public information about a player (their identity, chosen color,
 * current resources, score, and owned cards) required by the client to render the User Interface.
 * By implementing {@link Serializable}, this lightweight object can be safely transmitted over
 * the network, providing the client with a secure, disconnected snapshot of the server's internal Player model.
 * </p>
 */
public class PlayerDTO implements Serializable {
    private String name;
    private PlayerColor color;
    private int point;
    private int food;
    private int discount;
    private List<CardDTO> cards;

    /**
     * Constructs a new PlayerDTO with the current state of the player.
     *
     * @param name     The username or nickname of the player.
     * @param color    The {@link PlayerColor} representing the player's chosen totem color.
     * @param point    The player's current total of prestige (victory) points.
     * @param food     The player's current amount of food resources.
     * @param discount The accumulated food discount the player has for constructing buildings.
     * @param cards    A list of {@link CardDTO} representing the tribe (characters, events, buildings) owned by the player.
     */
    public PlayerDTO(String name, PlayerColor color, int point, int food, int discount, List<CardDTO> cards) {
        this.name = name;
        this.color = color;
        this.point = point;
        this.food = food;
        this.discount = discount;
        this.cards = cards;
    }

    /**
     * Retrieves the username of the player.
     *
     * @return The player's name as a {@link String}.
     */
    public String getNickname() { return name; }

    /**
     * Retrieves the totem color assigned to this player.
     *
     * @return The {@link PlayerColor} enum value.
     */
    public PlayerColor getColor() { return color; }

    /**
     * Retrieves the current prestige points of the player.
     *
     * @return The player's score as an integer.
     */
    public int getScore() { return point; }

    /**
     * Retrieves the current amount of food held by the player.
     *
     * @return The amount of food resources.
     */
    public int getFood() { return food; }

    /**
     * Retrieves the accumulated building cost discount provided by the player's tribe.
     *
     * @return The discount value as an integer.
     */
    public int getDiscount() { return discount; }

    /**
     * Retrieves the list of cards currently owned by the player.
     *
     * @return A {@link List} of {@link CardDTO} representing the player's gathered cards and buildings.
     */
    public List<CardDTO> getCards() { return cards; }
}