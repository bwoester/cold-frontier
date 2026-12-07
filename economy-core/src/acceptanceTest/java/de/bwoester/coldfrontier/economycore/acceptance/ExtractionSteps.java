package de.bwoester.coldfrontier.economycore.acceptance;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Duration;

import de.bwoester.coldfrontier.economycore.acceptance.ExtractionScenario.Amount;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class ExtractionSteps {
    private final ExtractionScenario colony = new ColonyExtractionAdapter();
    private String continuousResource;
    private Duration observation;

    public ExtractionSteps(ColonyClock clock) {
        this.clock = clock;
    }

    private final ColonyClock clock;

    @Given("the fixture defines {string} as a synthetic resource with continuous settlement")
    public void continuousResource(String name) {
        continuousResource = name;
    }

    @Given("two operating extractors each supply {long} brine per hour from second 0")
    public void brineExtractors(long hourlyRate) {
        colony.openWithBrine(continuousResource, 2, hourlyRate);
    }

    @Given("the colony opens with zero brine and has no competing claims or storage losses")
    public void openingBrine() {
        assertAmount("0", colony.stock());
    }

    @Given("the fixture permits ordering one part at a price of exactly 1 brine")
    public void orderAllowed() {
        colony.allowOrderForOnePart();
    }

    @When("an otherwise eligible order for one part takes effect at second {long}")
    public void orderAt(long second) {
        observation = Duration.ofSeconds(second);
        colony.purchaseAt(observation);
    }

    @Then("exactly {bigdecimal} brine is available to the order")
    public void availableBrine(BigDecimal expected) {
        assertAmount(expected, colony.purchase().available());
    }

    @Then("the order is {word} and leaves exactly {bigdecimal} brine at that instant")
    public void purchaseOutcome(String result, BigDecimal remaining) {
        assertEquals(result, colony.purchase().accepted() ? "accepted" : "rejected");
        assertAmount(remaining, colony.stock());
    }

    @Then("observing that instant again leaves the stock and order outcome unchanged")
    public void repeatObservation() {
        Amount stock = colony.stock();
        colony.observe(observation);
        assertEquals(stock, colony.stock());
        assertAmount("0", colony.grossExtraction());
        assertFalse(colony.emittedPurchase());
    }

    @Given("an eligible extractor supplies 1 chemical element per hour")
    public void chemicalExtractor() {
        colony.openWithChemicalElements();
        clock.observeWith(time -> {
            observation = time;
            colony.observe(time);
        });
    }

    @Given("opening chemical stock is zero with sufficient storage")
    public void openingChemicalStock() {
        assertAmount("0", colony.stock());
    }

    @Given("no other claim or supply changes that stock")
    public void noOtherMovements() {
        // The fixture only installs the stated extractor.
    }

    @Then("exactly {long}\\/{long} chemical elements are spendable stock")
    public void fractionalChemicalStock(long numerator, long denominator) {
        Amount stock = colony.stock();
        assertEquals(BigInteger.valueOf(numerator).multiply(stock.denominator()),
                stock.numerator().multiply(BigInteger.valueOf(denominator)));
    }

    @Then("exactly {bigdecimal} chemical elements are spendable stock")
    public void chemicalStock(BigDecimal expected) {
        assertAmount(expected, colony.stock());
    }

    @Then("no unfinished discrete extraction unit is required")
    public void spendsFractionWithoutCrossing() {
        assertEquals(colony.grossExtraction(), colony.stock());
    }

    @Then("subdividing the interval or restoring the settled state preserves the balance")
    public void restoringChemicalStock() {
        ExtractionScenario split = new ColonyExtractionAdapter();
        split.openWithChemicalElements();
        split.observe(observation.dividedBy(2));
        ExtractionScenario restored = split.restore();
        split.observe(observation);
        restored.observe(observation);
        assertEquals(colony.stock(), split.stock());
        assertEquals(colony.stock(), restored.stock());
    }

    private static void assertAmount(String expected, Amount actual) {
        assertAmount(new BigDecimal(expected), actual);
    }

    private static void assertAmount(BigDecimal expected, Amount actual) {
        assertEquals(0, expected.multiply(new BigDecimal(actual.denominator()))
                .compareTo(new BigDecimal(actual.numerator())));
    }
}
