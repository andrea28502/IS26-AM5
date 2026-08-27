package it.polimi.ingsw.mesosam05.server.model.services;

import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.server.model.card.Card;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.player.Player;
import it.polimi.ingsw.mesosam05.server.model.player.Tribe;

import java.io.Serializable;
import java.util.List;

/**
 * Service class responsible for calculating final scores at the end of the game
 * and determining the ranking of players based on defined game rules.
 */
public class ScoreManager implements Serializable {

    /**
     * Calculates points derived from Builder characters.
     * Formula: Sum of prestige points of all Builders.
     * If the player owns Building "12", these points are doubled.
     *
     * @param tribe The player's tribe.
     * @return The total points from Builders.
     */
    public static int calculateBuilderPoints(Tribe tribe) {
        int tmp = 0;
        List<Card> builders = tribe.obtainCharacter(CharacterType.BUILDER);
        if (builders != null) {
            for (Card card : builders) {
                tmp += card.getPrestigePoint();
            }
        }
        return tribe.hasBuilding("12") ? tmp * 2 : tmp;
    }

    /**
     * Calculates points derived from constructed Buildings.
     * Includes base points and any end-game bonus points provided by building effects.
     *
     * @param tribe The player's tribe.
     * @return The total points from Buildings.
     */
    public static int calculateBuildingPoints(Tribe tribe) {
        int total = 0;
        for (Building b : tribe.getBuildings()) {
            total += b.getPrestigePoint();
            if (b.getEffect() != null) {
                total += b.getEffect().getEndGamePoints(tribe);
            }
        }
        return total;
    }

    /**
     * Aggregates all scores to determine the final total for a player.
     *
     * @param player The player to evaluate.
     * @return The total final score.
     */
    public static int calculateFinalPoints(Player player) {
        int score = player.getPoint();
        Tribe tribe = player.getTribe();

        score += calculateBuilderPoints(tribe);
        score += calculateBuildingPoints(tribe);

        return score;
    }

    /**
     * Ranks all players based on their final score.
     * Ties are broken by the amount of food held by the player.
     *
     * @param players The list of players in the game.
     * @return A sorted list of players from the winner down to the last place.
     */
    public static List<Player> calculateWinners(List<Player> players) {
        List<Player> rankings = new java.util.ArrayList<>(players);

        //point calculation
        for (Player p : rankings) {
            int finalScore = calculateFinalPoints(p);
            p.setPoint(finalScore);
        }

        //creation of the final rank
        rankings.sort((p1, p2) -> {
            int score1 = p1.getPoint();
            int score2 = p2.getPoint();

            if (score1 != score2) {
                return Integer.compare(score2, score1);
            }
            // draw exception
            return Integer.compare(p2.getFood(), p1.getFood());
        });

        return rankings;
    }
}