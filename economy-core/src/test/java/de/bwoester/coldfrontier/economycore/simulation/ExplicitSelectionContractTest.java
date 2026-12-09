package de.bwoester.coldfrontier.economycore.simulation;

import java.util.List;
import java.util.Set;

/** Explicit fixture selections. The contract itself accepts any legal choice. */
class ExplicitSelectionContractTest extends UpkeepSelectionContract {
    @Override
    Upkeep.Selection strategy() {
        return decision -> {
            var candidates = decision.candidates();
            if (candidates.containsKey("blocked")) {
                return new Upkeep.Proposal(Set.of("incumbent", "A", "B"), List.of("B", "A"));
            }
            if (candidates.containsKey("plant")) return new Upkeep.Proposal(Set.of("plant", "C"), List.of());
            if (candidates.containsKey("store")) return new Upkeep.Proposal(Set.of("store", "small"), List.of());
            return new Upkeep.Proposal(Set.of("iron"), List.of());
        };
    }
}
