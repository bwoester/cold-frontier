package de.bwoester.coldfrontier.data.nats;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.data.Event;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.planet.ColonyState;
import de.bwoester.coldfrontier.production.recipe.Recipe;
import de.bwoester.coldfrontier.progress.CreateBuildingProgressMsg;
import de.bwoester.coldfrontier.progress.ProgressMsg;
import de.bwoester.coldfrontier.resources.ResourceAmounts;
import de.bwoester.coldfrontier.time.GameTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static de.bwoester.coldfrontier.resources.ResourceType.ENERGY;
import static de.bwoester.coldfrontier.resources.ResourceType.IRON;
import static de.bwoester.coldfrontier.resources.ResourceType.ICE;
import static de.bwoester.coldfrontier.resources.ResourceType.WATER;
import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonEventSerializerTest {
    private final JsonMapper mapper = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .build();
    private final JsonEventSerializer<Payload> serializer =
            new JsonEventSerializer<>(mapper, Payload.class);

    record Payload(String resource, BigDecimal amount, Instant recordedAt) {}

    @Test
    @DisplayName("Previously stored event JSON remains readable after the Jackson upgrade")
    void readsExistingEventFormat() throws Exception {
        byte[] storedJson = """
                {"tick":42,"payload":{"resource":"ice","amount":0.125,
                 "recordedAt":"2026-11-17T09:30:00Z"}}
                """.getBytes(StandardCharsets.UTF_8);

        assertEquals(new Event<>(42, new Payload("ice", new BigDecimal("0.125"),
                Instant.parse("2026-11-17T09:30:00Z"))), serializer.deserialize(storedJson));
    }

    @Test
    void readsAndWritesKeyedPlanetaryAmounts() throws Exception {
        var serializer = new JsonEventSerializer<>(mapper, PlanetResourceSetMsg.class);
        byte[] storedJson = """
                {"tick":42,"payload":{"amounts":{"IRON":3,"ENERGY":-4,"ICE":2,"WATER":1}}}
                """.getBytes(StandardCharsets.UTF_8);
        var event = new Event<>(42, new PlanetResourceSetMsg(Map.of(IRON, 3L, ENERGY, -4L, ICE, 2L, WATER, 1L)));
        assertEquals(event, serializer.deserialize(storedJson));
        assertEquals(mapper.readTree(storedJson), mapper.readTree(serializer.serialize(event)));
    }

    @Test
    void colonyStatePreservesFractionalProgressAndFacilityStatus() throws Exception {
        var serializer = new JsonEventSerializer<>(mapper, ColonyState.class);
        var exact = GameTime.ONE.divide(GameTime.of(7));
        var recipe = new Recipe(new ResourceAmounts(Map.of(ICE, 1L)), new ResourceAmounts(Map.of(WATER, 1L)));
        var state = new ColonyState(Map.of(IRON, exact), Map.of(ENERGY, exact),
                List.of(new ColonyState.Facility(1, Building.IRON_MINE, ColonyState.Status.SHUT_DOWN)),
                List.of(new ColonyState.RecipeWork("water", recipe, Map.of(), Building.STEEL_MILL, 7, exact)));
        var event = new Event<>(0, state);
        assertEquals(event, serializer.deserialize(serializer.serialize(event)));
    }

    @Test
    void constructionProgressReadsLegacyJsonAndRetainsExactProgress() throws Exception {
        var serializer = new JsonEventSerializer<>(mapper, ProgressMsg.class);
        byte[] storedJson = """
                {"tick":1,"payload":{"building":"IRON_MINE","timeToBuildMultiplier":1.1,
                 "progress":0.5,"consumed":false}}
                """.getBytes(StandardCharsets.UTF_8);
        assertEquals(new Event<>(1, new CreateBuildingProgressMsg(Building.IRON_MINE, 1.1, 0.5)),
                serializer.deserialize(storedJson));
        var exact = GameTime.ONE.divide(GameTime.of(7));
        Event<ProgressMsg> event = new Event<>(1,
                new CreateBuildingProgressMsg(Building.IRON_MINE, 1.1, exact.fraction(), false, exact));
        assertEquals(event, serializer.deserialize(serializer.serialize(event)));
    }

    @Test
    @DisplayName("Generic record payloads retain decimal precision and nanoseconds through JSON")
    void roundTripPreservesPayload() throws Exception {
        Event<Payload> event = new Event<>(Long.MAX_VALUE,
                new Payload("water", new BigDecimal("123456789.000000001"),
                        Instant.parse("2026-11-17T09:30:00.123456789Z")));

        assertEquals(event, serializer.deserialize(serializer.serialize(event)));
    }
}
