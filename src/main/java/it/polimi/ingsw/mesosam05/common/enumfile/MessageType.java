package it.polimi.ingsw.mesosam05.common.enumfile;

public enum MessageType {
    // Da Server a Client
    GAME_STARTED,
    BOARD_UPDATED,
    ROUND_CHANGED,
    TOTEM_TURN,
    DRAFT_TURN,
    GAME_OVER,
    ERROR_MESSAGE,
    PING,
    LOBBY_UPDATE,
    WAITING_FOR_TURN,
    NEXT_PLAYER,
    LOGIN_RESPONSE,
    UPDATE_TOTEM_COLORS,

    // Da Client a Server
    JOIN_OR_CREATE,
    START_GAME,
    PLACE_TOTEM,
    RESOLVE_DRAFT,
    CHOOSE_TOTEM_COLOR,
    GET_AVAILABLE_ROOMS,
}
