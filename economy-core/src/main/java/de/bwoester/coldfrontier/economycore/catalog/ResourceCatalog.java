package de.bwoester.coldfrontier.economycore.catalog;

import java.util.Map;

/** An immutable set of resource definitions shared across advances. */
public record ResourceCatalog(Map<ResourceId, Settlement> resources) {
    public static final ResourceId ICE = new ResourceId("ice");

    private static final ResourceCatalog COLD_FRONTIER = new ResourceCatalog(Map.of(
            new ResourceId("iron"), Settlement.DISCRETE,
            new ResourceId("steel"), Settlement.DISCRETE,
            new ResourceId("vv4a"), Settlement.DISCRETE,
            ICE, Settlement.DISCRETE,
            new ResourceId("water"), Settlement.CONTINUOUS,
            new ResourceId("energy"), Settlement.CONTINUOUS,
            new ResourceId("chemical-elements"), Settlement.CONTINUOUS
    ));

    public ResourceCatalog {
        resources = Map.copyOf(resources);
    }

    public static ResourceCatalog coldFrontier() {
        return COLD_FRONTIER;
    }

    public Settlement settlementOf(ResourceId resource) {
        Settlement settlement = resources.get(resource);
        if (settlement == null) {
            throw new IllegalArgumentException("Undefined resource: " + resource.name());
        }
        return settlement;
    }

    public record ResourceId(String name) {
        public ResourceId {
            if (name.isBlank()) {
                throw new IllegalArgumentException("Resource name must be nonblank");
            }
        }
    }

    public enum Settlement {
        DISCRETE, CONTINUOUS
    }
}
