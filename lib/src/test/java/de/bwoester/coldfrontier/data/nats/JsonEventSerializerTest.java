package de.bwoester.coldfrontier.data.nats;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import de.bwoester.coldfrontier.accounting.PlanetResourceSetMsg;
import de.bwoester.coldfrontier.data.Event;
import de.bwoester.coldfrontier.buildings.Building;
import de.bwoester.coldfrontier.planet.ColonyEvent;
import de.bwoester.coldfrontier.planet.ColonyState;
import de.bwoester.coldfrontier.planet.FacilityGroup;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonEventSerializerTest {
    private final JsonMapper mapper = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .build();
    private final JsonEventSerializer<Payload> serializer =
            new JsonEventSerializer<>(mapper, Payload.class);

    record Payload(String resource, BigDecimal amount, Instant recordedAt) {}

    @Test
    @DisplayName("The storage envelope contains only the payload")
    void readsAndWritesPayloadOnlyEnvelope() throws Exception {
        byte[] storedJson = """
                {"payload":{"resource":"ice","amount":0.125,
                 "recordedAt":"2026-11-17T09:30:00Z"}}
                """.getBytes(StandardCharsets.UTF_8);

        var event = new Event<>(new Payload("ice", new BigDecimal("0.125"),
                Instant.parse("2026-11-17T09:30:00Z")));
        assertEquals(event, serializer.deserialize(storedJson));
        byte[] serialized = serializer.serialize(event);
        var envelope = mapper.readTree(serialized);
        assertEquals(1, envelope.size());
        assertTrue(envelope.has("payload"));
        assertEquals(event, serializer.deserialize(serialized));
    }

    @Test
    void readsAndWritesKeyedPlanetaryAmounts() throws Exception {
        var serializer = new JsonEventSerializer<>(mapper, PlanetResourceSetMsg.class);
        byte[] storedJson = """
                {"payload":{"amounts":{"IRON":3,"ENERGY":-4,"ICE":2,"WATER":1}}}
                """.getBytes(StandardCharsets.UTF_8);
        var event = new Event<>(new PlanetResourceSetMsg(Map.of(IRON, 3L, ENERGY, -4L, ICE, 2L, WATER, 1L)));
        assertEquals(event, serializer.deserialize(storedJson));
        assertEquals(mapper.readTree(storedJson), mapper.readTree(serializer.serialize(event)));
    }

    @Test
    void colonyStatePreservesFractionalProgressAndFacilityStatus() throws Exception {
        var serializer = new JsonEventSerializer<>(mapper, ColonyState.class);
        var exact = GameTime.ONE.divide(GameTime.of(7));
        var recipe = new Recipe(new ResourceAmounts(Map.of(ICE, 1L)), new ResourceAmounts(Map.of(WATER, 1L)));
        var state = new ColonyState(Map.of(IRON, exact), Map.of(ENERGY, exact),
                Map.of(Building.IRON_MINE, new FacilityGroup(8, 2, new long[]{0, 2}, Map.of(0, exact))),
                List.of(new ColonyState.RecipeWork("water", recipe, Building.STEEL_MILL, exact),
                        new ColonyState.RecipeWork("blocked", recipe, Building.STEEL_MILL, null, true)),
                Map.of("water", 7L));
        var event = new Event<>(state);
        assertEquals(event, serializer.deserialize(serializer.serialize(event)));

        ObjectNode olderSnapshot = mapper.valueToTree(state);
        olderSnapshot.putObject("storageLimits").put("WATER", 12L);
        assertEquals(state, mapper.treeToValue(olderSnapshot, ColonyState.class));
    }

    @Test
    void capacityAuditRoundTripsAndOldEventsStillLoad() throws Exception {
        var serializer = new JsonEventSerializer<>(mapper, ColonyEvent.class);
        var capacityChange = new Event<>(new ColonyEvent(GameTime.ONE, ColonyEvent.Kind.STORAGE_CAPACITY_CHANGED,
                Building.ENERGY_STORAGE.name(), Map.of(ICE, 0L), Map.of(), Map.of(ICE, 100L)));
        assertEquals(capacityChange, serializer.deserialize(serializer.serialize(capacityChange)));

        var shutdown = new ColonyEvent(GameTime.ONE, ColonyEvent.Kind.SHUTDOWN,
                Building.ENERGY_STORAGE.name(), Map.of(), Map.of());
        ObjectNode olderEvent = mapper.valueToTree(shutdown);
        assertFalse(olderEvent.has("previousCapacity"));
        assertEquals(shutdown, mapper.treeToValue(olderEvent, ColonyEvent.class));
    }

    @Test
    void outputAuditRoundTripsIncludingZeroAcceptanceAndReadsOlderCompletion() throws Exception {
        var serializer = new JsonEventSerializer<>(mapper, ColonyEvent.class);
        var completed = new ColonyEvent(GameTime.ONE, ColonyEvent.Kind.RECIPE_COMPLETED, "ice",
                Map.of(ICE, 10L), Map.of(), Map.of(),
                Map.of(ICE, new ColonyEvent.Output(15, 10, 5), WATER, new ColonyEvent.Output(1, 0, 1)));
        var event = new Event<>(completed);
        assertEquals(event, serializer.deserialize(serializer.serialize(event)));

        ObjectNode olderEvent = mapper.valueToTree(completed);
        olderEvent.remove("output");
        assertEquals(new ColonyEvent(GameTime.ONE, ColonyEvent.Kind.RECIPE_COMPLETED, "ice",
                Map.of(ICE, 10L), Map.of()), mapper.treeToValue(olderEvent, ColonyEvent.class));
    }

    @Test
    void recipeWorkWithoutASavedShortageFlagDefaultsToNoEpisode() throws Exception {
        var recipe = new Recipe(new ResourceAmounts(Map.of(ICE, 1L)), new ResourceAmounts(Map.of(WATER, 1L)));
        var work = new ColonyState.RecipeWork("water", recipe, Building.STEEL_MILL, null);
        ObjectNode json = mapper.valueToTree(work);
        json.remove("shortageReported");
        assertEquals(work, mapper.treeToValue(json, ColonyState.RecipeWork.class));
    }

    @Test
    void constructionProgressRetainsExactProgress() throws Exception {
        var serializer = new JsonEventSerializer<>(mapper, ProgressMsg.class);
        var exact = GameTime.ONE.divide(GameTime.of(7));
        Event<ProgressMsg> event = new Event<>(new CreateBuildingProgressMsg(Building.IRON_MINE, 1.1, exact, false));
        assertEquals(event, serializer.deserialize(serializer.serialize(event)));
    }

    @Test
    @DisplayName("Generic record payloads retain decimal precision and nanoseconds through JSON")
    void roundTripPreservesPayload() throws Exception {
        Event<Payload> event = new Event<>(new Payload("water", new BigDecimal("123456789.000000001"),
                        Instant.parse("2026-11-17T09:30:00.123456789Z")));

        assertEquals(event, serializer.deserialize(serializer.serialize(event)));
    }
}
