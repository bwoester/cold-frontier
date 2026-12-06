package de.bwoester.coldfrontier.economycore.acceptance;

import java.math.BigInteger;
import java.time.Duration;

interface ExtractionScenario {
    void openWithBrine(String name, long extractorCount, long hourlyRate);
    void openWithChemicalElements();
    void allowOrderForOnePart();
    void purchaseAt(Duration time);
    void observe(Duration time);
    ExtractionScenario restore();
    Amount stock();
    Amount grossExtraction();
    PurchaseObservation purchase();
    boolean emittedPurchase();

    record Amount(BigInteger numerator, BigInteger denominator) {}

    record PurchaseObservation(Amount available, boolean accepted) {}
}
