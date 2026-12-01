"""Install the baseline test and synchronous counters in a disposable checkout."""
from pathlib import Path
import subprocess
import sys

REVISION = "9e1273c4d65479ffe8a6fbba236a16feef19fd25"
SOURCE = Path("lib/src/main/java/de/bwoester/coldfrontier")
FIXTURE = Path(__file__).with_name("SimulationBaselineTest.java")

root = Path(sys.argv[1]).resolve()
head = subprocess.check_output(["git", "-C", str(root), "rev-parse", "HEAD"], text=True).strip()
if head != REVISION:
    raise SystemExit(f"Expected {REVISION}, got {head}")

changes = {
    "GameTimeCoordinator.java": {
        "    private final Value<GameTime> savedTime;":
            "    static long baselineBoundaries;\n    static long baselineEvaluations;\n\n"
            "    private final Value<GameTime> savedTime;",
        "                var change = planet.colony().nextChange()":
            "                baselineEvaluations++;\n                var change = planet.colony().nextChange()",
        "    private RuntimeException processBoundary(GameTime time) {":
            "    private RuntimeException processBoundary(GameTime time) {\n        baselineBoundaries++;",
    },
    "TickCoordinator.java": {
        "    private final List<TickComponent> components":
            "    static long baselineEvaluations;\n\n    private final List<TickComponent> components",
        "            component.handleResourceUpdates(tickDuration);":
            "            baselineEvaluations++;\n            component.handleResourceUpdates(tickDuration);",
    },
    "accounting/AccountingService.java": {
        "    private final Ledger ledger;":
            "    public static long baselineAttempts;\n\n    private final Ledger ledger;",
        "    public boolean executeTransaction(String planetId, TransactionMsg transactionMsg) {":
            "    public boolean executeTransaction(String planetId, TransactionMsg transactionMsg) {\n"
            "        baselineAttempts++;",
    },
}

for source, replacements in changes.items():
    path = root / SOURCE / source
    code = path.read_text()
    for before, after in replacements.items():
        if code.count(before) != 1:
            raise SystemExit(f"Expected one instrumentation point in {path}: {before}")
        code = code.replace(before, after)
    path.write_text(code)

test = root / "lib/src/test/java/de/bwoester/coldfrontier" / FIXTURE.name
test.write_text(FIXTURE.read_text())
