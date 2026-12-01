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

import static de.bwoester.coldfrontier.resources.ResourceType.CREDITS;

/**
 * Pools production rates for the game-time economy and fixed-tick prototype.
 * Game-time production accrues output only. The fixed-tick prototype
 * still uses signed rates and its original saved numerator format.
 */
public class ProductionService {

    private final BuildingDataProvider buildingDataProvider;

    /**
     * Creates a calculator for rates defined by the building catalog.
     * Both coordinators use these hourly rates, with elapsed time supplied
     * by the coordinator that applies them.
     *
     * @param buildingDataProvider source of building rates
     */
    public ProductionService(BuildingDataProvider buildingDataProvider) {
        this.buildingDataProvider = buildingDataProvider;
    }

    /**
     * Calculates the whole stock changes and retained fractions for one
     * configured tick. It advances planetary resources and player credits
     * separately from their respective saved fractions.
     *
     * @param buildingCounters buildings contributing to production during the tick
     * @param previousRemainder signed numerators over the number of nanoseconds in one game hour
     * @param tickDuration interval passed by the fixed-tick prototype
     * @return bookable amounts and the carry to use for the next tick
     * @throws IllegalArgumentException if the tick duration is nonpositive
     */
    public ProductionStep calculateTickProduction(BuildingCountersMsg buildingCounters,
                                                   ResourceSetMsg previousRemainder, Duration tickDuration) {
        if (tickDuration.isZero() || tickDuration.isNegative()) {
            throw new IllegalArgumentException("Tick duration must be positive");
        }
        GameTime nanosPerTick = GameTime.of(tickDuration);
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

    /**
     * Pools signed rates for the fixed-tick prototype by multiplying each
     * building type's rate by its operating count and summing the results.
     *
     * @param buildingCounters operating building counts by type
     * @return the combined signed rate in resource units per game hour
     */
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
     * Pools nonnegative game-time output, validating each operating definition
     * before another building's output can mask an invalid rate.
     *
     * @param operatingBuildings operating building counts by type
     * @return whole units of output per game hour, including player credits
     * @throws IllegalArgumentException if a definition has negative production
     */
    public Map<ResourceType, Long> gameTimeOutputPerHour(BuildingCountersMsg operatingBuildings) {
        var output = new EnumMap<ResourceType, Long>(ResourceType.class);
        operatingBuildings.counters().forEach((building, count) -> {
            var rate = buildingDataProvider.getData(building).productionPerHour();
            if (rate.credits() < 0 || rate.planetResources().amounts().values().stream().anyMatch(amount -> amount < 0)) {
                throw new IllegalArgumentException("Negative game-time production for " + building);
            }
            rate.planetResources().amounts().forEach((type, amount) ->
                    output.merge(type, Math.multiplyExact(amount, count), Math::addExact));
            if (rate.credits() > 0) {
                output.merge(CREDITS, Math.multiplyExact(rate.credits(), count), Math::addExact);
            }
        });
        return output;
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
     *
     * @param wholeUnits signed whole-unit stock changes
     * @param remainder signed fractional numerators over the number of nanoseconds in one game hour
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
