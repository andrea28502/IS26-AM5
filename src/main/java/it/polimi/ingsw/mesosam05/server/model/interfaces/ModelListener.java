package it.polimi.ingsw.mesosam05.server.model.interfaces;

import it.polimi.ingsw.mesosam05.server.model.GameModel;
import it.polimi.ingsw.mesosam05.server.model.board.Board;
import it.polimi.ingsw.mesosam05.server.model.board.OfferTile;
import it.polimi.ingsw.mesosam05.server.model.card.Card;
import it.polimi.ingsw.mesosam05.server.model.card.TribeCard;
import it.polimi.ingsw.mesosam05.server.model.player.Player;

import java.util.List;

public interface ModelListener {
    default void onGameStarted(Board initialBoard, List<Player> players){};

    default void onPhaseChanged(){}

     default void onTurnChanged(Player activePlayer){}

     default void onRoundChanged(Board b, GameModel gameModel){}

     default void onBoardUpdated(Board board, List<Player> players){};

     default void onGameOver(List<Player> winners){}

     default void onCardDraw(Player p, Card c, int slotIndex){}

     default void onTotemDecision(Player p, OfferTile t){}

     default void onResolveEvent(TribeCard event, List<Player> players){}

     default void onResourceChanged(Player p){}

     default void onIllegalMove(String message){}

    default void onPlayerCountChanged(int newCount){}

    default void onServerLoginResponse(boolean loginResponse){}
}