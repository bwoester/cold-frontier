package de.bwoester.coldfrontier.resources;

/** Resource types from the IceWars resource catalog. */
public enum ResourceType {
    ICE,
    ENERGY,
    WATER,
    IRON,
    STEEL,
    VV4A,
    CHEMICAL_ELEMENTS,
    PENGUINS,
    CREDITS,
    POPULATION;

    /**
     * Identifies resources whose storage capacity is supplied by operating buildings.
     *
     * @return whether the colony needs dedicated storage for this resource
     */
    public boolean requiresStorage() {
        return switch (this) {
            case ICE, ENERGY, WATER, CHEMICAL_ELEMENTS -> true;
            default -> false;
        };
    }
}
