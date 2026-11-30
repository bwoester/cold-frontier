package de.bwoester.coldfrontier.prototype.testing;

import de.bwoester.coldfrontier.TickCoordinator;
import de.bwoester.coldfrontier.GameTimeCoordinator;
import de.bwoester.coldfrontier.planet.ColonyEvent;
import de.bwoester.coldfrontier.planet.ColonyState;
import de.bwoester.coldfrontier.planet.FacilityGroup;
import de.bwoester.coldfrontier.planet.RecipeStartStrategy;
import de.bwoester.coldfrontier.resources.ResourceType;
import de.bwoester.coldfrontier.planet.UpkeepShutdownStrategy;
import de.bwoester.coldfrontier.time.GameTime;
import de.bwoester.coldfrontier.accounting.AccountingService;
import de.bwoester.coldfrontier.accounting.Ledger;
import de.bwoester.coldfrontier.accounting.PlanetAccount;
import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.accounting.ResourceSetMsg;
import de.bwoester.coldfrontier.accounting.TransactionMsg;
import de.bwoester.coldfrontier.accounting.UserAccount;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.buildings.BuildingCountersMsg;
import de.bwoester.coldfrontier.buildings.BuildingDataProvider;
import de.bwoester.coldfrontier.buildings.BuildingService;
import de.bwoester.coldfrontier.buildings.ConstructionQueueMsg;
import de.bwoester.coldfrontier.data.EventFactory;
import de.bwoester.coldfrontier.data.Value;
import de.bwoester.coldfrontier.data.memory.InMemoryDataAccess;
import de.bwoester.coldfrontier.data.memory.InMemoryValueRepository;
import de.bwoester.coldfrontier.input.InputQueueMsg;
import de.bwoester.coldfrontier.input.InputService;
import de.bwoester.coldfrontier.planet.Planet;
import de.bwoester.coldfrontier.planet.PlanetMsg;
import de.bwoester.coldfrontier.progress.ProgressMsg;
import de.bwoester.coldfrontier.progress.ProgressService;
import de.bwoester.coldfrontier.production.ProductionService;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public record InMemoryPlanetSimulation(TickCoordinator ticker, Planet planet, PlanetAccount account,
                                       UserAccount userAccount, BuildingService buildingService,
                                       ProgressService progressService,
                                       Value<ResourceSetMsg> remainder,
                                       Value<Long> tick, GameTimeCoordinator coordinator, InMemoryDataAccess data) {
    public static InMemoryPlanetSimulation create(Duration tickDuration, BuildingDataProvider buildings,
                                                  Map<Building, Long> completedBuildings,
                                                  PlanetResourceSetMsg initialBalance, ResourceSetMsg initialRemainder) {
        return create(tickDuration, buildings, completedBuildings, initialBalance, initialRemainder,
                Map.of(), RecipeStartStrategy.stableIdOrder());
    }

    public static InMemoryPlanetSimulation createGameTime(BuildingDataProvider buildings,
                                                           Map<Building, Long> completedBuildings,
                                                           PlanetResourceSetMsg initialBalance,
                                                           Map<ResourceType, GameTime> productionCarry,
                                                           RecipeStartStrategy recipeStartStrategy) {
        return create(TickCoordinator.DEFAULT_TICK_DURATION, buildings, completedBuildings, initialBalance,
                ResourceSetMsg.createDefault(), productionCarry, recipeStartStrategy);
    }

    /** Restores the saved economy and clock in a fresh fixture with no construction orders. */
    public InMemoryPlanetSimulation restoreGameTime(BuildingDataProvider buildings,
                                                    RecipeStartStrategy recipeStartStrategy) {
        if (progressService.hasBuildingInProgress() || buildingService.hasQueuedConstruction()) {
            throw new IllegalStateException("The restore fixture requires idle construction");
        }
        var values = new InMemoryValueRepository(data.getData(), new EventFactory(() -> 0L));
        var state = values.get(ColonyState.class, "colony-state").get();
        var time = values.get(GameTime.class, "game-time").get();
        return create(TickCoordinator.DEFAULT_TICK_DURATION, buildings, buildingService.getBuildings().counters(),
                account.getBalance(), ResourceSetMsg.createDefault(), Map.of(), recipeStartStrategy, state, time);
    }

    private static InMemoryPlanetSimulation create(Duration tickDuration, BuildingDataProvider buildings,
                                                   Map<Building, Long> completedBuildings,
                                                   PlanetResourceSetMsg initialBalance, ResourceSetMsg initialRemainder,
                                                   Map<ResourceType, GameTime> productionCarry,
                                                   RecipeStartStrategy recipeStartStrategy) {
        return create(tickDuration, buildings, completedBuildings, initialBalance, initialRemainder,
                productionCarry, recipeStartStrategy, null, null);
    }

    private static InMemoryPlanetSimulation create(Duration tickDuration, BuildingDataProvider buildings,
                                                   Map<Building, Long> completedBuildings,
                                                   PlanetResourceSetMsg initialBalance, ResourceSetMsg initialRemainder,
                                                   Map<ResourceType, GameTime> productionCarry,
                                                   RecipeStartStrategy recipeStartStrategy,
                                                   ColonyState restoredState, GameTime restoredTime) {
        String planetId = "test-planet";
        InMemoryDataAccess data = new InMemoryDataAccess();
        InMemoryValueRepository values = new InMemoryValueRepository(data.getData(), new EventFactory(() -> 0L));
        Value<PlanetResourceSetMsg> balance = values.get(
                PlanetResourceSetMsg.class, "balance", initialBalance);
        PlanetAccount account = new PlanetAccount(balance);
        UserAccount userAccount = new UserAccount(values.get(Long.class, "credits", 0L));
        Ledger ledger = new Ledger(userAccount, Map.of(planetId, account));
        AccountingService accounting = new AccountingService(ledger,
                values.get(TransactionMsg.class, "transactions"));

        BuildingService buildingService = new BuildingService(values.get(
                BuildingCountersMsg.class, "buildings",
                new BuildingCountersMsg(completedBuildings)),
                values.get(ConstructionQueueMsg.class, "queue", new ConstructionQueueMsg(new ArrayDeque<>())),
                buildings);

        InputQueueMsg emptyInput = new InputQueueMsg(new ArrayDeque<>());
        InputService input = new InputService(
                values.get(InputQueueMsg.class, "new-input", emptyInput),
                values.get(InputQueueMsg.class, "started-input", emptyInput),
                values.get(InputQueueMsg.class, "finished-input", emptyInput),
                values.get(InputQueueMsg.class, "failed-input", emptyInput));
        ProgressService progress = new ProgressService(values.get(ProgressMsg.class, "progress"), buildings);

        Value<Long> tick = values.get(Long.class, "tick", 0L);
        TickCoordinator ticker = new TickCoordinator(tick, tickDuration);
        Value<ResourceSetMsg> remainder = values.get(
                ResourceSetMsg.class, "remainder", initialRemainder);
        var planet = new Planet(values.get(PlanetMsg.class, "planet",
                new PlanetMsg(planetId, null, null, null, null)),
                input, buildingService, accounting, new ProductionService(buildings), progress);
        planet.enableFixedTicks(remainder);
        ticker.add(planet);
        var state = values.get(ColonyState.class, "colony-state");
        if (restoredState != null) {
            state.set(restoredState);
        } else if (!productionCarry.isEmpty()) {
            var facilities = new EnumMap<Building, FacilityGroup>(Building.class);
            completedBuildings.forEach((building, count) -> facilities.put(building, FacilityGroup.prepared(count)));
            state.set(new ColonyState(productionCarry, Map.of(), facilities, List.of(), Map.of(), Map.of()));
        }
        planet.enableGameTime(state, values.get(ColonyEvent.class, "colony-events"),
                UpkeepShutdownStrategy.newestFirst(), recipeStartStrategy);
        var savedTime = values.get(GameTime.class, "game-time");
        if (restoredTime != null) {
            savedTime.set(restoredTime);
        }
        var coordinator = new GameTimeCoordinator(savedTime, GameTime.ZERO);
        coordinator.add(planet);
        return new InMemoryPlanetSimulation(ticker, planet, account, userAccount, buildingService, progress,
                remainder, tick, coordinator, data);
    }

    public List<ColonyEvent> colonyEvents() {
        return data.getData().stream().map(entry -> entry.event().payload())
                .filter(ColonyEvent.class::isInstance).map(ColonyEvent.class::cast).toList();
    }

    public Duration gameTime() {
        return ticker.tickDuration().multipliedBy(tick.get());
    }
}
