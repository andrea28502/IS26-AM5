package it.polimi.ingsw.mesosam05.server.model.services;

import it.polimi.ingsw.mesosam05.common.enumfile.EventType;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.card.TribeCard;
import it.polimi.ingsw.mesosam05.server.model.card.event.Event;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Manager class responsible for resolving game events at the end of a round.
 */
public class EventManager implements Serializable {

    /**
     * Resolves event cards present on the board for all players.
     * Separates and prioritizes the resolution order, ensuring Sustenance events
     * are processed after other event types.
     *
     * @param board        The game board containing the cards to be processed.
     * @param players      The list of players participating in the game.
     * @param currentRound The current round number, used to determine the applicable event source.
     */
    public static void resolveEvents(Board board, List<Player> players, int currentRound) {
        List<Event> otherEvents = new ArrayList<>();
        Event sustainment = null;

        //For the final era
        List<TribeCard> cardsToCheck = new ArrayList<>(board.getListLow());
        if (currentRound >= 10) {
            cardsToCheck.addAll(board.getListUp());
        }

        // checking the event
        for (TribeCard card : cardsToCheck) {
            if (card instanceof Event event) {
                if (event.getEvent() == EventType.SUSTENANCE) {
                    sustainment = event;
                } else {
                    otherEvents.add(event);
                }
            }
        }

        // all event resolved
        for (Event e : otherEvents) {
            e.onRoundEnd(players);
        }

        // sustainment is the last one
        if (sustainment != null) {
            sustainment.onRoundEnd(players);
        }
    }
}