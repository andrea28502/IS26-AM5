package it.polimi.ingsw.mesosam05.common.exceptions;

import it.polimi.ingsw.mesosam05.common.enumfile.GameErrorCode;

/**
 * Custom unchecked exception representing a violation of the game's core business logic or rules.
 * <p>
 * This exception is thrown by the server-side model whenever a player attempts an invalid action
 * (e.g., placing a totem out of turn, drafting cards they cannot afford, or selecting an occupied tile).
 * By extending {@link RuntimeException}, it prevents the codebase from being cluttered with boilerplate
 * {@code throws} declarations, while still allowing the controller layer to intercept the error.
 * <br>
 * Furthermore, by coupling the exception with a strongly-typed {@link GameErrorCode}, it ensures
 * that error handling is programmatic and localized, allowing the server to safely transmit the precise
 * error message back to the client's User Interface.
 * </p>
 */
public class GameRuleException extends RuntimeException {

    /**
     * The specific, strongly-typed error code identifying the game rule violation.
     */
    private final GameErrorCode errorCode;

    /**
     * Constructs a new {@code GameRuleException} based on the provided error code.
     * <p>
     * The constructor automatically extracts the human-readable error message from the
     * {@link GameErrorCode} enum and passes it to the {@code RuntimeException} superclass,
     * ensuring that standard logging mechanisms capture the descriptive text.
     * </p>
     *
     * @param errorCode The {@link GameErrorCode} representing the specific rule that was violated.
     */
    public GameRuleException(GameErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    /**
     * Retrieves the specific error code associated with this exception.
     * <p>
     * This getter allows the catching component (such as a network handler or controller)
     * to perform programmatic branching or recovery based on the exact type of error,
     * rather than having to parse a string message.
     * </p>
     *
     * @return The {@link GameErrorCode} enum value.
     */
    public GameErrorCode getErrorCode() {
        return errorCode;
    }
}
