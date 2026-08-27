package it.polimi.ingsw.mesosam05.common.network;

import it.polimi.ingsw.mesosam05.common.dto.BoardDTO;
import it.polimi.ingsw.mesosam05.common.dto.PlayerDTO;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface VirtualClientRMI extends Remote {

    // --- NOTIFY (Broadcast) ---

    void onGameStarted(BoardDTO initialBoard, List<PlayerDTO> players) throws RemoteException;
    void onBoardUpdated(BoardDTO board, List<PlayerDTO> players) throws RemoteException;
    void onRoundChanged(int round, BoardDTO board, List<PlayerDTO> players) throws RemoteException;
    void onTurnChanged(PlayerDTO activePlayer) throws RemoteException;

    // --- NOTIFY (Unicast) ---

    void onTotemTurn() throws RemoteException;
    void onDraftTurn() throws RemoteException;

    // --- COMUNICATION ---

    void showErrorMessage(String message) throws RemoteException;
    void onGameOver(List<PlayerDTO> finalRankings) throws RemoteException;

    // --- NETWORK CHECK ---

    void pingClient() throws RemoteException;

    // --- LOBBY EXTRA ---

    void onPlayerCountChanged(int newCount) throws RemoteException;
    void onServerLoginResponse(boolean loginResponse) throws RemoteException;
    void onTotemColorsUpdated(java.util.Map<String, String> colors) throws RemoteException;
}