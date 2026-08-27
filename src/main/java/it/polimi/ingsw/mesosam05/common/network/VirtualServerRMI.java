package it.polimi.ingsw.mesosam05.common.network;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface VirtualServerRMI extends Remote {

    void joinOrCreateGame(String username, String gameName, boolean isNewGame, VirtualClientRMI clientCallback) throws RemoteException;

    void startGame(String username) throws RemoteException;

    void ping() throws RemoteException;

    void totemPlacement(String username, int tileIndex) throws RemoteException;

    void resolveTileDraft(String username, List<Integer> upperPicks, List<Integer> lowerPicks, List<Integer> buildingPicks) throws RemoteException;

    void chooseTotemColor(String username, String color) throws RemoteException;

    List<String> getAvailableRooms() throws RemoteException;
}
