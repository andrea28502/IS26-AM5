package it.polimi.ingsw.mesosam05.server.model.card.building;

import it.polimi.ingsw.mesosam05.common.enumfile.CharacterType;
import it.polimi.ingsw.mesosam05.server.model.player.Tribe;

/**
 * A concrete implementation of {@link BuildingEffect} dedicated to final scoring mechanics.
 * <p>
 * This class represents the <b>Strategy</b> for buildings that do not provide immediate
 * gameplay bonuses, but instead trigger exclusively at the end of the game to award
 * extra Prestige Points based on the player's final {@link Tribe} composition.
 * <br>
 * <b>Architectural Highlights:</b>
 * <ul>
 * <li><b>Hook Implementation:</b> It overrides only the {@link #getEndGamePoints(Tribe)} hook
 * from the base class, leaving event and action hooks empty. This keeps the execution pipeline clean.</li>
 * <li><b>Dynamic Evaluation:</b> It handles three distinct types of scoring rules (set collection,
 * character multipliers, and flat bonuses) dynamically based on its configuration, avoiding the need
 * for multiple separate classes.</li>
 * </ul>
 * </p>
 */
public class EndGameScoringEffect extends BuildingEffect {

    /**
     * The specific character class (e.g., BUILDER, SHAMAN) this effect multiplies, if applicable.
     * Will be {@code null} for effects that calculate sets or flat points.
     */
    private CharacterType target;

    /**
     * The number of Prestige Points awarded per instance of the target character.
     */
    private int pointsPerCard;

    /**
     * Constructs an End-Game Scoring Effect.
     *
     * @param id     The unique identifier mapping to the specific rule (e.g., "7", "16").
     * @param target The specific {@link CharacterType} to count, or {@code null} if not based on a single class.
     * @param points The multiplier value or flat point value to apply.
     */
    public EndGameScoringEffect(String id, CharacterType target, int points) {
        super(id);
        this.target = target;
        this.pointsPerCard = points;
    }

    /**
     * Calculates the final bonus Prestige Points awarded by this building at the end of the game.
     * <p>
     * <b>Scoring Logic Evaluated:</b>
     * <ul>
     * <li><b>IDs 15, 17, 19, 20:</b> Multipliers. Multiplies the total count of the {@code target} character by {@code pointsPerCard}.</li>
     * <li><b>ID 16:</b> Flat Bonus. Unconditionally awards exactly 25 points.</li>
     * </ul>
     * </p>
     *
     * @param t The player's final {@link Tribe} containing all drafted cards.
     * @return The total extra Prestige Points to be added to the player's final score.
     */
    @Override
    public int getEndGamePoints(Tribe t) {
        // Buildings 15, 17-21: Multiplier based on a specific character class (e.g., 4 points per Builder)
        if (target != null) {
            return t.numberOfCharacter(target) * pointsPerCard;
        }

        // Building 16: Flat 25-point reward
        if (effectId.equals("16")) {
            return 25;
        }

        // Fallback for unconfigured or unrecognized effects
        return 0;
    }
}
