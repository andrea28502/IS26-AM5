package it.polimi.ingsw.mesosam05.common.network;

import it.polimi.ingsw.mesosam05.common.dto.BoardDTO;
import it.polimi.ingsw.mesosam05.common.dto.PlayerDTO;
import it.polimi.ingsw.mesosam05.server.model.interfaces.ModelListener;

import java.util.List;

public interface VirtualClient extends ModelListener {

    void onGameStarted(BoardDTO board, List<PlayerDTO> players);

    void onBoardUpdated(BoardDTO board, List<PlayerDTO> players);

    void onRoundChanged(int round, BoardDTO board, List<PlayerDTO> players);

    void onTotemTurn();

    void onDraftTurn();

    void onGameOverDTO(List<PlayerDTO> winners);

    void showErrorMessage(String message);

    boolean pingClient();

    void onPlayerCountChanged(int newCount);

    void onTurnChanged(PlayerDTO activePlayer);

    void onServerLoginResponse(boolean loginResponse);

    void onTotemColorsUpdated(java.util.Map<String, String> colors);
}