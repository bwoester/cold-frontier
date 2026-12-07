package de.bwoester.coldfrontier.economycore.production;

import de.bwoester.coldfrontier.economycore.catalog.ResourceCatalog.ResourceId;
import de.bwoester.coldfrontier.economycore.quantity.Quantity;

import java.util.Map;

/** Immutable terms per operation of an effective recipe. Resource definitions determine settlement. */
public record Recipe(String id, Map<ResourceId, Quantity> inputs, Map<ResourceId, Quantity> outputs) {
    public Recipe {
        inputs = Map.copyOf(inputs);
        outputs = Map.copyOf(outputs);
        if (id.isBlank() || outputs.isEmpty() || inputs.containsValue(Quantity.ZERO)
                || outputs.containsValue(Quantity.ZERO)) {
            throw new IllegalArgumentException("Expected a named recipe, an output and positive ingredient/product amounts");
        }
    }
}
