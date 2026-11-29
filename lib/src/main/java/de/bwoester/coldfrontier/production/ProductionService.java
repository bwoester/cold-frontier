package de.bwoester.coldfrontier.production;

import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.buildings.BuildingCountersMsg;
import de.bwoester.coldfrontier.buildings.BuildingDataProvider;
import de.bwoester.coldfrontier.buildings.BuildingMsg;
import de.bwoester.coldfrontier.resources.ResourceType;

import de.bwoester.coldfrontier.time.GameTime;
import de.bwoester.coldfrontier.time.Progression;
import java.time.Duration;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;

/**
 * Calculates the production of a planet.
 */
public class ProductionService {

    private final GameTime nanosPerTick;
    private final BuildingDataProvider buildingDataProvider;

    /**
     * Creates a production calculator for a fixed tick duration in game time.
     *
     * <p>A {@link Duration} exposes whole seconds and a nanosecond adjustment. Combining
     * them as {@code seconds * 1_000_000_000 + nanos} gives the exact tick length in
     * nanoseconds. Using {@link BigInteger} keeps the conversion exact even if the
     * total exceeds the range of a {@code long}.
     */
    public ProductionService(BuildingDataProvider buildingDataProvider, Duration tickDuration) {
        if (tickDuration.isZero() || tickDuration.isNegative()) {
            throw new IllegalArgumentException("Tick duration must be positive");
        }
        this.buildingDataProvider = buildingDataProvider;
        nanosPerTick = GameTime.of(tickDuration);
    }

    /** Calculates production and consumption for exactly one configured tick. */
    public ProductionStep calculateTickProduction(BuildingCountersMsg buildingCounters,
                                                   ResourceSetMsg previousRemainder) {
        ResourceSetMsg rate = calculateProductionPerHour(buildingCounters);
        PlanetResourceSetMsg planetaryRate = rate.planetResources();
        PlanetResourceSetMsg planetaryRemainder = previousRemainder.planetResources();

        var planetaryWhole = new EnumMap<ResourceType, Long>(ResourceType.class);
        var nextPlanetaryRemainder = new EnumMap<ResourceType, Long>(ResourceType.class);
        var types = EnumSet.noneOf(ResourceType.class);
        types.addAll(planetaryRate.amounts().keySet());
        types.addAll(planetaryRemainder.amounts().keySet());
        for (ResourceType type : types) {
            ResourceDelta delta = ResourceDelta.calculate(planetaryRate.amountOf(type), nanosPerTick,
                    planetaryRemainder.amountOf(type));
            planetaryWhole.put(type, delta.wholeUnits());
            nextPlanetaryRemainder.put(type, delta.remainderNumerator());
        }

        ResourceDelta credits = ResourceDelta.calculate(rate.credits(), nanosPerTick, previousRemainder.credits());
        ResourceSetMsg wholeUnits = new ResourceSetMsg(new PlanetResourceSetMsg(planetaryWhole), credits.wholeUnits());
        ResourceSetMsg remainder = new ResourceSetMsg(new PlanetResourceSetMsg(nextPlanetaryRemainder),
                credits.remainderNumerator());
        return new ProductionStep(wholeUnits, remainder);
    }

    /** Returns the combined net production rate in resource units per game hour. */
    public ResourceSetMsg calculateProductionPerHour(BuildingCountersMsg buildingCounters) {
        ResourceSetMsg production = ResourceSetMsg.createDefault();
        for (Map.Entry<Building, Long> counter : buildingCounters.counters().entrySet()) {
            Building building = counter.getKey();
            // TODO take planet modifiers into account
            // TODO take player profile modifiers into account
            // TODO take energy loss into account
            // TODO take source material shortage into account
            BuildingMsg data = this.buildingDataProvider.getData(building);
            ResourceSetMsg oneBuildingProd = data.productionPerHour();
            ResourceSetMsg allBuildingsProd = oneBuildingProd.multiply(counter.getValue());
            production = production.add(allBuildingsProd);
        }
        return production;
    }

    /**
     * Whole units to book this tick and the signed fractional units to carry forward,
     * calculated independently for each planetary resource and for the credits generated
     * on this planet. Whole credits go to the player account when the tick is booked.
     * Fractional credits carry forward with this planet's production remainder.
     *
     * <p>The rate is in units per game hour. Multiplying it by the tick length in
     * nanoseconds gives a numerator over 3,600,000,000,000, the number of nanoseconds
     * in one hour. Add the previous numerator, then divide by this common denominator.
     * The quotient is the whole-unit change and the remainder is the next numerator.
     *
     * <p>For example, at 3,600 iron per hour and a 250 ms tick, one tick adds
     * {@code 3_600 * 250_000_000 = 900_000_000_000} to the iron numerator.
     * That is a quarter unit. Starting from zero, the fourth tick books one iron
     * and leaves a zero remainder. A consumption rate is negative and uses the
     * same calculation.
     */
    public record ProductionStep(ResourceSetMsg wholeUnits, ResourceSetMsg remainder) {
    }

    private record ResourceDelta(long wholeUnits, long remainderNumerator) {

        static ResourceDelta calculate(long unitsPerHour, GameTime nanosPerTick, long previousNumerator) {
            var delta = Progression.hourly(GameTime.of(previousNumerator).divide(GameTime.HOUR), unitsPerHour)
                    .advance(nanosPerTick);
            return new ResourceDelta(delta.whole(), delta.carry().multiply(GameTime.HOUR).whole());
        }
    }

}
