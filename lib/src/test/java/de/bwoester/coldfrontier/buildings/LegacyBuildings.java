package de.bwoester.coldfrontier.buildings;

/** Fixed terms for characterization tests, independent of the current selection and balance. */
public final class LegacyBuildings {
    public static final BuildingDataProvider ORIGINAL = StaticBuildingDataProvider.load("/legacy-mine.json")::get;

    private LegacyBuildings() {}
}
