package de.bwoester.coldfrontier.buildings;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.Objects;

/** Immutable legacy definitions packaged at build time, shared by all colonies. */
public class StaticBuildingDataProvider implements BuildingDataProvider {

    private static final Map<Building, BuildingMsg> DATA = load("playable.json");

    static Map<Building, BuildingMsg> load(String resource) {
        try (var input = StaticBuildingDataProvider.class.getResourceAsStream(resource)) {
            Objects.requireNonNull(input, "Missing building catalog " + resource);
            var mapper = new ObjectMapper()
                    .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
                    .enable(DeserializationFeature.FAIL_ON_NULL_CREATOR_PROPERTIES)
                    .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES);
            Map<Building, BuildingMsg> definitions = mapper.readValue(input, new TypeReference<>() {});
            definitions.forEach((type, definition) -> {
                if (!type.name().equals(definition.id())) {
                    throw new IllegalStateException("Mismatched building identity for " + type);
                }
            });
            return Map.copyOf(definitions);
        } catch (IOException e) {
            throw new UncheckedIOException("Invalid building catalog " + resource, e);
        }
    }

    @Override
    public BuildingMsg getData(Building building) {
        return DATA.get(building);
    }
}
