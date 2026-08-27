package it.polimi.ingsw.mesosam05.common.enumfile;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Era {
    ERA1(1),
    ERA2(2),
    ERA3(3),
    FINALERA(4);

    private final int value;

    Era(int value) {
        this.value = value;
    }

    @JsonValue
    public int getValue() {
        return value;
    }

    @JsonCreator
    public static Era fromValue(int value) {
        for (Era e : Era.values()) {
            if (e.value == value) {
                return e;
            }
        }
        return null;
    }
}
