package it.polimi.ingsw.mesosam05.server.network;

import it.polimi.ingsw.mesosam05.common.dto.BoardDTO;
import it.polimi.ingsw.mesosam05.common.dto.CardDTO;
import it.polimi.ingsw.mesosam05.common.dto.OfferTileDTO;
import it.polimi.ingsw.mesosam05.common.dto.PlayerDTO;
import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.board.OfferTile;
import it.polimi.ingsw.mesosam05.server.model.card.Card;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.card.character.CharacterCard;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Utility class responsible for translating Server Model objects into Data Transfer Objects (DTOs).
 * <p>
 * This class implements the <b>Mapper Pattern</b>, acting as a structural firewall between the
 * internal game logic and the network layer. By converting complex, mutable domain objects
 * (like {@link Board} and {@link Player}) into flat, immutable DTOs, it ensures that:
 * <ul>
 * <li>Clients cannot manipulate the server's internal state.</li>
 * <li>Serialization overhead is minimized by stripping away unnecessary backend logic and circular references.</li>
 * <li>Network bandwidth is optimized (e.g., using "Light" DTOs when full card data isn't needed).</li>
 * </ul>
 * </p>
 */
public class DTOMapper {

    /**
     * Converts a generic {@link Card} domain object into a safe {@link CardDTO}.
     * <p>
     * This method safely downcasts the generic card to extract specific properties
     * (like cost for Buildings and discounts for CharacterCards) that are normally hidden
     * behind the specific sub-classes.
     * </p>
     *
     * @param c The internal card model.
     * @return The corresponding lightweight {@link CardDTO}.
     */
    private static CardDTO toCardDTO(Card c) {
        int cost = (c instanceof Building) ? ((Building) c).getCost() : 0;

        int discount = 0;
        if (c instanceof CharacterCard) {
            discount = ((CharacterCard) c).getDiscount();
        }

        return new CardDTO(c.getId(), c.getPrestigePoint(), c.showType(), c.getIcons(), cost, c.showTypeOfCard(), discount);
    }

    /**
     * Captures the entire visible state of the game board and translates it into a {@link BoardDTO}.
     * <p>
     * It iterates through all active card rows (upper, lower, and buildings) and the offer track,
     * safely converting each element. It includes null-checks for the building rows to prevent
     * serialization errors if those lists are currently empty.
     * </p>
     *
     * @param b          The server's internal {@link Board} instance.
     * @param currentEra The current chronological {@link Era} of the game.
     * @return The serialized snapshot representation of the board.
     */
    public static BoardDTO toBoardDTO(Board b, Era currentEra) {
        List<CardDTO> up = new ArrayList<>();
        for (Card c : b.getListUp()) up.add(toCardDTO(c));

        List<CardDTO> low = new ArrayList<>();
        for (Card c : b.getListLow()) low.add(toCardDTO(c));

        List<CardDTO> buildUp = new ArrayList<>();
        if (b.getListBuildingsUpper() != null) {
            for (Card c : b.getListBuildingsUpper()) buildUp.add(toCardDTO(c));
        }

        List<CardDTO> buildLow = new ArrayList<>();
        if (b.getListBuildingsLower() != null) {
            for (Card c : b.getListBuildingsLower()) buildLow.add(toCardDTO(c));
        }

        List<OfferTileDTO> track = new ArrayList<>();
        for (OfferTile t : b.getOfferTrack()) {
            String owner = (t.getTotemOwner() != null) ? t.getTotemOwner().getName() : null;
            track.add(new OfferTileDTO(t.getFoodAmount(), t.getCardsFromUpperRow(), t.getCardsFromLowerRow(), owner, t.getTileLetter()));
        }

        return new BoardDTO(currentEra, up, low, track, buildUp, buildLow);
    }

    /**
     * Creates a comprehensive snapshot of all players, including their entire card collections.
     * <p>
     * This is an expensive operation and is typically used when clients need a full synchronization
     * (e.g., at the start of a round)
     * </p>
     *
     * @param players The list of internal {@link Player} models.
     * @return A list of heavily populated {@link PlayerDTO} objects.
     */
    public static List<PlayerDTO> toFullPlayerDTOs(List<Player> players) {
        List<PlayerDTO> dtos = new ArrayList<>();
        for (Player p : players) {
            List<CardDTO> cards = new ArrayList<>();
            for (Card c : p.getTribe().showAllCards()) cards.add(toCardDTO(c));
            dtos.add(new PlayerDTO(p.getName(), p.getColor(), p.getPoint(), p.getFood(), p.getTribe().discountOfBuildings(), cards));
        }
        return dtos;
    }

    /**
     * Creates an optimized snapshot of all players, containing only their vital statistics.
     * <p>
     * This method intentionally omits the player's card collection (passing an empty list).
     * It is used for frequent, small state updates (like food or score changes) to drastically
     * reduce network payload size and serialization overhead.
     * </p>
     *
     * @param players The list of internal {@link Player} models.
     * @return A list of lightweight {@link PlayerDTO} objects.
     */
    public static List<PlayerDTO> toLightPlayerDTOs(List<Player> players) {
        List<PlayerDTO> dtos = new ArrayList<>();
        for (Player p : players) {
            dtos.add(new PlayerDTO(p.getName(), p.getColor(), p.getPoint(), p.getFood(), p.getTribe().discountOfBuildings(), new ArrayList<>()));
        }
        return dtos;
    }

    /**
     * Converts a single player into a lightweight DTO representation.
     * <p>
     * Like {@link #toLightPlayerDTOs(List)}, this omits the card collection to save bandwidth,
     * typically used for rapid turn-change announcements.
     * </p>
     *
     * @param p The internal {@link Player} model.
     * @return A lightweight {@link PlayerDTO} object.
     */
    public static PlayerDTO toPlayerDTO(Player p) {
        PlayerDTO playerDTO = new PlayerDTO(p.getName(), p.getColor(), p.getPoint(), p.getFood(), p.getTribe().discountOfBuildings(), new ArrayList<>());
        return playerDTO;
    }
}