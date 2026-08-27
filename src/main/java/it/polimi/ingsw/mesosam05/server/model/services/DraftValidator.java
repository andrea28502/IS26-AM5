package it.polimi.ingsw.mesosam05.server.model.services;

import it.polimi.ingsw.mesosam05.common.enumfile.GameErrorCode;
import it.polimi.ingsw.mesosam05.common.exceptions.GameRuleException;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.board.OfferTile;
import it.polimi.ingsw.mesosam05.server.model.card.Card;
import it.polimi.ingsw.mesosam05.server.model.card.building.Building;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.util.HashSet;
import java.util.List;

/**
 * Validator class responsible for checking the validity of draft choices made by players.
 * It ensures that players pick the correct number of cards and have the resources required for their choices.
 */
public class DraftValidator {

    /**
     * Validates the current game phase and retrieves the active offer tile associated with the player.
     *
     * @param board        The game board.
     * @param player       The player performing the action.
     * @param currentPhase The current phase of the game.
     * @return The active {@link OfferTile} for the player, or null if not found.
     * @throws GameRuleException If the current phase is not valid.
     */
    public static OfferTile validateAndGetActiveTile(Board board, Player player, int currentPhase) {
        if (currentPhase != 2) {
            throw new GameRuleException(GameErrorCode.PHASE_NOT_VALID);
        }
        for (OfferTile tile : board.getOfferTrack()) {
            if (tile.getTotemOwner() != null && tile.getTotemOwner().equals(player)) {
                return tile;
            }
        }
        return null;
    }

    /**
     * Validates the player's draft picks against game rules, checking for correct quantities,
     * duplicate picks, validity of indices, and sufficient food resources.
     *
     * @param board         The game board.
     * @param player        The player performing the draft.
     * @param activeTile    The active offer tile assigned to the player.
     * @param upperPicks    The list of indices for upper row picks.
     * @param lowerPicks    The list of indices for lower row picks.
     * @param buildingPicks The list of indices for building picks.
     * @throws GameRuleException If draft rules are violated (e.g., too many/few cards, insufficient resources, duplicate picks).
     */
    public static void validateDraftPicks(Board board, Player player, OfferTile activeTile,
                                          List<Integer> upperPicks, List<Integer> lowerPicks, List<Integer> buildingPicks) {

        int requestedUpper = activeTile.getCardsFromUpperRow();
        if (player.getTribe().hasBuilding("110")) {
            requestedUpper++;
        }
        int requestedLower = activeTile.getCardsFromLowerRow();

        int upperBuildingsSize = board.getListBuildingsUpper() != null ? board.getListBuildingsUpper().size() : 0;
        int lowerBuildingsSize = board.getListBuildingsLower() != null ? board.getListBuildingsLower().size() : 0;

        int actualUpperPicks = upperPicks.size();
        int actualLowerPicks = lowerPicks.size();

        if (buildingPicks != null) {
            for (int bIndex : buildingPicks) {
                if (bIndex > 0 && bIndex <= upperBuildingsSize) {
                    actualUpperPicks++;
                } else if (bIndex > upperBuildingsSize && bIndex <= upperBuildingsSize + lowerBuildingsSize) {
                    actualLowerPicks++;
                }
            }
        }

        // calculate the building resource discount once to reuse it across conditions
        int discount = player.getTribe().discountOfBuildings();

        // upper row check
        if (actualUpperPicks > requestedUpper) {
            throw new GameRuleException(GameErrorCode.TOO_MANY_CARDS);
        }
        if (actualUpperPicks < requestedUpper) {
            // verify if there is at least one affordable building in the upper row
            boolean canAffordUpperBuilding = false;
            if (board.getListBuildingsUpper() != null) {
                for (Card c : board.getListBuildingsUpper()) {
                    if (c instanceof Building b && player.getFood() >= Math.max(0, b.getCost() + discount)) {
                        canAffordUpperBuilding = true;
                        break;
                    }
                }
            }

            // throw an exception only if available cards were left behind or if an affordable building can be bought
            if (upperPicks.size() < board.NumOfPickableUpCard() || canAffordUpperBuilding) {
                throw new GameRuleException(GameErrorCode.WRONG_DRAFT_AMOUNT);
            }
        }

        // lower row check
        if (actualLowerPicks > requestedLower) {
            throw new GameRuleException(GameErrorCode.TOO_MANY_CARDS);
        }
        if (actualLowerPicks < requestedLower) {
            // verify if there is at least one affordable building
            boolean canAffordLowerBuilding = false;
            if (board.getListBuildingsLower() != null) {
                for (Card c : board.getListBuildingsLower()) {
                    if (c instanceof Building b && player.getFood() >= Math.max(0, b.getCost() + discount)) {
                        canAffordLowerBuilding = true;
                        break;
                    }
                }
            }

            // throw an exception only if available cards were left behind or if an affordable building can be bought
            if (lowerPicks.size() < board.NumOfPickableLowCard() || canAffordLowerBuilding) {
                throw new GameRuleException(GameErrorCode.WRONG_DRAFT_AMOUNT);
            }
        }

        if (new HashSet<>(upperPicks).size() < upperPicks.size() ||
                new HashSet<>(lowerPicks).size() < lowerPicks.size()) {
            throw new GameRuleException(GameErrorCode.DUPLICATE_PICK);
        }

        if (buildingPicks != null && new HashSet<>(buildingPicks).size() < buildingPicks.size()) {
            throw new GameRuleException(GameErrorCode.INVALID_BUILDING_PICK);
        }

        for (int i : upperPicks) {
            if (i < 1 || i > board.getListUp().size() || !board.getListUp().get(i - 1).isPickable()) {
                throw new GameRuleException(GameErrorCode.INVALID_UPPER_PICK);
            }
        }

        for (int i : lowerPicks) {
            if (i < 1 || i > board.getListLow().size() || !board.getListLow().get(i - 1).isPickable()) {
                throw new GameRuleException(GameErrorCode.INVALID_LOWER_PICK);
            }
        }

        if (buildingPicks != null && !buildingPicks.isEmpty()) {
            List<Card> testBuildings = board.pickBuildingCard(buildingPicks);
            int totalCost = 0;
            for (Card c : testBuildings) {
                if (c instanceof Building b) {
                    totalCost += Math.max(0, b.getCost() + discount);
                }
            }
            if (player.getFood() < totalCost) {
                throw new GameRuleException(GameErrorCode.NOT_ENOUGH_FOOD);
            }
        }
    }
}