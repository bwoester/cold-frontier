package de.bwoester.coldfrontier.input;

import java.util.UUID;

public interface InputMsg {

    /**
     * @return uuid for the input, required for feedback
     */
    UUID inputUuid();

}
