# Shared acceptance bindings

The library and economy-core acceptance suites compile these Cucumber steps and the extraction observation contract as test sources. Each suite supplies its own `ExtractionTestEngine` through the Java service loader. The canonical [pooled extraction](../doc/game-design/scenarios/pooled-extraction.feature) and [production progress](../doc/game-design/scenarios/production-progress.feature) examples run against both engines.
