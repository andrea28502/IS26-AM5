package it.polimi.ingsw.mesosam05.server.model.interfaces;

import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.card.Card;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.util.List;

public interface ModelInterface {

    default void setUpGame(List<Player> players){};

    default List<Player> calculateFinalScore(){return null;};

    default List<Card> resolveAction(Player p, Board b){return null;};

    default List<Card> pickTribeCard(List<Integer> position){return null;};

    default List<Card> pickBuildingCard(List<Integer> position){return null;};


}
