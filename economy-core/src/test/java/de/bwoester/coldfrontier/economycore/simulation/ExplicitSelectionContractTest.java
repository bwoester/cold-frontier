package de.bwoester.coldfrontier.economycore.simulation;

import java.util.Set;

/** Explicit fixture selections. The contract itself accepts any legal choice. */
class ExplicitSelectionContractTest extends UpkeepSelectionContract {
    @Override
    Upkeep.Selection strategy() {
        return decision -> {
            var candidates = decision.candidates();
            if (candidates.containsKey("plant")) return Set.of("plant", "C");
            if (candidates.containsKey("store")) return Set.of("store", "small");
            return Set.of("iron");
        };
    }
}
