package de.bwoester.coldfrontier.economycore.simulation;

import de.bwoester.coldfrontier.economycore.simulation.Upkeep.*;

import java.util.List;
import java.util.Map;

import static de.bwoester.coldfrontier.economycore.simulation.Upkeep.Candidate.*;

/** Explicit fixture selections. The contract itself accepts any legal choice. */
class ExplicitSelectionContractTest extends UpkeepSelectionContract {
    @Override
    Upkeep.Selection strategy() {
        return decision -> {
            var candidates = decision.definitions();
            if (candidates.containsKey("service")) return Proposal.all(Map.of(due("service"), 3L));
            if (candidates.containsKey("blocked")) {
                return new Proposal(Map.of(incumbent("incumbent"), 1L, due("A"), 1L, due("B"), 1L),
                        List.of(new Restart("B", 1), new Restart("A", 1)));
            }
            if (candidates.containsKey("plant")) return Proposal.all(Map.of(incumbent("plant"), 1L, incumbent("C"), 1L));
            if (candidates.containsKey("store")) return Proposal.all(Map.of(incumbent("store"), 1L, incumbent("small"), 1L));
            return Proposal.all(Map.of(incumbent("iron"), 1L));
        };
    }
}
