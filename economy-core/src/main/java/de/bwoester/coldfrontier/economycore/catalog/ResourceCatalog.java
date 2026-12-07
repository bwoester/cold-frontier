package de.bwoester.coldfrontier.economycore.catalog;

import java.util.Map;

/** An immutable set of resource definitions shared across advances. */
public record ResourceCatalog(Map<ResourceId, Settlement> resources) {
    public static final ResourceId IRON = new ResourceId("iron");
    public static final ResourceId STEEL = new ResourceId("steel");
    public static final ResourceId VV4A = new ResourceId("vv4a");
    public static final ResourceId ICE = new ResourceId("ice");
    public static final ResourceId WATER = new ResourceId("water");
    public static final ResourceId ENERGY = new ResourceId("energy");
    public static final ResourceId CHEMICAL_ELEMENTS = new ResourceId("chemical-elements");

    private static final ResourceCatalog COLD_FRONTIER = new ResourceCatalog(Map.of(
            IRON, Settlement.DISCRETE,
            STEEL, Settlement.DISCRETE,
            VV4A, Settlement.DISCRETE,
            ICE, Settlement.DISCRETE,
            WATER, Settlement.CONTINUOUS,
            ENERGY, Settlement.CONTINUOUS,
            CHEMICAL_ELEMENTS, Settlement.CONTINUOUS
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
