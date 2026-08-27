package it.polimi.ingsw.mesosam05.common.enumfile;

public enum GameErrorCode {

    PLAYER_NOT_FOUND("Giocatore non trovato."),
    GAME_NOT_FOUND("Partita non trovata."),
    INVALID_PLAYER_COLOR("Colore giocatore non valido."),
    INVALID_PLAYER_COUNT("Numero giocatori non valido."),
    LOGIN_REJECTED("Login fallito."),
    INVALID_NICKNAME("Nickname non valido."),
    NAME_ALREADY_LOGGED("Usa un nome univoco e non già presente nella lobby"),

    // Errori di Turno e Stato
    NOT_YOUR_TURN("Non è il tuo turno."),
    PHASE_NOT_VALID("Azione non permessa in questa fase del gioco."),
    EMPTY_DRAFT("Non puoi saltare il turno. Inserisci gli indici delle carte!"),
    WRONG_DRAFT_AMOUNT("Devi pescare il numero esatto di carte indicato dalla tua tessera Totem!"),

    // Errori di Draft (Carte)
    DUPLICATE_PICK("Non puoi pescare la stessa carta due volte!"),
    INVALID_UPPER_PICK("Scelta fila superiore non valida o carta non pescabile."),
    INVALID_LOWER_PICK("Scelta fila inferiore non valida o carta non pescabile."),
    INVALID_BUILDING_PICK("Edificio non valido o già acquistato."),
    TOO_MANY_CARDS("Stai cercando di pescare più carte di quelle consentite dalla tua tessera!"),

    // Errori di Risorse (Economia)
    NOT_ENOUGH_FOOD("Non hai abbastanza cibo per completare questa azione."),

    // Errori Plancia (Totem)
    TILE_ALREADY_OCCUPIED("Questa tessera offerta è già occupata da un altro giocatore."),
    INVALID_TILE_INDEX("Indice della tessera offerta non valido.");

    private final String message;

    GameErrorCode(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
