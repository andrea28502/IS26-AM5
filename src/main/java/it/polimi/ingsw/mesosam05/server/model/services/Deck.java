package it.polimi.ingsw.mesosam05.server.model.services;

import it.polimi.ingsw.mesosam05.common.enumfile.Era;
import it.polimi.ingsw.mesosam05.common.enumfile.GameErrorCode;
import it.polimi.ingsw.mesosam05.common.exceptions.GameRuleException;
import it.polimi.ingsw.mesosam05.server.model.card.CardFactory;
import it.polimi.ingsw.mesosam05.server.model.card.TribeCard;
import it.polimi.ingsw.mesosam05.server.model.card.character.CharacterSupporter;
import it.polimi.ingsw.mesosam05.server.model.card.event.Event;
import it.polimi.ingsw.mesosam05.server.model.card.event.EventSupporter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Stack;

/**
 * Manages the deck of cards in the game. Handles drawing cards,
 * checking the number of remaining cards, and constructing the deck
 * based on the number of players and game configuration files.
 */
public class Deck implements Serializable {
    /**
     * The stack containing the collection of tribe cards.
     */
    private Stack<TribeCard> cards;

    /**
     * Constructs a new, empty deck.
     */
    public Deck() {
        this.cards = new Stack<>();
    }

    /**
     * Draws a specified number of cards from the top of the deck.
     *
     * @param numCards The number of cards to draw.
     * @return A list of the drawn tribe cards.
     */
    public List<TribeCard> drawCards(int numCards) {
        List<TribeCard> tribeCards = new ArrayList<>();

        if (cards.isEmpty()) {
            System.out.println("Warning: Deck is empty, cannot draw cards");
            return tribeCards;
        }

        int cardsToDraw = Math.min(numCards, cards.size());
        for (int i = 0; i < cardsToDraw; i++) {
            tribeCards.add(cards.pop());
        }

        if (cardsToDraw < numCards) {
            System.out.println("Warning: Only " + cardsToDraw + " cards available, requested " + numCards);
        }

        return tribeCards;
    }

    /**
     * Gets the number of cards currently remaining in the deck.
     *
     * @return The count of cards.
     */
    public int getRemainingCardsCount() {
        return cards.size();
    }

    /**
     * Retrieves the entire stack of cards in the deck.
     *
     * @return The stack of cards.
     */
    public Stack<TribeCard> getCards() {
        return cards;
    }

    /**
     * Sets the deck's card stack.
     *
     * @param cards The stack of cards to set.
     */
    public void setCards(Stack<TribeCard> cards) {
        this.cards = cards;
    }

    /**
     * Builds the deck by loading character and event configurations from JSON,
     * filtering by player count, organizing by era, shuffling, and stacking them.
     *
     * @param players The number of players in the game.
     * @return The constructed deck instance.
     * @throws IllegalArgumentException If the number of players is not between 2 and 5.
     */
    public Deck buildDeck(int players) throws IllegalArgumentException {
        if (players < 2 || players > 5) {
            throw new GameRuleException(GameErrorCode.INVALID_PLAYER_COUNT);
        }

        List<TribeCard> e1 = new ArrayList<>();
        List<TribeCard> e2 = new ArrayList<>();
        List<TribeCard> e3 = new ArrayList<>();
        List<TribeCard> e4 = new ArrayList<>();

        List<CharacterSupporter> characterSupporter = DeckLoader.loadCharacterDeck("/json/tribe_deck.json");
        for (CharacterSupporter b : characterSupporter) {
            if (players >= b.getMinPlayer()) {
                    TribeCard card = CardFactory.createCharacter(
                            b.getEra(), b.getIcons(), b.getMinPlayer(),
                            b.getCharacterType(), b.getPrestigePoint(), b.getDiscount(), b.getId()
                    );

                    if (b.getEra() == Era.ERA1) e1.add(card);
                    else if (b.getEra() == Era.ERA2) e2.add(card);
                    else if (b.getEra() == Era.ERA3) e3.add(card);

            }
        }

        List<EventSupporter> eventSupporters = DeckLoader.loadEventDeck("/json/event_deck.json");
        for (EventSupporter b : eventSupporters) {
            Event eventCard = CardFactory.createEvent(b.getEra(), b.getEvent(), b.getId());

            if (b.getEra() == Era.ERA1) e1.add(eventCard);
            else if (b.getEra() == Era.ERA2) e2.add(eventCard);
            else if (b.getEra() == Era.ERA3) e3.add(eventCard);
            else if (b.getEra() == Era.FINALERA) e4.add(eventCard);
        }

        Collections.shuffle(e1);
        Collections.shuffle(e2);
        Collections.shuffle(e3);
        Collections.shuffle(e4);

        Stack<TribeCard> deck = new Stack<>();
        deck.addAll(e4);
        deck.addAll(e3);
        deck.addAll(e2);
        deck.addAll(e1);

        this.cards = deck;
        return this;
    }
}