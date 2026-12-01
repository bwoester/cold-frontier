package de.bwoester.coldfrontier.input;

import de.bwoester.coldfrontier.buildings.Building;

import java.util.UUID;

public record CreateBuildingInputMsg(UUID inputUuid, Building building, String planetId) implements InputMsg {

}
