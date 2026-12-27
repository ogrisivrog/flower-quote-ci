package studio;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuoteTest {
    @Test void belowThreshold() {
        assertEquals(new Quote(9999, 500, 10499), Quote.calculate(3, 3333));
    }

    @Test void freeAtThreshold() {
        assertEquals(new Quote(10000, 0, 10000), Quote.calculate(4, 2500));
    }

    @Test void largestOrder() {
        assertEquals(10000000, Quote.calculate(100, 100000).total());
    }

    @Test void invalidAmounts() {
        for (int n : new int[]{-1, 0, 101})
            assertThrows(IllegalArgumentException.class, () -> Quote.calculate(n, 100));
        assertThrows(IllegalArgumentException.class, () -> Quote.calculate(2, 100001));
    }

    @Test void reversedParameters() {
        assertEquals(6500, Server.parse("price=3000&count=2").total());
    }

    @Test void invalidQuery() {
        for (String input : new String[]{null, "count=1", "count=1&count=2", "count=x&price=100", "count=1&price=0"})
            assertThrows(IllegalArgumentException.class, () -> Server.parse(input));
    }
}
