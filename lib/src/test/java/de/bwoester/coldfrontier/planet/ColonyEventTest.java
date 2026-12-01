package de.bwoester.coldfrontier.planet;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ColonyEventTest {
    @ParameterizedTest
    @CsvSource({
            "15, 10, 5",
            "15, 0, 15",
            "0, 0, 0",
            "9223372036854775807, 9223372036854775807, 0",
            "9223372036854775807, 1, 9223372036854775806"
    })
    void acceptsBalancedOutput(long produced, long accepted, long lost) {
        var output = new ColonyEvent.Output(produced, accepted, lost);
        assertEquals(produced, output.produced());
        assertEquals(accepted, output.accepted());
        assertEquals(lost, output.lost());
    }

    @ParameterizedTest
    @CsvSource({
            "-1, 0, 0",
            "10, -1, 11",
            "9, 10, -1",
            "15, 10, 4",
            "4, 5, 0",
            "9223372036854775807, 9223372036854775807, 1",
            "-9223372036854775808, 9223372036854775807, 1"
    })
    void rejectsNegativeOrUnbalancedOutput(long produced, long accepted, long lost) {
        assertThrows(IllegalArgumentException.class, () -> new ColonyEvent.Output(produced, accepted, lost));
    }
}
