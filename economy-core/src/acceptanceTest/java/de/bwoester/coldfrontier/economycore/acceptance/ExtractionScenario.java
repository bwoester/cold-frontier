package de.bwoester.coldfrontier.economycore.acceptance;

import java.math.BigDecimal;
import java.time.Duration;

interface ExtractionScenario {
    void openWithBrine(String name, long extractorCount, long hourlyRate);
    void openWithChemicalElements();
    void allowOrderForOnePart();
    void purchaseAt(Duration time);
    void observe(Duration time);
    ExtractionScenario restore();
    BigDecimal stock();
    BigDecimal grossExtraction();
    PurchaseObservation purchase();
    boolean emittedPurchase();

    record PurchaseObservation(BigDecimal available, boolean accepted) {}
}
