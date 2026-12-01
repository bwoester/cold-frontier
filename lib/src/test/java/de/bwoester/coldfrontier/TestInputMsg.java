package de.bwoester.coldfrontier;

import de.bwoester.coldfrontier.input.InputMsg;

import java.util.UUID;

/**
 * Test implementation of InputMsg for unit testing
 */
public class TestInputMsg implements InputMsg {
    private final UUID uuid;
    private final String planetId;

    public TestInputMsg() {
        this("default-planet");
    }

    public TestInputMsg(String planetId) {
        this.uuid = UUID.randomUUID();
        this.planetId = planetId;
    }

    @Override
    public UUID inputUuid() {
        return uuid;
    }

    public String planetId() {
        return planetId;
    }
}
